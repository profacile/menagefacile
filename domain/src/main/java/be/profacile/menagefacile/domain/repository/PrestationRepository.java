package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Prestation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Accès aux prestations (passages planifiés). */
public interface PrestationRepository extends JpaRepository<Prestation, Long> {
    List<Prestation> findByReservationIdOrderByDateAsc(Long reservationId);

    @org.springframework.data.jpa.repository.Lock(
            jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select x from Prestation x where x.id = :id")
    java.util.Optional<Prestation> findForModification(
            @org.springframework.data.repository.query.Param("id") Long id);

    List<Prestation> findByReservationClientIdOrderByDateAscHeureDebutPrevueAsc(Long clientId);

    List<Prestation> findByAideIdAndDateBetweenOrderByDateAscHeureDebutPrevueAsc(
            Long aideId, java.time.LocalDate debut, java.time.LocalDate fin);

    List<Prestation> findByAideIdAndStatutAndDateBetween(
            Long aideId,
            be.profacile.menagefacile.domain.model.StatutPrestation statut,
            java.time.LocalDate debut,
            java.time.LocalDate fin);

    List<Prestation> findByAideIdAndStatutInAndDateGreaterThanEqual(
            Long aideId,
            java.util.Collection<be.profacile.menagefacile.domain.model.StatutPrestation> statuts,
            java.time.LocalDate date);
}
