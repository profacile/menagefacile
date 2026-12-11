package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.domain.model.StatutCompte;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface AideDomicileRepository extends JpaRepository<AideDomicile, Long> {
    List<AideDomicile> findByStatutCompte(StatutCompte statutCompte);

    java.util.Optional<AideDomicile> findByEmail(String email);

    /**
     * Verrou du compte parent : sérialise aussi deux rendez-vous distincts du même planning. SQL
     * explicite, testé sur H2 ; compatible avec SELECT FOR UPDATE de PostgreSQL. Le verrou JPA du
     * sous-type JOINED ne produisait pas FOR UPDATE sur ce moteur.
     */
    @org.springframework.data.jpa.repository.Query(
            value = "select id from utilisateur where id = :id for update",
            nativeQuery = true)
    java.util.Optional<Long> verrouillerCompte(
            @org.springframework.data.repository.query.Param("id") Long id);

    default java.util.Optional<AideDomicile> findForModification(Long id) {
        return verrouillerCompte(id).flatMap(this::findById);
    }

    @org.springframework.data.jpa.repository.Query(
            "select distinct a from AideDomicile a join a.services s join a.zonesIntervention z"
                    + " where a.statutCompte ="
                    + " be.profacile.menagefacile.domain.model.StatutCompte.VALIDEE and s.id ="
                    + " :serviceId and z.codePostal = :code")
    List<AideDomicile> rechercherEligibles(
            @org.springframework.data.repository.query.Param("serviceId") Long serviceId,
            @org.springframework.data.repository.query.Param("code") String codePostal);
}
