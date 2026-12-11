package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Prestation;
import be.profacile.menagefacile.domain.model.StatutPrestation;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Accès aux prestations (passages planifiés). */
public interface PrestationRepository extends JpaRepository<Prestation, Long> {
    List<Prestation> findByReservationIdOrderByDateAsc(Long reservationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select x from Prestation x where x.id = :id")
    Optional<Prestation> findForModification(@Param("id") Long id);

    List<Prestation> findByReservationClientIdOrderByDateAscHeureDebutPrevueAsc(Long clientId);

    List<Prestation> findByAideIdAndDateBetweenOrderByDateAscHeureDebutPrevueAsc(
            Long aideId, LocalDate debut, LocalDate fin);

    List<Prestation> findByAideIdAndStatutAndDateBetween(
            Long aideId, StatutPrestation statut, LocalDate debut, LocalDate fin);

    List<Prestation> findByAideIdAndStatutInAndDateGreaterThanEqual(
            Long aideId, Collection<StatutPrestation> statuts, LocalDate date);
}
