package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.enums.SkilLevel;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.ProviderSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for ProviderSkill entity.
 * Provides methods to interact with provider skill data in the database.
 */
@Repository
public interface ProviderSkillRepository extends JpaRepository<ProviderSkill, Long> {
    /**
     * Find all skills for a specific provider.
     */
    List<ProviderSkill> findByProvider_UserId(Long providerId);

    /**
     * Find all skills with a specific name.
     */
    List<ProviderSkill> findBySkillName(String skillName);

    /**
     * Find all skills with a specific name and certification status.
     */
    List<ProviderSkill> findBySkillNameAndHasCertification(String skillName, boolean hasCertification);

    /**
     * Find all skills for a provider.
     */
    List<ProviderSkill> findByProvider(EvaProvider provider);

    /**
     * Find a specific skill by name for a provider (case insensitive).
     */
    Optional<ProviderSkill> findByProviderAndSkillNameIgnoreCase(EvaProvider provider, String skillName);

    /**
     * Find skills by experience years greater than or equal to a threshold.
     */
    List<ProviderSkill> findByProviderAndExperienceYearsGreaterThanEqual(EvaProvider provider, int years);

    /**
     * Find all certified skills for a provider.
     */
    List<ProviderSkill> findByProviderAndHasCertification(EvaProvider provider, boolean hasCertification);

    /**
     * Find skills by level.
     */
    List<ProviderSkill> findByProviderAndSkillLevel(EvaProvider provider, SkilLevel skillLevel);

    /**
     * Find providers that have a specific skill (case insensitive).
     */
    @Query("SELECT DISTINCT ps.provider FROM ProviderSkill ps WHERE LOWER(ps.skillName) = LOWER(:skillName)")
    List<EvaProvider> findProvidersBySkill(@Param("skillName") String skillName);

    /**
     * Find providers that have multiple skills (all of them).
     */
    @Query("SELECT p FROM EvaProvider p WHERE " +
            "(SELECT COUNT(DISTINCT LOWER(ps.skillName)) FROM ProviderSkill ps " +
            "WHERE ps.provider = p AND LOWER(ps.skillName) IN :skillNames) = :skillCount")
    List<EvaProvider> findProvidersBySkills(
            @Param("skillNames") List<String> skillNames,
            @Param("skillCount") long skillCount);

    /**
     * Find providers with certified skills in a specific area (case insensitive).
     */
    @Query("SELECT DISTINCT ps.provider FROM ProviderSkill ps " +
            "WHERE ps.hasCertification = true " +
            "AND LOWER(ps.skillName) LIKE LOWER(CONCAT('%', :skillArea, '%'))")
    List<EvaProvider> findProvidersWithCertifiedSkillsInArea(@Param("skillArea") String skillArea);

    /**
     * Count the number of skills a provider has.
     */
    long countByProvider(EvaProvider provider);

    /**
     * Find all certified providers for a specific skill (case insensitive).
     */
    @Query("SELECT DISTINCT ps.provider FROM ProviderSkill ps " +
            "WHERE ps.hasCertification = true " +
            "AND LOWER(ps.skillName) = LOWER(:skillName)")
    List<EvaProvider> findCertifiedProvidersForSkill(@Param("skillName") String skillName);

    /**
     * Find all skills in a specific category.
     */
    @Query("SELECT ps FROM ProviderSkill ps " +
            "WHERE LOWER(ps.skillName) LIKE LOWER(CONCAT(:category, ':%'))")
    List<ProviderSkill> findSkillsByCategory(@Param("category") String category);

    /**
     * Check if a provider has a specific skill at expert level.
     */
    @Query("SELECT COUNT(ps) > 0 FROM ProviderSkill ps " +
            "WHERE ps.provider.userId = :providerId " +
            "AND LOWER(ps.skillName) = LOWER(:skillName) " +
            "AND ps.skillLevel = 'EXPERT'")
    boolean hasExpertSkill(@Param("providerId") Long providerId, @Param("skillName") String skillName);
}