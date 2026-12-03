package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Prestation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Accès aux prestations (passages planifiés). */
public interface PrestationRepository extends JpaRepository<Prestation, Long> {
    List<Prestation> findByReservationIdOrderByDateAsc(Long reservationId);
}
