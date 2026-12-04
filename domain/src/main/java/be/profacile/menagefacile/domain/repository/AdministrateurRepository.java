package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Administrateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface AdministrateurRepository extends JpaRepository<Administrateur, Long> {
    Optional<Administrateur> findByEmail(String email);
}
