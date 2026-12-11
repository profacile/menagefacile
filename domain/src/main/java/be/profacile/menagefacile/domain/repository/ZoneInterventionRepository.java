package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.ZoneIntervention;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface ZoneInterventionRepository extends JpaRepository<ZoneIntervention, Long> {
    List<ZoneIntervention> findByCodePostal(String codePostal);

    List<ZoneIntervention> findByAideId(Long aideId);

    boolean existsByAideIdAndCodePostal(Long aideId, String codePostal);
}
