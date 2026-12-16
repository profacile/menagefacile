package be.smc.services.eva_services.services;

import be.smc.services.eva_services.domain.enums.ServiceRequestStatus;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service pour la gestion des demandes de service
 */
public interface ServiceRequestService {
    ServiceRequest createServiceRequest(Long clientId, String title, String description, String serviceType, String location, String generalAvailability, Map<String, Object> additionalDetails);
    Optional<ServiceRequest> getServiceRequestById(Long id);
    List<ServiceRequest> getClientServiceRequests(Long clientId);
    List<ServiceRequest> getProviderAssignedRequests(Long providerId);
    List<ServiceRequest> getServiceRequestsByType(String serviceType);
    List<ServiceRequest> getServiceRequestsByStatus(ServiceRequestStatus status);
    List<ServiceRequest> getServiceRequestsByLocation(String location);
    ServiceRequest updateServiceRequest(ServiceRequest serviceRequest);
    ServiceRequest updateServiceRequestStatus(Long serviceRequestId, ServiceRequestStatus status);
    ServiceRequest assignProviderToRequest(Long serviceRequestId, Long providerId);
    ServiceRequest scheduleServiceRequest(Long serviceRequestId, LocalDateTime scheduledDate);
    ServiceRequest completeServiceRequest(Long serviceRequestId);
    ServiceRequest cancelServiceRequest(Long serviceRequestId);
    List<ServiceRequest> getRecentServiceRequests(int days);
    List<ServiceRequest> getMatchingRequestsForProvider(Long providerId);
    List<ServiceRequest> getOpenRequestsWithNoProposals();
    Page<ServiceRequest> searchServiceRequests(ServiceRequestStatus status, String serviceType, String location, Pageable pageable);
    long countServiceRequestsByStatus(ServiceRequestStatus status);
}