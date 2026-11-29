package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Indisponibilite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface IndisponibiliteRepository extends JpaRepository<Indisponibilite, Long> {
    List<Indisponibilite> findByAideId(Long aideId);
}
