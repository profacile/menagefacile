package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmail(String email);
}
