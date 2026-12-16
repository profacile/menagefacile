package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.RequestProposal;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for RequestProposal entity.
 * Provides methods to interact with service proposal data in the database.
 */
@Repository
public interface RequestProposalRepository extends JpaRepository<RequestProposal, Long> {
    /**
     * Find all proposals made by a specific provider.
     */
    List<RequestProposal> findByProvider_UserId(Long providerId);

    /**
     * Find all proposals for a specific service request.
     */
    List<RequestProposal> findByServiceRequest_Id(Long serviceRequestId);

    /**
     * Find all proposals with a specific status.
     */
    List<RequestProposal> findByStatus(RequestProposal.ProposalStatus status);

    /**
     * Find a proposal by service request and provider.
     */
    @Query("SELECT rp FROM RequestProposal rp WHERE rp.serviceRequest.id = :requestId AND rp.provider.userId = :providerId")
    Optional<RequestProposal> findByServiceRequestAndProvider(
            @Param("requestId") Long requestId,
            @Param("providerId") Long providerId
    );

    /**
     * Find all proposals received by a specific client.
     */
    @Query("SELECT rp FROM RequestProposal rp WHERE rp.serviceRequest.client.userId = :clientId")
    List<RequestProposal> findAllProposalsForClient(@Param("clientId") Long clientId);

    /**
     * Find all proposals for a specific service request.
     */
    List<RequestProposal> findByServiceRequest(ServiceRequest serviceRequest);

    /**
     * Find all proposals for a specific service request with pagination.
     */
    Page<RequestProposal> findByServiceRequest(ServiceRequest serviceRequest, Pageable pageable);

    /**
     * Find all proposals made by a specific provider.
     */
    List<RequestProposal> findByProvider(EvaProvider provider);

    /**
     * Find all proposals made by a specific provider with pagination.
     */
    Page<RequestProposal> findByProvider(EvaProvider provider, Pageable pageable);

    /**
     * Find proposals by service request and status.
     */
    List<RequestProposal> findByServiceRequestAndStatus(
            ServiceRequest serviceRequest,
            RequestProposal.ProposalStatus status);

    /**
     * Find a proposal by provider and service request.
     */
    Optional<RequestProposal> findByProviderAndServiceRequest(
            EvaProvider provider,
            ServiceRequest serviceRequest);

    /**
     * Count the number of proposals for a service request.
     */
    long countByServiceRequest(ServiceRequest serviceRequest);

    /**
     * Find proposals with prices below a certain amount.
     */
    List<RequestProposal> findByPriceLessThanEqual(BigDecimal maxPrice);

    /**
     * Find the most recent proposal for a service request.
     */
    Optional<RequestProposal> findFirstByServiceRequestOrderByCreatedAtDesc(ServiceRequest serviceRequest);

    /**
     * Find the lowest priced proposal for a service request.
     */
    Optional<RequestProposal> findFirstByServiceRequestOrderByPriceAsc(ServiceRequest serviceRequest);

    /**
     * Find proposals created after a certain date.
     */
    List<RequestProposal> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Find all pending or viewed proposals for a service request.
     */
    @Query("SELECT p FROM RequestProposal p " +
            "WHERE p.serviceRequest.id = :requestId " +
            "AND p.status IN ('PENDING', 'VIEWED')")
    List<RequestProposal> findActivePendingProposals(@Param("requestId") Long requestId);

    /**
     * Find all proposals with a specific status made by a provider.
     */
    List<RequestProposal> findByProviderAndStatus(
            EvaProvider provider,
            RequestProposal.ProposalStatus status);

    /**
     * Search proposals by various criteria.
     */
    @Query("SELECT p FROM RequestProposal p " +
            "WHERE p.serviceRequest.id = :requestId " +
            "AND (:status IS NULL OR p.status = :status) " +
            "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
            "AND (:maxPrice IS NULL OR p.price <= :maxPrice)")
    List<RequestProposal> searchProposals(
            @Param("requestId") Long requestId,
            @Param("status") RequestProposal.ProposalStatus status,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice);
}