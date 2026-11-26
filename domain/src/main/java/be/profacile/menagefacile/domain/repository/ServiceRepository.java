package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Service;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface ServiceRepository  extends JpaRepository<Service, Long> {
    Optional<Service> findByLibelleIgnoreCase(String libelle);
}
