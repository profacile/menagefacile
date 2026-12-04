package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.Reservation;
import java.util.List;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface ReservationService {

    /** UC1 réserver / activité client → contrôles → génération. */
    Reservation creer(Reservation donnees, Long serviceId, Long adresseId, String emailAuthentifie);

    /** UC suivre ses prestations / périmètre client. */
    List<Reservation> rechercherMesReservations(String emailAuthentifie);
}
