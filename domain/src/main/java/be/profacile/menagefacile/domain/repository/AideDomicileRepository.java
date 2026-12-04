package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.domain.model.StatutCompte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface AideDomicileRepository extends JpaRepository<AideDomicile, Long> {
    List<AideDomicile> findByStatutCompte(StatutCompte statutCompte);
    java.util.Optional<AideDomicile> findByEmail(String email);
}
