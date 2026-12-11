package be.profacile.menagefacile.domain.repository;

import be.profacile.menagefacile.domain.model.AideDomicile;
import be.profacile.menagefacile.domain.model.StatutCompte;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Exercice : compléter JpaRepository et la recherche demandée. */
public interface AideDomicileRepository extends JpaRepository<AideDomicile, Long> {
    List<AideDomicile> findByStatutCompte(StatutCompte statutCompte);

    Optional<AideDomicile> findByEmail(String email);

    /**
     * Verrou du compte parent : sérialise aussi deux rendez-vous distincts du même planning. SQL
     * explicite, testé sur H2 ; compatible avec SELECT FOR UPDATE de PostgreSQL. Le verrou JPA du
     * sous-type JOINED ne produisait pas FOR UPDATE sur ce moteur.
     */
    @Query(value = "select id from utilisateur where id = :id for update", nativeQuery = true)
    Optional<Long> verrouillerCompte(@Param("id") Long id);

    default Optional<AideDomicile> findForModification(Long id) {
        return verrouillerCompte(id).flatMap(this::findById);
    }

    @Query(
            "select distinct a from AideDomicile a join a.services s join a.zonesIntervention z"
                    + " where a.statutCompte ="
                    + " be.profacile.menagefacile.domain.model.StatutCompte.VALIDEE and s.id ="
                    + " :serviceId and z.codePostal = :code")
    List<AideDomicile> rechercherEligibles(
            @Param("serviceId") Long serviceId, @Param("code") String codePostal);
}
