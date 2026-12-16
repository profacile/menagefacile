package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.enums.ServiceType;
import be.smc.services.eva_services.domain.models.EvaProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for EvaProvider entity.
 * Provides methods to interact with service provider data in the database.
 * The primary key is userId which is linked to EvaUser.
 */
@Repository
public interface EvaProviderRepository extends JpaRepository<EvaProvider, Long> {
    /**
     * Find a provider by the email of their associated user.
     */
    Optional<EvaProvider> findByEvaUser_Email(String email);

    /**
     * Find a provider by the username of their associated user.
     */
    Optional<EvaProvider> findByEvaUser_Username(String username);

    /**
     * Find all providers by service type.
     */
    List<EvaProvider> findByServiceType(ServiceType serviceType);

    /**
     * Find all verified providers.
     */
    @Query("SELECT p FROM EvaProvider p WHERE p.verified = true")
    List<EvaProvider> findAllVerified();

    /**
     * Find providers by skill name.
     */
    @Query("SELECT p FROM EvaProvider p JOIN p.skills s WHERE LOWER(s.skillName) = LOWER(:skillName)")
    List<EvaProvider> findBySkillName(@Param("skillName") String skillName);

    /**
     * Find providers with a minimum rating.
     */
    @Query("SELECT p FROM EvaProvider p WHERE p.avgRating >= :minRating")
    List<EvaProvider> findByMinimumRating(@Param("minRating") Float minRating);
}