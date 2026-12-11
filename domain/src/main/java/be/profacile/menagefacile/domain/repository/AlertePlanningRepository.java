package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.AlertePlanning;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertePlanningRepository extends JpaRepository<AlertePlanning, Long> {
    List<AlertePlanning> findByTraiteeFalseOrderByDateCreationAsc();
}
