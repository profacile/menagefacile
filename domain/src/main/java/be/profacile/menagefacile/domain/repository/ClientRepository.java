package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByEmail(String email);
}
