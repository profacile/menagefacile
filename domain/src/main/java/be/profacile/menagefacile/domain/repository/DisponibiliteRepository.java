package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.Disponibilite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface DisponibiliteRepository extends JpaRepository<Disponibilite, Long>{
    List<Disponibilite> findByAideId(Long aideId);
}
