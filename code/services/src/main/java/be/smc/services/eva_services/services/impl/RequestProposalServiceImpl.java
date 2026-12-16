package be.smc.services.eva_services.services.impl;

import be.smc.services.eva_services.domain.enums.ServiceRequestStatus;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.RequestProposal;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import be.smc.services.eva_services.domain.repositories.EvaProviderRepository;
import be.smc.services.eva_services.domain.repositories.RequestProposalRepository;
import be.smc.services.eva_services.domain.repositories.ServiceRequestRepository;

import be.smc.services.eva_services.services.NotificationService;
import be.smc.services.eva_services.services.RequestProposalService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RequestProposalServiceImpl implements RequestProposalService {

    private final RequestProposalRepository proposalRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final EvaProviderRepository providerRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public RequestProposal createProposal(Long providerId, Long serviceRequestId, String message, BigDecimal price) {
        log.info("Creating proposal from provider {} for service request {}", providerId, serviceRequestId);
        
        // Vérifier si le prestataire existe
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        // Vérifier si la demande de service existe
        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));
        
        // Vérifier si la demande est ouverte aux propositions
        if (serviceRequest.getStatus() != ServiceRequestStatus.OPEN) {
            throw new IllegalStateException("Service request is not open for proposals. Current status: " + serviceRequest.getStatus());
        }
        
        // Vérifier si le prestataire a déjà fait une proposition pour cette demande
        Optional<RequestProposal> existingProposal = proposalRepository.findByProviderAndServiceRequest(provider, serviceRequest);
        if (existingProposal.isPresent()) {
            throw new IllegalStateException("Provider has already submitted a proposal for this service request");
        }
        
        // Créer la proposition
        RequestProposal proposal = RequestProposal.builder()
                .provider(provider)
                .serviceRequest(serviceRequest)
                .message(message)
                .price(price)
                .status(RequestProposal.ProposalStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
        
        RequestProposal savedProposal = proposalRepository.save(proposal);
        
        // Ajouter la proposition à la liste des propositions du prestataire
        provider.getProposals().add(savedProposal);
        providerRepository.save(provider);
        
        // Ajouter la proposition à la liste des propositions de la demande
        serviceRequest.getProposals().add(savedProposal);
        serviceRequestRepository.save(serviceRequest);
        
        // Envoyer une notification au client
        notificationService.sendProposalNotification(savedProposal.getId());
        
        return savedProposal;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RequestProposal> getProposalById(Long id) {
        log.debug("Fetching proposal by ID: {}", id);
        return proposalRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestProposal> getProposalsByServiceRequest(Long serviceRequestId) {
        log.debug("Fetching proposals for service request ID: {}", serviceRequestId);
        return proposalRepository.findByServiceRequest_Id(serviceRequestId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestProposal> getProposalsByProvider(Long providerId) {
        log.debug("Fetching proposals by provider ID: {}", providerId);
        return proposalRepository.findByProvider_UserId(providerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestProposal> getProposalsByStatus(RequestProposal.ProposalStatus status) {
        log.debug("Fetching proposals by status: {}", status);
        return proposalRepository.findByStatus(status);
    }

    @Override
    @Transactional
    public RequestProposal updateProposal(RequestProposal proposal) {
        log.info("Updating proposal ID: {}", proposal.getId());
        
        // Vérifier si la proposition existe
        if (!proposalRepository.existsById(proposal.getId())) {
            throw new IllegalArgumentException("Proposal not found with ID: " + proposal.getId());
        }
        
        return proposalRepository.save(proposal);
    }

    @Override
    @Transactional
    public RequestProposal updateProposalStatus(Long proposalId, RequestProposal.ProposalStatus status) {
        log.info("Updating proposal ID: {} to status: {}", proposalId, status);
        
        RequestProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found with ID: " + proposalId));
        
        // Vérifier les transitions d'état valides
        validateStatusTransition(proposal.getStatus(), status);
        
        proposal.setStatus(status);
        
        // Actions supplémentaires en fonction du nouvel état
        handleStatusSpecificActions(proposal, status);
        
        return proposalRepository.save(proposal);
    }

    @Override
    @Transactional
    public void deleteProposal(Long proposalId) {
        log.info("Deleting proposal ID: {}", proposalId);
        
        // Vérifier si la proposition existe
        if (!proposalRepository.existsById(proposalId)) {
            throw new IllegalArgumentException("Proposal not found with ID: " + proposalId);
        }
        
        // Récupérer la proposition pour mettre à jour les relations
        RequestProposal proposal = proposalRepository.findById(proposalId).orElseThrow();
        
        // Supprimer la référence dans le prestataire
        EvaProvider provider = proposal.getProvider();
        provider.getProposals().remove(proposal);
        providerRepository.save(provider);
        
        // Supprimer la référence dans la demande de service
        ServiceRequest serviceRequest = proposal.getServiceRequest();
        serviceRequest.getProposals().remove(proposal);
        serviceRequestRepository.save(serviceRequest);
        
        // Supprimer la proposition
        proposalRepository.deleteById(proposalId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestProposal> getProposalsForClient(Long clientId) {
        log.debug("Fetching proposals for client ID: {}", clientId);
        return proposalRepository.findAllProposalsForClient(clientId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RequestProposal> getProposalByServiceRequestAndProvider(Long serviceRequestId, Long providerId) {
        log.debug("Fetching proposal for service request ID: {} and provider ID: {}", serviceRequestId, providerId);
        return proposalRepository.findByServiceRequestAndProvider(serviceRequestId, providerId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countProposalsForServiceRequest(Long serviceRequestId) {
        log.debug("Counting proposals for service request ID: {}", serviceRequestId);
        
        // Récupérer la demande de service
        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));
        
        return proposalRepository.countByServiceRequest(serviceRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestProposal> getProposalsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        log.debug("Fetching proposals with price between {} and {}", minPrice, maxPrice);
        
        if (maxPrice != null) {
            if (minPrice != null) {
                // Les deux prix sont spécifiés - ici il faudrait une méthode personnalisée
                // qui n'est pas encore implémentée dans le repository
                throw new UnsupportedOperationException("Filtering by both min and max price is not yet implemented");
            } else {
                // Seulement maxPrice est spécifié
                return proposalRepository.findByPriceLessThanEqual(maxPrice);
            }
        } else if (minPrice != null) {
            // Seulement minPrice est spécifié - ici aussi il faudrait une méthode personnalisée
            throw new UnsupportedOperationException("Filtering by min price only is not yet implemented");
        } else {
            // Aucun prix n'est spécifié - retourner toutes les propositions
            return proposalRepository.findAll();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RequestProposal> getLowestPricedProposal(Long serviceRequestId) {
        log.debug("Fetching lowest priced proposal for service request ID: {}", serviceRequestId);
        
        // Récupérer la demande de service
        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));
        
        return proposalRepository.findFirstByServiceRequestOrderByPriceAsc(serviceRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestProposal> getActivePendingProposals(Long serviceRequestId) {
        log.debug("Fetching active pending proposals for service request ID: {}", serviceRequestId);
        return proposalRepository.findActivePendingProposals(serviceRequestId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestProposal> searchProposals(Long serviceRequestId, RequestProposal.ProposalStatus status, BigDecimal minPrice, BigDecimal maxPrice) {
        log.debug("Searching proposals for service request ID: {} with status: {}, min price: {}, max price: {}", 
                serviceRequestId, status, minPrice, maxPrice);
        return proposalRepository.searchProposals(serviceRequestId, status, minPrice, maxPrice);
    }

    /**
     * Valide les transitions d'état
     */
    private void validateStatusTransition(RequestProposal.ProposalStatus currentStatus, 
                                        RequestProposal.ProposalStatus newStatus) {
        boolean validTransition = false;
        
        switch (currentStatus) {
            case PENDING:
                // PENDING peut passer à VIEWED, ACCEPTED ou REJECTED
                validTransition = (newStatus == RequestProposal.ProposalStatus.VIEWED || 
                                 newStatus == RequestProposal.ProposalStatus.ACCEPTED || 
                                 newStatus == RequestProposal.ProposalStatus.REJECTED || 
                                 newStatus == RequestProposal.ProposalStatus.WITHDRAWN);
                break;
            case VIEWED:
                // VIEWED peut passer à ACCEPTED ou REJECTED
                validTransition = (newStatus == RequestProposal.ProposalStatus.ACCEPTED || 
                                 newStatus == RequestProposal.ProposalStatus.REJECTED || 
                                 newStatus == RequestProposal.ProposalStatus.WITHDRAWN);
                break;
            case ACCEPTED:
                // Une fois ACCEPTED, on ne peut plus changer l'état
                validTransition = false;
                break;
            case REJECTED:
                // Une fois REJECTED, on ne peut plus changer l'état
                validTransition = false;
                break;
            case WITHDRAWN:
                // Une fois WITHDRAWN, on ne peut plus changer l'état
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
    private void handleStatusSpecificActions(RequestProposal proposal, RequestProposal.ProposalStatus newStatus) {
        switch (newStatus) {
            case VIEWED:
                // Action à réaliser lorsque la proposition est vue
                // Rien de spécial à faire
                break;
            case ACCEPTED:
                // Lorsqu'une proposition est acceptée, mettre à jour la demande de service
                // et rejeter automatiquement les autres propositions
                acceptProposal(proposal);
                break;
            case REJECTED:
                // Envoyer une notification au prestataire
                notificationService.sendProposalRejectedNotification(proposal.getId());
                break;
            case WITHDRAWN:
                // Action à réaliser lorsque la proposition est retirée
                // Potentiellement envoyer une notification
                break;
            default:
                // Rien à faire pour les autres états
        }
    }
    
    /**
     * Accepte une proposition et gère les conséquences
     */
    private void acceptProposal(RequestProposal acceptedProposal) {
        log.info("Accepting proposal ID: {}", acceptedProposal.getId());
        
        ServiceRequest serviceRequest = acceptedProposal.getServiceRequest();
        EvaProvider selectedProvider = acceptedProposal.getProvider();
        
        // Mettre à jour la demande de service
        serviceRequest.setSelectedProvider(selectedProvider);
        serviceRequest.setStatus(ServiceRequestStatus.ASSIGNED);
        serviceRequestRepository.save(serviceRequest);
        
        // Rejeter toutes les autres propositions
        List<RequestProposal> otherProposals = proposalRepository.findByServiceRequest(serviceRequest);
        for (RequestProposal otherProposal : otherProposals) {
            if (!otherProposal.getId().equals(acceptedProposal.getId()) &&
                (otherProposal.getStatus() == RequestProposal.ProposalStatus.PENDING ||
                 otherProposal.getStatus() == RequestProposal.ProposalStatus.VIEWED)) {
                
                otherProposal.setStatus(RequestProposal.ProposalStatus.REJECTED);
                proposalRepository.save(otherProposal);
                
                // Envoyer une notification de rejet
                notificationService.sendProposalRejectedNotification(otherProposal.getId());
            }
        }
        
        // Envoyer une notification d'acceptation
        notificationService.sendProposalAcceptedNotification(acceptedProposal.getId());
    }
}