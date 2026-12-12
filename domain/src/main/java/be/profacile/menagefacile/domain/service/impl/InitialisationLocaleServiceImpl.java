package be.profacile.menagefacile.domain.service.impl;

import be.profacile.menagefacile.domain.model.Administrateur;
import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.domain.model.Client;
import be.profacile.menagefacile.domain.model.Disponibilite;
import be.profacile.menagefacile.domain.model.JourSemaine;
import be.profacile.menagefacile.domain.model.RoleUtilisateur;
import be.profacile.menagefacile.domain.model.StatutCompte;
import be.profacile.menagefacile.domain.model.Utilisateur;
import be.profacile.menagefacile.domain.model.ZoneIntervention;
import be.profacile.menagefacile.domain.repository.AideDomicileRepository;
import be.profacile.menagefacile.domain.repository.ServiceRepository;
import be.profacile.menagefacile.domain.repository.UtilisateurRepository;
import be.profacile.menagefacile.domain.service.InitialisationLocaleService;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;

@Service
@Profile("local")
public class InitialisationLocaleServiceImpl implements InitialisationLocaleService {
    private final UtilisateurRepository utilisateurs;
    private final ServiceRepository services;
    private final AideDomicileRepository aides;

    public InitialisationLocaleServiceImpl(
            UtilisateurRepository utilisateurs,
            ServiceRepository services,
            AideDomicileRepository aides) {
        this.utilisateurs = utilisateurs;
        this.services = services;
        this.aides = aides;
    }

    @Override
    @Transactional
    public void initialiser(String hash) {
        if (hash == null || !hash.startsWith("$2"))
            throw new IllegalArgumentException("Hash BCrypt requis");
        if (utilisateurs.findByEmail("admin@example.invalid").isEmpty()) {
            Administrateur admin = new Administrateur();
            commun(admin, "admin@example.invalid", RoleUtilisateur.ADMINISTRATEUR, hash);
            utilisateurs.saveAndFlush(admin);
        }
        if (utilisateurs.findByEmail("client@example.invalid").isEmpty()) {
            Client client = new Client();
            commun(client, "client@example.invalid", RoleUtilisateur.CLIENT, hash);
            client.setNom("Client");
            client.setPrenom("Fictif");
            utilisateurs.saveAndFlush(client);
        }
        var catalogue =
                services.findByLibelleIgnoreCase("Menage fictif")
                        .orElseGet(
                                () -> {
                                    var s = new be.profacile.menagefacile.domain.model.Service();
                                    s.setLibelle("Menage fictif");
                                    s.setTarifIndicatif(new BigDecimal("20.00"));
                                    s.setDureeMinHeures(2);
                                    return services.saveAndFlush(s);
                                });
        if (utilisateurs.findByEmail("aide@example.invalid").isEmpty()) {
            AideDomicile aide = new AideDomicile();
            commun(aide, "aide@example.invalid", RoleUtilisateur.AIDE_DOMICILE, hash);
            aide.setNom("Aide");
            aide.setPrenom("Fictive");
            aide.setStatutCompte(StatutCompte.VALIDEE);
            aide.getServices().add(catalogue);
            ZoneIntervention zone = new ZoneIntervention();
            zone.setCodePostal("1000");
            zone.setAide(aide);
            aide.getZonesIntervention().add(zone);
            for (JourSemaine jour : JourSemaine.values()) {
                Disponibilite d = new Disponibilite();
                d.setAide(aide);
                d.setJour(jour);
                d.setHeureDebut(LocalTime.MIN);
                d.setHeureFin(LocalTime.of(23, 59));
                aide.getDisponibilites().add(d);
            }
            aides.saveAndFlush(aide);
        }
    }

    private void commun(Utilisateur utilisateur, String email, RoleUtilisateur role, String hash) {
        utilisateur.setEmail(email);
        utilisateur.setRole(role);
        utilisateur.setMotDePasse(hash);
    }
}
