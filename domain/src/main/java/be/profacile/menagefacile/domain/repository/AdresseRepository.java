package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Adresse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface AdresseRepository extends JpaRepository<Adresse, Long> {
    List<Adresse> findByClientId(Long clientId);
}

