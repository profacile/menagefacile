package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import be.smc.services.eva_services.domain.models.SpecificAvailability;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for SpecificAvailability entity.
 * Provides methods to interact with provider's specific availability data in the database.
 */
@Repository
public interface SpecificAvailabilityRepository extends JpaRepository<SpecificAvailability, Long> {
    /**
     * Find all specific availabilities for a provider.
     */
    List<SpecificAvailability> findByProvider_UserId(Long providerId);

    /**
     * Find all specific availabilities within a date range for a provider.
     */
    @Query("SELECT a FROM SpecificAvailability a WHERE a.provider.userId = :providerId AND a.startTime >= :from AND a.endTime <= :to")
    List<SpecificAvailability> findByProviderAndDateRange(
            @Param("providerId") Long providerId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    /**
     * Find all specific availabilities for a service request.
     */
    List<SpecificAvailability> findByServiceRequest_Id(Long serviceRequestId);

    /**
     * Find all specific availabilities by reservation status.
     */
    List<SpecificAvailability> findByReserved(boolean reserved);

    /**
     * Find all specific availabilities for a provider.
     */
    List<SpecificAvailability> findByProvider(EvaProvider provider);

    /**
     * Find all specific availabilities for a service request.
     */
    List<SpecificAvailability> findByServiceRequest(ServiceRequest serviceRequest);

    /**
     * Find all specific availabilities for a provider by reservation status.
     */
    List<SpecificAvailability> findByProviderAndReserved(EvaProvider provider, boolean reserved);

    /**
     * Find all future specific availabilities for a provider.
     */
    List<SpecificAvailability> findByProviderAndStartTimeAfter(EvaProvider provider, LocalDateTime startAfter);

    /**
     * Find specific availabilities within a date range.
     */
    List<SpecificAvailability> findByProviderAndStartTimeBetween(
            EvaProvider provider,
            LocalDateTime rangeStart,
            LocalDateTime rangeEnd);

    /**
     * Find specific availabilities for a specific date (day-level granularity).
     */
    @Query("SELECT sa FROM SpecificAvailability sa " +
            "WHERE sa.provider.userId = :providerId " +
            "AND CAST(sa.startTime AS date) = CAST(:date AS date) " +
            "AND sa.reserved = false")
    List<SpecificAvailability> findAvailabilitiesForDate(
            @Param("providerId") Long providerId,
            @Param("date") LocalDateTime date);

    /**
     * Find specific availabilities that overlap with a time range.
     */
    @Query("SELECT sa FROM SpecificAvailability sa " +
            "WHERE sa.provider.userId = :providerId " +
            "AND sa.startTime < :endTime " +
            "AND sa.endTime > :startTime " +
            "AND sa.reserved = false")
    List<SpecificAvailability> findAvailabilitiesOverlappingWithTimeRange(
            @Param("providerId") Long providerId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * Check if a provider has any availability for a specific date.
     */
    @Query("SELECT COUNT(sa) > 0 FROM SpecificAvailability sa " +
            "WHERE sa.provider.userId = :providerId " +
            "AND CAST(sa.startTime AS date) = CAST(:date AS date) " +
            "AND sa.reserved = false")
    boolean hasAvailabilityForDate(@Param("providerId") Long providerId, @Param("date") LocalDateTime date);

    /**
     * Find next available slots for a provider.
     */
    @Query("SELECT sa FROM SpecificAvailability sa " +
            "WHERE sa.provider.userId = :providerId " +
            "AND sa.startTime > :now " +
            "AND sa.reserved = false " +
            "ORDER BY sa.startTime ASC")
    List<SpecificAvailability> findNextAvailableSlots(
            @Param("providerId") Long providerId,
            @Param("now") LocalDateTime now,
            Pageable pageable);

    /**
     * Find all availabilities that would be suitable for a service request.
     */
    @Query("SELECT sa FROM SpecificAvailability sa WHERE sa.provider.serviceType = :serviceType " +
            "AND sa.startTime >= :requestDateTime " +
            "AND (CAST(sa.endTime AS timestamp) - CAST(sa.startTime AS timestamp)) >= :durationMinutes * 60 * 1000 " +
            "AND sa.reserved = false")
    List<SpecificAvailability> findSuitableAvailabilitiesForService(
            @Param("serviceType") String serviceType,
            @Param("requestDateTime") LocalDateTime requestDateTime,
            @Param("durationMinutes") int durationMinutes);

    /**
     * Delete old unreserved availabilities.
     */
    @Modifying
    @Query("DELETE FROM SpecificAvailability sa " +
            "WHERE sa.endTime < :cutoffDate " +
            "AND sa.reserved = false")
    void deleteOldUnreservedAvailabilities(@Param("cutoffDate") LocalDateTime cutoffDate);
}