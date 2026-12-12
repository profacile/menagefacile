package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.AccesInterditException;
import be.profacile.menagefacile.domain.model.Frequence;
import be.profacile.menagefacile.domain.model.Prestation;
import be.profacile.menagefacile.domain.model.Reservation;
import be.profacile.menagefacile.domain.model.StatutPrestation;
import be.profacile.menagefacile.domain.repository.AdresseRepository;
import be.profacile.menagefacile.domain.repository.ClientRepository;
import be.profacile.menagefacile.domain.repository.PrestationRepository;
import be.profacile.menagefacile.domain.repository.ReservationRepository;
import be.profacile.menagefacile.domain.repository.ServiceRepository;
import be.profacile.menagefacile.domain.service.ReservationService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/** Service transactionnel des cas d’utilisation UML. */
@Service
@Transactional(readOnly = true)
public class ReservationServiceImpl implements ReservationService {
    private final Clock horloge;
    private final ReservationRepository reservations;
    private final ClientRepository clients;
    private final AdresseRepository adresses;
    private final ServiceRepository services;
    private final PrestationRepository prestations;

    public ReservationServiceImpl(
            ReservationRepository reservations,
            ClientRepository clients,
            AdresseRepository adresses,
            ServiceRepository services,
            PrestationRepository prestations,
            Clock horloge) {
        this.reservations = reservations;
        this.clients = clients;
        this.adresses = adresses;
        this.services = services;
        this.prestations = prestations;
        this.horloge = horloge;
    }

    // UML : UC1 réserver / activité client → contrôles → génération.
    @Override
    @Transactional
    public Reservation creer(
            Reservation donnees, Long serviceId, Long adresseId, String emailAuthentifie) {
        var client =
                clients.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Client requis"));
        exiger(donnees != null, "Réservation requise");
        var adresse = reference(adresses.findById(idValide(adresseId)));
        var service = reference(services.findById(idValide(serviceId)));
        if (!Objects.equals(adresse.getClient().getId(), client.getId()))
            throw new AccesInterditException("Logement d’un autre client");
        exiger(
                donnees.getDateDebut() != null && donnees.getCreneau() != null,
                "Date et créneau requis");
        exiger(
                donnees.getDateDebut()
                        .atTime(donnees.getCreneau())
                        .isAfter(LocalDateTime.now(horloge)),
                "Réservation passée");
        exiger(
                donnees.getDureeHeures() >= Math.max(2, service.getDureeMinHeures()),
                "Durée insuffisante");
        exiger(donnees.getFrequence() != null, "Fréquence requise");
        exiger(
                donnees.getCreneau()
                                .plusHours(donnees.getDureeHeures())
                                .isAfter(donnees.getCreneau())
                        && donnees.getDureeHeures() < 24,
                "Le passage doit se terminer dans la journée");
        Reservation r = new Reservation();
        r.setClient(client);
        r.setAdresse(adresse);
        r.setService(service);
        r.setDateDebut(donnees.getDateDebut());
        r.setCreneau(donnees.getCreneau());
        r.setDureeHeures(donnees.getDureeHeures());
        r.setFrequence(donnees.getFrequence());
        r.setMemeAide(donnees.getMemeAide());
        r.setRemarques(donnees.getRemarques());
        // UC1 : occurrences sur trois mois, borne de fin exclusive, même jour de semaine.
        LocalDate limite = r.getDateDebut().plusMonths(3);
        int semaines = r.getFrequence() == Frequence.BIMENSUELLE ? 2 : 1;
        for (LocalDate jour = r.getDateDebut();
                jour.isBefore(limite);
                jour = jour.plusWeeks(semaines)) {
            Prestation passage = new Prestation();
            passage.setReservation(r);
            passage.setDate(jour);
            passage.setHeureDebutPrevue(r.getCreneau());
            passage.setDureeHeures(r.getDureeHeures());
            passage.setStatut(StatutPrestation.DEMANDEE);
            passage.setAnnulationTardive(false);
            passage.setAide(null);
            r.getPrestations().add(passage);
            if (r.getFrequence() == Frequence.UNE_FOIS) break;
        }
        return reservations.saveAndFlush(r);
    }

    // UML : UC suivre ses prestations / périmètre client.
    @Override
    public List<Reservation> rechercherMesReservations(String emailAuthentifie) {
        var client =
                clients.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Client requis"));
        return reservations.findByClientId(client.getId());
    }
}
