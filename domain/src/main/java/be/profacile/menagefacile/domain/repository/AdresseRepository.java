package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Adresse;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface AdresseRepository extends JpaRepository<Adresse, Long> {
    List<Adresse> findByClientId(Long clientId);

    @org.springframework.data.jpa.repository.Lock(
            jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select x from Adresse x where x.id = :id")
    java.util.Optional<Adresse> findForModification(
            @org.springframework.data.repository.query.Param("id") Long id);
}
