package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.enums.ServiceRequestStatus;
import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for ServiceRequest entity.
 * Provides methods to interact with service request data in the database.
 */
@Repository
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {
    /**
     * Find all service requests created by a specific client.
     */
    List<ServiceRequest> findByClient_UserId(Long clientId);

    /**
     * Find all service requests assigned to a specific provider.
     */
    List<ServiceRequest> findBySelectedProvider_UserId(Long providerId);

    /**
     * Find all service requests for a specific service type.
     */
    List<ServiceRequest> findByServiceType(String serviceType);

    /**
     * Find all service requests with a specific status.
     */
    List<ServiceRequest> findByStatus(ServiceRequestStatus status);

    /**
     * Find all service requests in a specific location.
     */
    List<ServiceRequest> findByLocation(String location);

    /**
     * Find all service requests by both service type and status.
     */
    @Query("SELECT sr FROM ServiceRequest sr WHERE LOWER(sr.serviceType) = LOWER(:serviceType) AND sr.status = :status")
    List<ServiceRequest> findByServiceTypeAndStatus(
            @Param("serviceType") String serviceType,
            @Param("status") ServiceRequestStatus status
    );

    /**
     * Find all service requests created since a specific date.
     */
    @Query("SELECT sr FROM ServiceRequest sr WHERE sr.createdAt >= :since")
    List<ServiceRequest> findRecentRequests(@Param("since") LocalDateTime since);

    /**
     * Find all service requests created by a specific client.
     */
    List<ServiceRequest> findByClient(EvaClient client);

    /**
     * Find all service requests created by a specific client with pagination.
     */
    Page<ServiceRequest> findByClient(EvaClient client, Pageable pageable);

    /**
     * Find all service requests assigned to a specific provider.
     */
    List<ServiceRequest> findBySelectedProvider(EvaProvider provider);

    /**
     * Find all service requests assigned to a specific provider with pagination.
     */
    Page<ServiceRequest> findBySelectedProvider(EvaProvider provider, Pageable pageable);

    /**
     * Find all service requests containing a specific location substring (case insensitive).
     */
    List<ServiceRequest> findByLocationContainingIgnoreCase(String location);

    /**
     * Find all service requests with a specific status and service type.
     */
    List<ServiceRequest> findByStatusAndServiceType(
            ServiceRequestStatus status,
            String serviceType);

    /**
     * Find all service requests scheduled after a specific date.
     */
    List<ServiceRequest> findByScheduledDateAfter(LocalDateTime date);

    /**
     * Find all service requests scheduled within a specific date range.
     */
    List<ServiceRequest> findByScheduledDateBetween(
            LocalDateTime startDate,
            LocalDateTime endDate);

    /**
     * Find the most recent service request for a specific client.
     */
    Optional<ServiceRequest> findFirstByClientOrderByCreatedAtDesc(EvaClient client);

    /**
     * Find all open service requests matching a provider's skills.
     */
    @Query("SELECT sr FROM ServiceRequest sr " +
            "WHERE sr.status = 'OPEN' " +
            "AND EXISTS (" +
            "  SELECT 1 FROM ProviderSkill ps " +
            "  WHERE ps.provider.userId = :providerId " +
            "  AND LOWER(ps.skillName) = LOWER(sr.serviceType))")
    List<ServiceRequest> findOpenRequestsMatchingProviderSkills(@Param("providerId") Long providerId);

    /**
     * Count service requests by status.
     */
    long countByStatus(ServiceRequestStatus status);

    /**
     * Find all open service requests with no proposals.
     */
    @Query("SELECT sr FROM ServiceRequest sr " +
            "LEFT JOIN sr.proposals p " +
            "GROUP BY sr.id " +
            "HAVING COUNT(p) = 0 AND sr.status = 'OPEN'")
    List<ServiceRequest> findOpenRequestsWithNoProposals();

    /**
     * Search service requests by various criteria.
     */
    @Query("SELECT sr FROM ServiceRequest sr " +
            "WHERE (:status IS NULL OR sr.status = :status) " +
            "AND (:serviceType IS NULL OR LOWER(sr.serviceType) = LOWER(:serviceType)) " +
            "AND (:location IS NULL OR LOWER(sr.location) LIKE LOWER(CONCAT('%', :location, '%')))")
    Page<ServiceRequest> searchServiceRequests(
            @Param("status") ServiceRequestStatus status,
            @Param("serviceType") String serviceType,
            @Param("location") String location,
            Pageable pageable);
}