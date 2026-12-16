/*
package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.TestDataUtils;
import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class RequestProposalRepositoryTest extends BaseRepositoryTest {

    private EvaUser clientUser;
    private EvaClient client;
    private EvaUser provider1User;
    private EvaProvider provider1;
    private EvaUser provider2User;
    private EvaProvider provider2;
    private ServiceRequest serviceRequest;

    @BeforeEach
    void setUp() {
        cleanAllTables();
        
        // Create client
        clientUser = TestDataUtils.createUser(
                "clientUser", "client@example.com", "John", "Doe", 
                UserRole.CLIENT, true, evaUserRepository);
        client = TestDataUtils.createClient(
                clientUser, "123 Main St", evaClientRepository);
        
        // Create providers
        provider1User = TestDataUtils.createUser(
                "provider1", "provider1@example.com", "Jane", "Smith", 
                UserRole.PROVIDER, true, evaUserRepository);
        provider1 = TestDataUtils.createProvider(
                provider1User, "Professional plumber", "plumbing", true, evaProviderRepository);
        
        provider2User = TestDataUtils.createUser(
                "provider2", "provider2@example.com", "Bob", "Brown", 
                UserRole.PROVIDER, true, evaUserRepository);
        provider2 = TestDataUtils.createProvider(
                provider2User, "Another plumber", "plumbing", true, evaProviderRepository);
        
        // Create service request
        serviceRequest = TestDataUtils.createServiceRequest(
                client, "Fix leaky faucet", "plumbing", 
                "Kitchen faucet is leaking", "123 Main St", null, serviceRequestRepository);
        
        flushAndClear();
    }

    @AfterEach
    void tearDown() {
        cleanAllTables();
    }

    @Test
    void findByProvider_UserId_shouldReturnProposals_madeByProvider() {
        // Arrange
        RequestProposal proposal1 = TestDataUtils.createRequestProposal(
                serviceRequest, provider1, 
                new BigDecimal("100.00"), "I can fix it tomorrow", 
                requestProposalRepository);
        
        // Create another service request and proposal
        ServiceRequest anotherRequest = TestDataUtils.createServiceRequest(
                client, "Unclog drain", "plumbing", 
                "Bathroom sink is clogged", "123 Main St", null, serviceRequestRepository);
        
        RequestProposal proposal2 = TestDataUtils.createRequestProposal(
                anotherRequest, provider1, 
                new BigDecimal("80.00"), "Available this weekend", 
                requestProposalRepository);
        
        RequestProposal proposal3 = TestDataUtils.createRequestProposal(
                serviceRequest, provider2, 
                new BigDecimal("120.00"), "Can do it today for a higher price", 
                requestProposalRepository);
        
        flushAndClear();

        // Act
        List<RequestProposal> provider1Proposals = requestProposalRepository.findByProvider_UserId(provider1.getUserId());
        List<RequestProposal> provider2Proposals = requestProposalRepository.findByProvider_UserId(provider2.getUserId());

        // Assert
        assertThat(provider1Proposals).hasSize(2);
        assertThat(provider1Proposals).extracting("message").containsExactlyInAnyOrder(
                "I can fix it tomorrow", "Available this weekend");
        
        assertThat(provider2Proposals).hasSize(1);
        assertThat(provider2Proposals).extracting("message").containsExactly(
                "Can do it today for a higher price");
    }

    @Test
    void findByServiceRequest_Id_shouldReturnProposals_forSpecificRequest() {
        // Arrange
        RequestProposal proposal1 = TestDataUtils.createRequestProposal(
                serviceRequest, provider1, 
                new BigDecimal("100.00"), "I can fix it tomorrow", 
                requestProposalRepository);
        
        RequestProposal proposal2 = TestDataUtils.createRequestProposal(
                serviceRequest, provider2, 
                new BigDecimal("120.00"), "Can do it today for a higher price", 
                requestProposalRepository);
        
        // Create another service request and proposal
        ServiceRequest anotherRequest = TestDataUtils.createServiceRequest(
                client, "Unclog drain", "plumbing", 
                "Bathroom sink is clogged", "123 Main St", null, serviceRequestRepository);
        
        RequestProposal proposal3 = TestDataUtils.createRequestProposal(
                anotherRequest, provider1, 
                new BigDecimal("80.00"), "Available this weekend", 
                requestProposalRepository);
        
        flushAndClear();

        // Act
        List<RequestProposal> requestProposals = requestProposalRepository.findByServiceRequest_Id(serviceRequest.getId());
        List<RequestProposal> anotherRequestProposals = requestProposalRepository.findByServiceRequest_Id(anotherRequest.getId());

        // Assert
        assertThat(requestProposals).hasSize(2);
        assertThat(requestProposals).extracting("message").containsExactlyInAnyOrder(
                "I can fix it tomorrow", "Can do it today for a higher price");
        
        assertThat(anotherRequestProposals).hasSize(1);
        assertThat(anotherRequestProposals).extracting("message").containsExactly(
                "Available this weekend");
    }

    @Test
    void findByStatus_shouldReturnProposals_withSpecificStatus() {
        // Arrange
        RequestProposal proposal1 = TestDataUtils.createRequestProposal(
                serviceRequest, provider1, 
                new BigDecimal("100.00"), "I can fix it tomorrow", 
                requestProposalRepository);
        proposal1.setStatus(RequestProposal.ProposalStatus.PENDING);
        
        RequestProposal proposal2 = TestDataUtils.createRequestProposal(
                serviceRequest, provider2, 
                new BigDecimal("120.00"), "Can do it today for a higher price", 
                requestProposalRepository);
        proposal2.setStatus(RequestProposal.ProposalStatus.VIEWED);
        
        requestProposalRepository.saveAll(List.of(proposal1, proposal2));
        flushAndClear();

        // Act
        List<RequestProposal> pendingProposals = requestProposalRepository.findByStatus(RequestProposal.ProposalStatus.PENDING);
        List<RequestProposal> viewedProposals = requestProposalRepository.findByStatus(RequestProposal.ProposalStatus.VIEWED);

        // Assert
        assertThat(pendingProposals).hasSize(1);
        assertThat(pendingProposals).extracting("message").containsExactly(
                "I can fix it tomorrow");
        
        assertThat(viewedProposals).hasSize(1);
        assertThat(viewedProposals).extracting("message").containsExactly(
                "Can do it today for a higher price");
    }

    @Test
    void findByServiceRequestAndProvider_shouldReturnProposal_forSpecificRequestAndProvider() {
        // Arrange
        RequestProposal proposal1 = TestDataUtils.createRequestProposal(
                serviceRequest, provider1, 
                new BigDecimal("100.00"), "I can fix it tomorrow", 
                requestProposalRepository);
        
        RequestProposal proposal2 = TestDataUtils.createRequestProposal(
                serviceRequest, provider2, 
                new BigDecimal("120.00"), "Can do it today for a higher price", 
                requestProposalRepository);
        
        flushAndClear();

        // Act
        Optional<RequestProposal> foundProposal = requestProposalRepository.findByServiceRequestAndProvider(
                serviceRequest.getId(), provider1.getUserId());

        // Assert
        assertThat(foundProposal).isPresent();
        assertThat(foundProposal.get().getMessage()).isEqualTo("I can fix it tomorrow");
        assertThat(foundProposal.get().getPrice()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void findAllProposalsForClient_shouldReturnAllProposals_forRequestsByClient() {
        // Arrange
        RequestProposal proposal1 = TestDataUtils.createRequestProposal(
                serviceRequest, provider1, 
                new BigDecimal("100.00"), "I can fix it tomorrow", 
                requestProposalRepository);
        
        RequestProposal proposal2 = TestDataUtils.createRequestProposal(
                serviceRequest, provider2, 
                new BigDecimal("120.00"), "Can do it today for a higher price", 
                requestProposalRepository);
        
        // Create another service request and proposal
        ServiceRequest anotherRequest = TestDataUtils.createServiceRequest(
                client, "Unclog drain", "plumbing", 
                "Bathroom sink is clogged", "123 Main St", null, serviceRequestRepository);
        
        RequestProposal proposal3 = TestDataUtils.createRequestProposal(
                anotherRequest, provider1, 
                new BigDecimal("80.00"), "Available this weekend", 
                requestProposalRepository);
        
        flushAndClear();

        // Act
        List<RequestProposal> clientProposals = requestProposalRepository.findAllProposalsForClient(client.getUserId());

        // Assert
        assertThat(clientProposals).hasSize(3);
        assertThat(clientProposals).extracting("message").containsExactlyInAnyOrder(
                "I can fix it tomorrow", "Can do it today for a higher price", "Available this weekend");
    }

    @Test
    void findPriceLessThanEqual_shouldReturnProposals_belowPriceThreshold() {
        // Arrange
        RequestProposal proposal1 = TestDataUtils.createRequestProposal(
                serviceRequest, provider1, 
                new BigDecimal("100.00"), "Budget option", 
                requestProposalRepository);
        
        RequestProposal proposal2 = TestDataUtils.createRequestProposal(
                serviceRequest, provider2, 
                new BigDecimal("150.00"), "Premium service", 
                requestProposalRepository);
        
        flushAndClear();

        // Act
        List<RequestProposal> affordableProposals = requestProposalRepository.findByPriceLessThanEqual(new BigDecimal("120.00"));

        // Assert
        assertThat(affordableProposals).hasSize(1);
        assertThat(affordableProposals).extracting("message").containsExactly("Budget option");
    }

    @Test
    void findFirstByServiceRequestOrderByCreatedAtDesc_shouldReturnMostRecentProposal() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        
        RequestProposal proposal1 = TestDataUtils.createRequestProposal(
                serviceRequest, provider1, 
                new BigDecimal("100.00"), "First proposal", 
                requestProposalRepository);
        proposal1.setCreatedAt(now.minusDays(2));
        
        RequestProposal proposal2 = TestDataUtils.createRequestProposal(
                serviceRequest, provider2, 
                new BigDecimal("120.00"), "Latest proposal", 
                requestProposalRepository);
        proposal2.setCreatedAt(now);
        
        requestProposalRepository.saveAll(List.of(proposal1, proposal2));
        flushAndClear();

        // Act
        Optional<RequestProposal> latestProposal = requestProposalRepository.findFirstByServiceRequestOrderByCreatedAtDesc(serviceRequest);

        // Assert
        assertThat(latestProposal).isPresent();
        assertThat(latestProposal.get().getMessage()).isEqualTo("Latest proposal");
    }

    @Test
    void findFirstByServiceRequestOrderByPriceAsc_shouldReturnCheapestProposal() {
        // Arrange
        RequestProposal proposal1 = TestDataUtils.createRequestProposal(
                serviceRequest, provider1, 
                new BigDecimal("100.00"), "Budget option", 
                requestProposalRepository);
        
        RequestProposal proposal2 = TestDataUtils.createRequestProposal(
                serviceRequest, provider2, 
                new BigDecimal("120.00"), "Premium service", 
                requestProposalRepository);
        
        flushAndClear();

        // Act
        Optional<RequestProposal> cheapestProposal = requestProposalRepository.findFirstByServiceRequestOrderByPriceAsc(serviceRequest);

        // Assert
        assertThat(cheapestProposal).isPresent();
        assertThat(cheapestProposal.get().getMessage()).isEqualTo("Budget option");
        assertThat(cheapestProposal.get().getPrice()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void searchProposals_shouldReturnProposals_matchingMultipleCriteria() {
        // Arrange
        RequestProposal proposal1 = TestDataUtils.createRequestProposal(
                serviceRequest, provider1, 
                new BigDecimal("100.00"), "Budget option", 
                requestProposalRepository);
        proposal1.setStatus(RequestProposal.ProposalStatus.PENDING);
        
        RequestProposal proposal2 = TestDataUtils.createRequestProposal(
                serviceRequest, provider2, 
                new BigDecimal("150.00"), "Premium service", 
                requestProposalRepository);
        proposal2.setStatus(RequestProposal.ProposalStatus.PENDING);
        
        RequestProposal proposal3 = TestDataUtils.createRequestProposal(
                serviceRequest, provider2, 
                new BigDecimal("120.00"), "Mid-tier service", 
                requestProposalRepository);
        proposal3.setStatus(RequestProposal.ProposalStatus.VIEWED);
        
        requestProposalRepository.saveAll(List.of(proposal1, proposal2, proposal3));
        flushAndClear();

        // Act
        List<RequestProposal> pendingAffordableProposals = requestProposalRepository.searchProposals(
                serviceRequest.getId(), 
                RequestProposal.ProposalStatus.PENDING,
                new BigDecimal("80.00"), 
                new BigDecimal("120.00"));
        
        List<RequestProposal> allPendingProposals = requestProposalRepository.searchProposals(
                serviceRequest.getId(), 
                RequestProposal.ProposalStatus.PENDING,
                null, null);
        
        List<RequestProposal> midPriceRangeProposals = requestProposalRepository.searchProposals(
                serviceRequest.getId(), 
                null,
                new BigDecimal("110.00"), 
                new BigDecimal("140.00"));

        // Assert
        assertThat(pendingAffordableProposals).hasSize(1);
        assertThat(pendingAffordableProposals).extracting("message").containsExactly("Budget option");
        
        assertThat(allPendingProposals).hasSize(2);
        assertThat(allPendingProposals).extracting("message")
                .containsExactlyInAnyOrder("Budget option", "Premium service");
        
        assertThat(midPriceRangeProposals).hasSize(1);
        assertThat(midPriceRangeProposals).extracting("message").containsExactly("Mid-tier service");
    }
}*/
