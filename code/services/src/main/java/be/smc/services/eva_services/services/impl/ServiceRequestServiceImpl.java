package be.smc.services.eva_services.services.impl;

import be.smc.services.eva_services.domain.enums.ServiceRequestStatus;
import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import be.smc.services.eva_services.domain.repositories.EvaClientRepository;
import be.smc.services.eva_services.domain.repositories.EvaProviderRepository;
import be.smc.services.eva_services.domain.repositories.ServiceRequestRepository;
import be.smc.services.eva_services.services.NotificationService;
import be.smc.services.eva_services.services.ServiceRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceRequestServiceImpl implements ServiceRequestService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final EvaClientRepository clientRepository;
    private final EvaProviderRepository providerRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public ServiceRequest createServiceRequest(Long clientId, String title, String description,
                                               String serviceType, String location,
                                               String generalAvailability,
                                               Map<String, Object> additionalDetails) {
        log.info("Creating new service request for client ID: {}", clientId);

        // Récupérer le client
        EvaClient client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found with ID: " + clientId));

        // Créer la demande de service
        ServiceRequest serviceRequest = ServiceRequest.builder()
                .title(title)
                .description(description)
                .serviceType(serviceType)
                .location(location)
                .generalAvailability(generalAvailability)
                .status(ServiceRequestStatus.PENDING)
                .client(client)
                .additionalDetails(additionalDetails != null ? additionalDetails : new HashMap<>())
                .createdAt(LocalDateTime.now())
                .build();

        // Enregistrer la demande
        ServiceRequest savedRequest = serviceRequestRepository.save(serviceRequest);

        // Ajouter la demande à la liste des demandes du client
        client.getServiceRequests().add(savedRequest);
        clientRepository.save(client);

        // Envoyer des notifications si la demande est publiée (OPEN)
        if (serviceRequest.getStatus() == ServiceRequestStatus.OPEN) {
            notificationService.sendServiceRequestNotification(savedRequest.getId());
        }

        return savedRequest;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ServiceRequest> getServiceRequestById(Long id) {
        log.debug("Fetching service request by ID: {}", id);
        return serviceRequestRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequest> getClientServiceRequests(Long clientId) {
        log.debug("Fetching service requests for client ID: {}", clientId);
        return serviceRequestRepository.findByClient_UserId(clientId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequest> getProviderAssignedRequests(Long providerId) {
        log.debug("Fetching service requests assigned to provider ID: {}", providerId);
        return serviceRequestRepository.findBySelectedProvider_UserId(providerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequest> getServiceRequestsByType(String serviceType) {
        log.debug("Fetching service requests by type: {}", serviceType);
        return serviceRequestRepository.findByServiceType(serviceType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequest> getServiceRequestsByStatus(ServiceRequestStatus status) {
        log.debug("Fetching service requests by status: {}", status);
        return serviceRequestRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequest> getServiceRequestsByLocation(String location) {
        log.debug("Fetching service requests by location: {}", location);
        return serviceRequestRepository.findByLocationContainingIgnoreCase(location);
    }

    @Override
    @Transactional
    public ServiceRequest updateServiceRequest(ServiceRequest serviceRequest) {
        log.info("Updating service request ID: {}", serviceRequest.getId());

        // Vérifier si la demande existe
        if (!serviceRequestRepository.existsById(serviceRequest.getId())) {
            throw new IllegalArgumentException("Service request not found with ID: " + serviceRequest.getId());
        }

        return serviceRequestRepository.save(serviceRequest);
    }

    @Override
    @Transactional
    public ServiceRequest updateServiceRequestStatus(Long serviceRequestId, ServiceRequestStatus status) {
        log.info("Updating service request ID: {} to status: {}", serviceRequestId, status);

        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));

        // Vérifier les transitions d'état valides
        validateStatusTransition(serviceRequest.getStatus(), status);

        serviceRequest.setStatus(status);

        // Actions supplémentaires en fonction du nouvel état
        handleStatusSpecificActions(serviceRequest, status);

        return serviceRequestRepository.save(serviceRequest);
    }

    @Override
    @Transactional
    public ServiceRequest assignProviderToRequest(Long serviceRequestId, Long providerId) {
        log.info("Assigning provider ID: {} to service request ID: {}", providerId, serviceRequestId);

        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));

        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));

        // Vérifier que la demande est dans un état valide pour l'attribution
        if (serviceRequest.getStatus() != ServiceRequestStatus.OPEN &&
                serviceRequest.getStatus() != ServiceRequestStatus.PENDING) {
            throw new IllegalStateException("Cannot assign provider to service request with status: " + serviceRequest.getStatus());
        }

        serviceRequest.setSelectedProvider(provider);
        serviceRequest.setStatus(ServiceRequestStatus.ASSIGNED);

        return serviceRequestRepository.save(serviceRequest);
    }

    @Override
    @Transactional
    public ServiceRequest scheduleServiceRequest(Long serviceRequestId, LocalDateTime scheduledDate) {
        log.info("Scheduling service request ID: {} for date: {}", serviceRequestId, scheduledDate);

        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));

        // Vérifier que la demande a un prestataire assigné
        if (serviceRequest.getSelectedProvider() == null) {
            throw new IllegalStateException("Cannot schedule service request without an assigned provider");
        }

        // Vérifier que la date est dans le futur
        if (scheduledDate.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Scheduled date must be in the future");
        }

        serviceRequest.setScheduledDate(scheduledDate);
        serviceRequest.setStatus(ServiceRequestStatus.SCHEDULED);

        ServiceRequest savedRequest = serviceRequestRepository.save(serviceRequest);

        // Envoyer des rappels avant le rendez-vous
        notificationService.sendAppointmentReminderNotification(savedRequest.getId(), 24); // 24 heures avant

        return savedRequest;
    }

    @Override
    @Transactional
    public ServiceRequest completeServiceRequest(Long serviceRequestId) {
        log.info("Marking service request ID: {} as completed", serviceRequestId);

        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));

        // Vérifier que la demande est planifiée
        if (serviceRequest.getStatus() != ServiceRequestStatus.SCHEDULED) {
            throw new IllegalStateException("Only scheduled service requests can be marked as completed");
        }

        serviceRequest.setStatus(ServiceRequestStatus.COMPLETED);
        serviceRequest.setCompletedAt(LocalDateTime.now());

        ServiceRequest savedRequest = serviceRequestRepository.save(serviceRequest);

        // Demander une évaluation
        notificationService.sendReviewRequestNotification(savedRequest.getId());

        return savedRequest;
    }

    @Override
    @Transactional
    public ServiceRequest cancelServiceRequest(Long serviceRequestId) {
        log.info("Cancelling service request ID: {}", serviceRequestId);

        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));

        // Ne pas permettre l'annulation des demandes complétées
        if (serviceRequest.getStatus() == ServiceRequestStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a completed service request");
        }

        serviceRequest.setStatus(ServiceRequestStatus.CANCELLED);

        return serviceRequestRepository.save(serviceRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequest> getRecentServiceRequests(int days) {
        log.debug("Fetching service requests from the last {} days", days);
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return serviceRequestRepository.findRecentRequests(since);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequest> getMatchingRequestsForProvider(Long providerId) {
        log.debug("Fetching matching open requests for provider ID: {}", providerId);
        return serviceRequestRepository.findOpenRequestsMatchingProviderSkills(providerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequest> getOpenRequestsWithNoProposals() {
        log.debug("Fetching open service requests with no proposals");
        return serviceRequestRepository.findOpenRequestsWithNoProposals();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ServiceRequest> searchServiceRequests(ServiceRequestStatus status,
                                                      String serviceType,
                                                      String location,
                                                      Pageable pageable) {
        log.debug("Searching service requests with status: {}, type: {}, location: {}", status, serviceType, location);
        return serviceRequestRepository.searchServiceRequests(status, serviceType, location, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public long countServiceRequestsByStatus(ServiceRequestStatus status) {
        log.debug("Counting service requests with status: {}", status);
        return serviceRequestRepository.countByStatus(status);
    }

    /**
     * Valide les transitions d'état
     */
    private void validateStatusTransition(ServiceRequestStatus currentStatus,
                                          ServiceRequestStatus newStatus) {
        boolean validTransition = false;

        switch (currentStatus) {
            case PENDING:
                // PENDING peut passer à OPEN ou CANCELLED
                validTransition = (newStatus == ServiceRequestStatus.OPEN ||
                        newStatus == ServiceRequestStatus.CANCELLED);
                break;
            case OPEN:
                // OPEN peut passer à ASSIGNED ou CANCELLED
                validTransition = (newStatus == ServiceRequestStatus.ASSIGNED ||
                        newStatus == ServiceRequestStatus.CANCELLED);
                break;
            case ASSIGNED:
                // ASSIGNED peut passer à SCHEDULED ou CANCELLED
                validTransition = (newStatus == ServiceRequestStatus.SCHEDULED ||
                        newStatus == ServiceRequestStatus.CANCELLED);
                break;
            case SCHEDULED:
                // SCHEDULED peut passer à COMPLETED ou CANCELLED
                validTransition = (newStatus == ServiceRequestStatus.COMPLETED ||
                        newStatus == ServiceRequestStatus.CANCELLED);
                break;
            case COMPLETED:
                // Une fois COMPLETED, on ne peut plus changer l'état
                validTransition = false;
                break;
            case CANCELLED:
                // Une fois CANCELLED, on ne peut plus changer l'état
                validTransition = false;
                break;
            default:
                validTransition = false;
        }

        if (!validTransition) {
            throw new IllegalStateException(
                    String.format("Invalid status transition from %s to %s", currentStatus, newStatus)
            );
        }
    }

    /**
     * Effectue des actions spécifiques en fonction du nouvel état
     */
    private void handleStatusSpecificActions(ServiceRequest serviceRequest, ServiceRequestStatus newStatus) {
        switch (newStatus) {
            case OPEN:
                // Envoyer des notifications aux prestataires correspondants
                notificationService.sendServiceRequestNotification(serviceRequest.getId());
                break;
            case ASSIGNED:
                // Action à réaliser lors de l'attribution à un prestataire
                // Déjà géré dans assignProviderToRequest
                break;
            case SCHEDULED:
                // Action à réaliser lors de la planification
                // Déjà géré dans scheduleServiceRequest
                break;
            case COMPLETED:
                // Action à réaliser lors de la complétion
                // Déjà géré dans completeServiceRequest
                break;
            case CANCELLED:
                // Action à réaliser lors de l'annulation
                // Potentiellement envoyer une notification
                break;
            default:
                // Rien à faire pour les autres états
        }
    }
}