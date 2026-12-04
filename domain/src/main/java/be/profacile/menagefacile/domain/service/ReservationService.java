package be.profacile.menagefacile.domain.service;

import be.profacile.menagefacile.domain.model.Reservation;
import java.util.List;
import be.profacile.menagefacile.domain.dto.request.CreationReservationRequest;

/** Contrat métier. Voir docs/services-sprint-3.md et les scénarios UML. */
public interface ReservationService {

    /** UC1 réserver / activité client → contrôles → génération. */
    Reservation creer(CreationReservationRequest request, String emailAuthentifie);

    /** UC suivre ses prestations / périmètre client. */
    List<Reservation> rechercherMesReservations(String emailAuthentifie);
}
