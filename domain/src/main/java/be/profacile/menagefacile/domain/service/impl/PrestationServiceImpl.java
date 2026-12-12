package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.AccesInterditException;
import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.domain.model.Client;
import be.profacile.menagefacile.domain.model.Prestation;
import be.profacile.menagefacile.domain.model.StatutCompte;
import be.profacile.menagefacile.domain.model.StatutPrestation;
import be.profacile.menagefacile.domain.repository.AdministrateurRepository;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import be.profacile.menagefacile.domain.repository.AlertePlanningRepository;
import be.profacile.menagefacile.domain.repository.ClientRepository;
import be.profacile.menagefacile.domain.repository.DisponibiliteRepository;
import be.profacile.menagefacile.domain.repository.IndisponibiliteRepository;
import be.profacile.menagefacile.domain.repository.PrestationRepository;
import be.profacile.menagefacile.domain.repository.ReservationRepository;
import be.profacile.menagefacile.domain.repository.ZoneInterventionRepository;
import be.profacile.menagefacile.domain.security.ChiffrementAcces;
import be.profacile.menagefacile.domain.service.PrestationService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class PrestationServiceImpl implements PrestationService {
    private final Clock horloge;
    private final PrestationRepository prestations;
    private final ReservationRepository reservations;
    private final ClientRepository clients;
    private final AideDomicileRepository aides;
    private final AdministrateurRepository administrateurs;
    private final DisponibiliteRepository disponibilites;
    private final IndisponibiliteRepository indisponibilites;
    private final ZoneInterventionRepository zones;

    private final ChiffrementAcces protection;

    private final AlertePlanningRepository alertes;

    public PrestationServiceImpl(
            PrestationRepository prestations,
            ReservationRepository reservations,
            ClientRepository clients,
            AideDomicileRepository aides,
            AdministrateurRepository administrateurs,
            DisponibiliteRepository disponibilites,
            IndisponibiliteRepository indisponibilites,
            ZoneInterventionRepository zones,
            ChiffrementAcces protection,
            AlertePlanningRepository alertes,
            Clock horloge) {
        this.alertes = alertes;
        this.protection = protection;
        this.prestations = prestations;
        this.reservations = reservations;
        this.clients = clients;
        this.aides = aides;
        this.administrateurs = administrateurs;
        this.disponibilites = disponibilites;
        this.indisponibilites = indisponibilites;
        this.zones = zones;
        this.horloge = horloge;
    }

    // UML : séquence GET prestation, branche aide affectée ET jour J.
    @Override
    public String consulterConsignesAcces(Long id, String emailAuthentifie) {
        var aide =
                aides.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Aide requise"));
        Prestation p = reference(prestations.findById(idValide(id)));
        verifierAffectation(p, aide);
        if (!LocalDate.now(horloge).equals(p.getDate())
                || (p.getStatut() != StatutPrestation.PLANIFIEE
                        && p.getStatut() != StatutPrestation.EN_COURS)) {
            throw new AccesInterditException(
                    "Consignes accessibles uniquement le jour du passage engagé");
        }
        String chiffre = p.getReservation().getAdresse().getConsignesAcces();
        return chiffre == null ? null : protection.dechiffrer(chiffre);
    }

    // UML : UC suivi client / séquence client → réservations → prestations.
    @Override
    public List<Prestation> rechercherMesPrestations(String emailAuthentifie) {
        var client =
                clients.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Client requis"));
        return prestations.findByReservationClientIdOrderByDateAscHeureDebutPrevueAsc(
                client.getId());
    }

    // UML : États DEMANDEE/PLANIFIEE → ANNULEE / garde moins de 48h.
    @Override
    @Transactional
    public Prestation annuler(Long id, String emailAuthentifie) {
        var client =
                clients.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Client requis"));
        Prestation p = reference(prestations.findForModification(idValide(id)));
        verifierClient(p, client);
        etat(
                p.getStatut() == StatutPrestation.DEMANDEE
                        || p.getStatut() == StatutPrestation.PLANIFIEE,
                "Prestation déjà engagée ou terminale");
        LocalDateTime prevu = p.getDate().atTime(p.getHeureDebutPrevue());
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        etat(prevu.isAfter(maintenant), "Passage déjà commencé");
        p.setAnnulationTardive(
                Duration.between(maintenant, prevu).compareTo(Duration.ofHours(48)) < 0);
        p.setStatut(StatutPrestation.ANNULEE);
        return prestations.saveAndFlush(p);
    }

    // UML : UC évaluer / garde prestation REALISEE.
    @Override
    @Transactional
    public Prestation evaluer(Long id, Integer note, String commentaire, String emailAuthentifie) {
        var client =
                clients.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Client requis"));
        Prestation p = reference(prestations.findForModification(idValide(id)));
        verifierClient(p, client);
        etat(
                p.getStatut() == StatutPrestation.REALISEE && p.getNoteEvaluation() == null,
                "Évaluation non disponible");
        exiger(note != null && note >= 1 && note <= 5, "Note de 1 à 5 requise");
        p.setNoteEvaluation(note);
        p.setCommentaireEvaluation(commentaire);
        return prestations.saveAndFlush(p);
    }

    // UML : UC administrateur / activité rechercher une aide éligible.
    @Override
    @Transactional
    public Prestation affecter(Long id, Long aideId, String emailAuthentifie) {
        var admin =
                administrateurs
                        .findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Administrateur requis"));
        var aide = reference(aides.findForModification(idValide(aideId)));
        Prestation p = reference(prestations.findForModification(idValide(id)));
        etat(
                p.getStatut() == StatutPrestation.DEMANDEE && p.getAide() == null,
                "Demande déjà affectée ou traitée");
        verifierEligibilite(p, aide);
        p.setAide(aide);
        return prestations.saveAndFlush(p);
    }

    // UML : États DEMANDEE → PLANIFIEE / acteur aide affectée.
    @Override
    @Transactional
    public Prestation accepter(Long id, String emailAuthentifie) {
        var aide =
                aides.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Aide requise"));
        aide = reference(aides.findForModification(aide.getId()));
        Prestation p = reference(prestations.findForModification(id));
        verifierAffectation(p, aide);
        etat(p.getStatut() == StatutPrestation.DEMANDEE, "Demande déjà traitée");
        verifierEligibilite(p, aide);
        p.setStatut(StatutPrestation.PLANIFIEE);
        return prestations.saveAndFlush(p);
    }

    // UML : Activité refus → proposition à une autre aide.
    @Override
    @Transactional
    public Prestation refuser(Long id, String emailAuthentifie) {
        var aide =
                aides.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Aide requise"));
        Prestation p = reference(prestations.findForModification(idValide(id)));
        verifierAffectation(p, aide);
        etat(p.getStatut() == StatutPrestation.DEMANDEE, "Demande déjà traitée");
        p.setAide(null);
        prestations.saveAndFlush(p);
        alertes.saveAndFlush(ReglesPlanning.alerte(p, aide.getId(), "REFUS_DEMANDE"));
        return p;
    }

    // UML : Séquence de pointage / états PLANIFIEE → EN_COURS.
    @Override
    @Transactional
    public Prestation pointerDebut(Long id, String emailAuthentifie) {
        var aide =
                aides.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Aide requise"));
        Prestation p = reference(prestations.findForModification(idValide(id)));
        verifierAffectation(p, aide);
        etat(
                p.getStatut() == StatutPrestation.PLANIFIEE
                        && LocalDate.now(horloge).equals(p.getDate()),
                "Pointage interdit pour cet état ou ce jour");
        p.setHeureDebutReelle(LocalDateTime.now(horloge));
        p.setStatut(StatutPrestation.EN_COURS);
        return prestations.saveAndFlush(p);
    }

    // UML : Séquence de pointage / états EN_COURS → REALISEE.
    @Override
    @Transactional
    public Prestation pointerFin(Long id, String emailAuthentifie) {
        var aide =
                aides.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Aide requise"));
        Prestation p = reference(prestations.findForModification(idValide(id)));
        verifierAffectation(p, aide);
        etat(
                p.getStatut() == StatutPrestation.EN_COURS
                        && LocalDate.now(horloge).equals(p.getDate())
                        && p.getHeureDebutReelle() != null,
                "Fin de pointage interdite");
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        etat(maintenant.isAfter(p.getHeureDebutReelle()), "Fin antérieure au début");
        p.setHeureFinReelle(maintenant);
        p.setStatut(StatutPrestation.REALISEE);
        return prestations.saveAndFlush(p);
    }

    private static void verifierClient(Prestation p, Client client) {
        if (!Objects.equals(p.getReservation().getClient().getId(), client.getId()))
            throw new AccesInterditException("Passage d’un autre client");
    }

    private static void verifierAffectation(Prestation p, AideDomicile aide) {
        if (p.getAide() == null
                || !Objects.equals(p.getAide().getId(), aide.getId())
                || aide.getStatutCompte() != StatutCompte.VALIDEE)
            throw new AccesInterditException("Aide affectée et validée requise");
    }

    private void verifierEligibilite(Prestation p, AideDomicile aide) {
        etat(aide.getStatutCompte() == StatutCompte.VALIDEE, "Aide non validée");
        var debut = p.getDate().atTime(p.getHeureDebutPrevue());
        var fin = debut.plusHours(p.getDureeHeures());
        etat(debut.isAfter(LocalDateTime.now(horloge)), "Passage dans le passé");
        var serviceId = p.getReservation().getService().getId();
        etat(
                aide.getServices().stream().anyMatch(s -> Objects.equals(s.getId(), serviceId)),
                "Service non proposé");
        etat(
                zones.findByCodePostal(p.getReservation().getAdresse().getCodePostal()).stream()
                        .anyMatch(z -> Objects.equals(z.getAide().getId(), aide.getId())),
                "Zone non couverte");
        etat(
                ReglesPlanning.couvre(disponibilites.findByAideId(aide.getId()), p),
                "Créneau non couvert");
        etat(
                indisponibilites.findByAideId(aide.getId()).stream()
                        .noneMatch(
                                a ->
                                        !p.getDate().isBefore(a.getDateDebut())
                                                && !p.getDate().isAfter(a.getDateFin())),
                "Aide absente");
        var engagees =
                prestations.findByAideIdAndStatutInAndDateGreaterThanEqual(
                        aide.getId(),
                        List.of(StatutPrestation.PLANIFIEE, StatutPrestation.EN_COURS),
                        p.getDate());
        for (Prestation existante : engagees) {
            if (Objects.equals(p.getId(), existante.getId())) continue;
            var d = existante.getDate().atTime(existante.getHeureDebutPrevue());
            var f = d.plusHours(existante.getDureeHeures());
            etat(!debut.isBefore(f) || !d.isBefore(fin), "Passages qui se chevauchent");
        }
    }
}
