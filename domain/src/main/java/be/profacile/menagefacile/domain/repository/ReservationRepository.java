package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Accès aux réservations. */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByClientId(Long clientId);
}

