/*
package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.TestDataUtils;
import be.smc.services.eva_services.domain.enums.ServiceRequestStatus;
import be.smc.services.eva_services.domain.enums.SkilLevel;
import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.EvaUser;
import be.smc.services.eva_services.domain.models.ProviderSkill;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class ServiceRequestRepositoryTest extends BaseRepositoryTest {

    private EvaUser clientUser;
    private EvaClient client;
    private EvaUser providerUser;
    private EvaProvider provider;

    @BeforeEach
    void setUp() {
        cleanAllTables();

        // Create client
        clientUser = TestDataUtils.createUser(
                "clientUser", "client@example.com", "John", "Doe",
                UserRole.CLIENT, true, evaUserRepository);
        client = TestDataUtils.createClient(
                clientUser, "123 Main St", evaClientRepository);

        // Create provider
        providerUser = TestDataUtils.createUser(
                "providerUser", "provider@example.com", "Jane", "Smith",
                UserRole.PROVIDER, true, evaUserRepository);
        provider = TestDataUtils.createProvider(
                providerUser, "Professional plumber", "plumbing", true, evaProviderRepository);

        flushAndClear();
    }

    @AfterEach
    void tearDown() {
        cleanAllTables();
    }

    @Test
    void findByClient_UserId_shouldReturnRequests_forSpecificClient() {
        // Arrange
        ServiceRequest request1 = TestDataUtils.createServiceRequest(
                client, "Fix leaky faucet", "plumbing",
                "Kitchen faucet is leaking", "123 Main St", null, serviceRequestRepository);
        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Repair toilet", "plumbing",
                "Toilet is running constantly", "123 Main St", null, serviceRequestRepository);

        // Create another client and request
        EvaUser otherClientUser = TestDataUtils.createUser(
                "otherClient", "other@example.com", "Bob", "Brown",
                UserRole.CLIENT, true, evaUserRepository);
        EvaClient otherClient = TestDataUtils.createClient(
                otherClientUser, "456 Oak St", evaClientRepository);
        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                otherClient, "Fix electrical outlet", "electrical",
                "Outlet not working", "456 Oak St", null, serviceRequestRepository);

        flushAndClear();

        // Act
        List<ServiceRequest> clientRequests = serviceRequestRepository.findByClient_UserId(client.getUserId());

        // Assert
        assertThat(clientRequests).hasSize(2);
        assertThat(clientRequests).extracting("title").containsExactlyInAnyOrder(
                "Fix leaky faucet", "Repair toilet");
    }

    @Test
    void findBySelectedProvider_UserId_shouldReturnRequests_assignedToProvider() {
        // Arrange
        ServiceRequest request1 = TestDataUtils.createServiceRequest(
                client, "Fix leaky faucet", "plumbing",
                "Kitchen faucet is leaking", "123 Main St", provider, serviceRequestRepository);
        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Repair toilet", "plumbing",
                "Toilet is running constantly", "123 Main St", provider, serviceRequestRepository);
        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Unclog drain", "plumbing",
                "Bathroom sink is clogged", "123 Main St", null, serviceRequestRepository);

        flushAndClear();

        // Act
        List<ServiceRequest> providerRequests = serviceRequestRepository.findBySelectedProvider_UserId(provider.getUserId());

        // Assert
        assertThat(providerRequests).hasSize(2);
        assertThat(providerRequests).extracting("title").containsExactlyInAnyOrder(
                "Fix leaky faucet", "Repair toilet");
    }

    @Test
    void findByServiceType_shouldReturnRequests_ofSpecificType() {
        // Arrange
        ServiceRequest request1 = TestDataUtils.createServiceRequest(
                client, "Fix leaky faucet", "plumbing",
                "Kitchen faucet is leaking", "123 Main St", null, serviceRequestRepository);
        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Repair toilet", "plumbing",
                "Toilet is running constantly", "123 Main St", null, serviceRequestRepository);
        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Fix electrical outlet", "electrical",
                "Outlet not working", "123 Main St", null, serviceRequestRepository);

        flushAndClear();

        // Act
        List<ServiceRequest> plumbingRequests = serviceRequestRepository.findByServiceType("plumbing");
        List<ServiceRequest> electricalRequests = serviceRequestRepository.findByServiceType("electrical");

        // Assert
        assertThat(plumbingRequests).hasSize(2);
        assertThat(plumbingRequests).extracting("title").containsExactlyInAnyOrder(
                "Fix leaky faucet", "Repair toilet");

        assertThat(electricalRequests).hasSize(1);
        assertThat(electricalRequests).extracting("title").containsExactly("Fix electrical outlet");
    }

    @Test
    void findByStatus_shouldReturnRequests_withSpecificStatus() {
        // Arrange
        ServiceRequest request1 = TestDataUtils.createServiceRequest(
                client, "Fix leaky faucet", "plumbing",
                "Kitchen faucet is leaking", "123 Main St", null, serviceRequestRepository);
        request1.setStatus(ServiceRequestStatus.OPEN);

        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Repair toilet", "plumbing",
                "Toilet is running constantly", "123 Main St", null, serviceRequestRepository);
        request2.setStatus(ServiceRequestStatus.IN_PROGRESS);

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Fix electrical outlet", "electrical",
                "Outlet not working", "123 Main St", null, serviceRequestRepository);
        request3.setStatus(ServiceRequestStatus.OPEN);

        serviceRequestRepository.saveAll(List.of(request1, request2, request3));
        flushAndClear();

        // Act
        List<ServiceRequest> openRequests = serviceRequestRepository.findByStatus(ServiceRequestStatus.OPEN);
        List<ServiceRequest> inProgressRequests = serviceRequestRepository.findByStatus(ServiceRequestStatus.IN_PROGRESS);

        // Assert
        assertThat(openRequests).hasSize(2);
        assertThat(openRequests).extracting("title").containsExactlyInAnyOrder(
                "Fix leaky faucet", "Fix electrical outlet");

        assertThat(inProgressRequests).hasSize(1);
        assertThat(inProgressRequests).extracting("title").containsExactly("Repair toilet");
    }

    @Test
    void findByServiceTypeAndStatus_shouldReturnRequests_matchingBothCriteria() {
        // Arrange
        ServiceRequest request1 = TestDataUtils.createServiceRequest(
                client, "Fix leaky faucet", "plumbing",
                "Kitchen faucet is leaking", "123 Main St", null, serviceRequestRepository);
        request1.setStatus(ServiceRequestStatus.OPEN);

        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Repair toilet", "plumbing",
                "Toilet is running constantly", "123 Main St", null, serviceRequestRepository);
        request2.setStatus(ServiceRequestStatus.IN_PROGRESS);

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Fix electrical outlet", "electrical",
                "Outlet not working", "123 Main St", null, serviceRequestRepository);
        request3.setStatus(ServiceRequestStatus.OPEN);

        serviceRequestRepository.saveAll(List.of(request1, request2, request3));
        flushAndClear();

        // Act
        List<ServiceRequest> openPlumbingRequests = serviceRequestRepository.findByServiceTypeAndStatus(
                "plumbing", ServiceRequestStatus.OPEN);
        List<ServiceRequest> openElectricalRequests = serviceRequestRepository.findByServiceTypeAndStatus(
                "electrical", ServiceRequestStatus.OPEN);

        // Assert
        assertThat(openPlumbingRequests).hasSize(1);
        assertThat(openPlumbingRequests).extracting("title").containsExactly("Fix leaky faucet");

        assertThat(openElectricalRequests).hasSize(1);
        assertThat(openElectricalRequests).extracting("title").containsExactly("Fix electrical outlet");
    }

    @Test
    void findRecentRequests_shouldReturnRequests_createdAfterSpecificDate() {
        // Arrange
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        LocalDateTime lastWeek = LocalDateTime.now().minusDays(7);

        ServiceRequest request1 = TestDataUtils.createServiceRequest(
                client, "Recent request 1", "plumbing",
                "Recent request description", "123 Main St", null, serviceRequestRepository);

        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Recent request 2", "electrical",
                "Another recent request", "123 Main St", null, serviceRequestRepository);

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Old request", "plumbing",
                "Old request description", "123 Main St", null, serviceRequestRepository);

        // Manually set created date for the old request
        request3.setCreatedAt(lastWeek);
        serviceRequestRepository.save(request3);

        flushAndClear();

        // Act
        List<ServiceRequest> recentRequests = serviceRequestRepository.findRecentRequests(yesterday);

        // Assert
        assertThat(recentRequests).hasSize(2);
        assertThat(recentRequests).extracting("title").containsExactlyInAnyOrder(
                "Recent request 1", "Recent request 2");
    }

    @Test
    void findByLocationContainingIgnoreCase_shouldReturnRequests_withMatchingLocation() {
        // Arrange
        ServiceRequest request1 = TestDataUtils.createServiceRequest(
                client, "Request in Brussels", "plumbing",
                "Description", "Brussels City Center", null, serviceRequestRepository);

        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Request in Antwerp", "plumbing",
                "Description", "Antwerp Downtown", null, serviceRequestRepository);

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Another Brussels request", "electrical",
                "Description", "Brussels Suburbs", null, serviceRequestRepository);

        flushAndClear();

        // Act
        List<ServiceRequest> brusselsRequests = serviceRequestRepository.findByLocationContainingIgnoreCase("brussels");
        List<ServiceRequest> antwerpRequests = serviceRequestRepository.findByLocationContainingIgnoreCase("antwerp");

        // Assert
        assertThat(brusselsRequests).hasSize(2);
        assertThat(brusselsRequests).extracting("title").containsExactlyInAnyOrder(
                "Request in Brussels", "Another Brussels request");

        assertThat(antwerpRequests).hasSize(1);
        assertThat(antwerpRequests).extracting("title").containsExactly("Request in Antwerp");
    }

    @Test
    void findOpenRequestsMatchingProviderSkills_shouldReturnRequests_matchingProviderSkills() {
        // Arrange
        ProviderSkill plumbingSkill = TestDataUtils.createProviderSkill(
                provider, "plumbing", SkilLevel.EXPERT, providerSkillRepository);

        ServiceRequest request1 = TestDataUtils.createServiceRequest(
                client, "Fix leaky faucet", "plumbing",
                "Kitchen faucet is leaking", "123 Main St", null, serviceRequestRepository);
        request1.setStatus(ServiceRequestStatus.OPEN);

        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Fix electrical outlet", "electrical",
                "Outlet not working", "123 Main St", null, serviceRequestRepository);
        request2.setStatus(ServiceRequestStatus.OPEN);

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Repair toilet", "plumbing",
                "Toilet is running constantly", "123 Main St", null, serviceRequestRepository);
        request3.setStatus(ServiceRequestStatus.CLOSED);

        serviceRequestRepository.saveAll(List.of(request1, request2, request3));
        flushAndClear();

        // Act
        List<ServiceRequest> matchingRequests = serviceRequestRepository.findOpenRequestsMatchingProviderSkills(provider.getUserId());

        // Assert
        assertThat(matchingRequests).hasSize(1);
        assertThat(matchingRequests).extracting("title").containsExactly("Fix leaky faucet");
    }

    @Test
    void searchServiceRequests_shouldReturnRequests_matchingMultipleCriteria() {
        // Arrange
        ServiceRequest request1 = TestDataUtils.createServiceRequest(
                client, "Fix leaky faucet in Brussels", "plumbing",
                "Kitchen faucet is leaking", "Brussels City Center", null, serviceRequestRepository);
        request1.setStatus(ServiceRequestStatus.OPEN);

        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Fix electrical outlet in Brussels", "electrical",
                "Outlet not working", "Brussels Suburbs", null, serviceRequestRepository);
        request2.setStatus(ServiceRequestStatus.OPEN);

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Repair toilet in Antwerp", "plumbing",
                "Toilet is running constantly", "Antwerp Downtown", null, serviceRequestRepository);
        request3.setStatus(ServiceRequestStatus.IN_PROGRESS);

        serviceRequestRepository.saveAll(List.of(request1, request2, request3));
        flushAndClear();

        // Act
        Page<ServiceRequest> openPlumbingBrusselsRequests = serviceRequestRepository.searchServiceRequests(
                ServiceRequestStatus.OPEN, "plumbing", "brussels", PageRequest.of(0, 10));

        Page<ServiceRequest> allPlumbingRequests = serviceRequestRepository.searchServiceRequests(
                null, "plumbing", null, PageRequest.of(0, 10));

        Page<ServiceRequest> allBrusselsRequests = serviceRequestRepository.searchServiceRequests(
                null, null, "brussels", PageRequest.of(0, 10));

        // Assert
        assertThat(openPlumbingBrusselsRequests).hasSize(1);
        assertThat(openPlumbingBrusselsRequests.getContent()).extracting("title")
                .containsExactly("Fix leaky faucet in Brussels");

        assertThat(allPlumbingRequests).hasSize(2);
        assertThat(allPlumbingRequests.getContent()).extracting("title")
                .containsExactlyInAnyOrder("Fix leaky faucet in Brussels", "Repair toilet in Antwerp");

        assertThat(allBrusselsRequests).hasSize(2);
        assertThat(allBrusselsRequests.getContent()).extracting("title")
                .containsExactlyInAnyOrder("Fix leaky faucet in Brussels", "Fix electrical outlet in Brussels");
    }

    @Test
    void findScheduledDateAfter_shouldReturnRequests_scheduledAfterSpecificDate() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();

        ServiceRequest request1 = TestDataUtils.createServiceRequest(
                client, "Tomorrow request", "plumbing",
                "Description", "123 Main St", provider, serviceRequestRepository);
        request1.setScheduledDate(now.plusDays(1));

        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Next week request", "plumbing",
                "Description", "123 Main St", provider, serviceRequestRepository);
        request2.setScheduledDate(now.plusDays(7));

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Unscheduled request", "plumbing",
                "Description", "123 Main St", null, serviceRequestRepository);

        serviceRequestRepository.saveAll(List.of(request1, request2, request3));
        flushAndClear();

        // Act
        List<ServiceRequest> futureRequests = serviceRequestRepository.findByScheduledDateAfter(now);
        List<ServiceRequest> laterRequests = serviceRequestRepository.findByScheduledDateAfter(now.plusDays(3));

        // Assert
        assertThat(futureRequests).hasSize(2);
        assertThat(futureRequests).extracting("title").containsExactlyInAnyOrder(
                "Tomorrow request", "Next week request");

        assertThat(laterRequests).hasSize(1);
        assertThat(laterRequests).extracting("title").containsExactly("Next week request");
    }
}*/
