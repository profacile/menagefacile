package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.GeneralAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * Repository for GeneralAvailability entity.
 * Provides methods to interact with provider's general availability data in the database.
 */
@Repository
public interface GeneralAvailabilityRepository extends JpaRepository<GeneralAvailability, Long> {
    /**
     * Find all availabilities for a specific provider.
     */
    List<GeneralAvailability> findByProvider_UserId(Long providerId);

    /**
     * Find all availabilities for a specific provider with a specific active status.
     */
    List<GeneralAvailability> findByProvider_UserIdAndActive(Long providerId, boolean active);

    /**
     * Find all availabilities for a specific day of week.
     */
    List<GeneralAvailability> findByDayOfWeek(DayOfWeek dayOfWeek);

    /**
     * Find all availabilities for a provider.
     */
    List<GeneralAvailability> findByProvider(EvaProvider provider);

    /**
     * Find all active availabilities for a provider.
     */
    List<GeneralAvailability> findByProviderAndActive(EvaProvider provider, boolean active);

    /**
     * Find availability for a specific day of week.
     */
    List<GeneralAvailability> findByProviderAndDayOfWeek(EvaProvider provider, DayOfWeek dayOfWeek);

    /**
     * Find availabilities for multiple days of week.
     */
    List<GeneralAvailability> findByProviderAndDayOfWeekIn(EvaProvider provider, List<DayOfWeek> daysOfWeek);

    /**
     * Find availabilities that include a specific time.
     */
    @Query("SELECT ga FROM GeneralAvailability ga " +
            "WHERE ga.provider.userId = :providerId " +
            "AND ga.dayOfWeek = :dayOfWeek " +
            "AND ga.startTime <= :time " +
            "AND ga.endTime > :time " +
            "AND ga.active = true")
    List<GeneralAvailability> findAvailabilitiesForTime(
            @Param("providerId") Long providerId,
            @Param("dayOfWeek") DayOfWeek dayOfWeek,
            @Param("time") LocalTime time);

    /**
     * Find providers available on a specific day.
     */
    @Query("SELECT DISTINCT ga.provider FROM GeneralAvailability ga " +
            "WHERE ga.dayOfWeek = :dayOfWeek " +
            "AND ga.active = true")
    List<EvaProvider> findProvidersAvailableOnDay(@Param("dayOfWeek") DayOfWeek dayOfWeek);

    /**
     * Find providers available at a specific day and time.
     */
    @Query("SELECT DISTINCT ga.provider FROM GeneralAvailability ga " +
            "WHERE ga.dayOfWeek = :dayOfWeek " +
            "AND ga.startTime <= :time " +
            "AND ga.endTime > :time " +
            "AND ga.active = true")
    List<EvaProvider> findProvidersAvailableAtTime(
            @Param("dayOfWeek") DayOfWeek dayOfWeek,
            @Param("time") LocalTime time);

    /**
     * Check if a provider is available at a specific day and time.
     */
    @Query("SELECT COUNT(ga) > 0 FROM GeneralAvailability ga " +
            "WHERE ga.provider.userId = :providerId " +
            "AND ga.dayOfWeek = :dayOfWeek " +
            "AND ga.startTime <= :time " +
            "AND ga.endTime > :time " +
            "AND ga.active = true")
    boolean isProviderAvailable(
            @Param("providerId") Long providerId,
            @Param("dayOfWeek") DayOfWeek dayOfWeek,
            @Param("time") LocalTime time);

    /**
     * Find providers with availability during a specific time range.
     */
    @Query("SELECT DISTINCT ga.provider FROM GeneralAvailability ga " +
            "WHERE ga.dayOfWeek = :dayOfWeek " +
            "AND ga.startTime <= :endTime " +
            "AND ga.endTime >= :startTime " +
            "AND ga.active = true")
    List<EvaProvider> findProvidersAvailableDuringTimeRange(
            @Param("dayOfWeek") DayOfWeek dayOfWeek,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime);

    /**
     * Find providers available on weekends.
     */
    @Query("SELECT DISTINCT ga.provider FROM GeneralAvailability ga " +
            "WHERE ga.dayOfWeek IN ('SATURDAY', 'SUNDAY') " +
            "AND ga.active = true")
    List<EvaProvider> findProvidersAvailableOnWeekends();

    @Query("SELECT DISTINCT ga.provider FROM GeneralAvailability ga " +
            "WHERE ga.startTime >= :eveningStartTime AND ga.active = true")
    List<EvaProvider> findProvidersAvailableEvenings(@Param("eveningStartTime") LocalTime eveningStartTime);


}