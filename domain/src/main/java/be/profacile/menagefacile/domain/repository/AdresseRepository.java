package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Adresse;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface AdresseRepository extends JpaRepository<Adresse, Long> {
    List<Adresse> findByClientId(Long clientId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select x from Adresse x where x.id = :id")
    Optional<Adresse> findForModification(@Param("id") Long id);
}
