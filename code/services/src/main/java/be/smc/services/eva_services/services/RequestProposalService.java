package be.smc.services.eva_services.services;

import be.smc.services.eva_services.domain.models.RequestProposal;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des propositions de service
 */
public interface RequestProposalService {
    RequestProposal createProposal(Long providerId, Long serviceRequestId, String message, BigDecimal price);
    Optional<RequestProposal> getProposalById(Long id);
    List<RequestProposal> getProposalsByServiceRequest(Long serviceRequestId);
    List<RequestProposal> getProposalsByProvider(Long providerId);
    List<RequestProposal> getProposalsByStatus(RequestProposal.ProposalStatus status);
    RequestProposal updateProposal(RequestProposal proposal);
    RequestProposal updateProposalStatus(Long proposalId, RequestProposal.ProposalStatus status);
    void deleteProposal(Long proposalId);
    List<RequestProposal> getProposalsForClient(Long clientId);
    Optional<RequestProposal> getProposalByServiceRequestAndProvider(Long serviceRequestId, Long providerId);
    long countProposalsForServiceRequest(Long serviceRequestId);
    List<RequestProposal> getProposalsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);
    Optional<RequestProposal> getLowestPricedProposal(Long serviceRequestId);
    List<RequestProposal> getActivePendingProposals(Long serviceRequestId);
    List<RequestProposal> searchProposals(Long serviceRequestId, RequestProposal.ProposalStatus status, BigDecimal minPrice, BigDecimal maxPrice);
}
