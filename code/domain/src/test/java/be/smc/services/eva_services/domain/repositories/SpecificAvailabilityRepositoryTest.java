/*
package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.TestDataUtils;
import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.EvaUser;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import be.smc.services.eva_services.domain.models.SpecificAvailability;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class SpecificAvailabilityRepositoryTest extends BaseRepositoryTest {

    private EvaProvider provider;
    private ServiceRequest serviceRequest;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        cleanAllTables();
        
        // Create client
        EvaUser clientUser = TestDataUtils.createUser(
                "clientUser", "client@example.com", "John", "Doe", 
                UserRole.CLIENT, true, evaUserRepository);
        EvaClient client = TestDataUtils.createClient(
                clientUser, "123 Main St", evaClientRepository);
        
        // Create provider
        EvaUser providerUser = TestDataUtils.createUser(
                "providerUser", "provider@example.com", "Jane", "Smith", 
                UserRole.PROVIDER, true, evaUserRepository);
        provider = TestDataUtils.createProvider(
                providerUser, "Professional plumber", "plumbing", true, evaProviderRepository);
        
        // Create service request
        serviceRequest = TestDataUtils.createServiceRequest(
                client, "Fix leaky faucet", "plumbing", 
                "Kitchen faucet is leaking", "123 Main St", provider, serviceRequestRepository);
        
        now = LocalDateTime.now();
        
        flushAndClear();
    }

    @AfterEach
    void tearDown() {
        cleanAllTables();
    }

    @Test
    void findByProvider_UserId_shouldReturnAvailabilitiesForSpecificProvider() {
        // Arrange
        SpecificAvailability availability1 = TestDataUtils.createSpecificAvailability(
                provider, now.plusDays(1), now.plusDays(1).plusHours(2), 
                false, specificAvailabilityRepository);
        
        // Create another provider with availability
        EvaUser provider2User = TestDataUtils.createUser(
                "provider2", "provider2@example.com", "Bob", "Brown", 
                UserRole.PROVIDER, true, evaUserRepository);
        EvaProvider provider2 = TestDataUtils.createProvider(
                provider2User, "Another plumber", "plumbing", true, evaProviderRepository);
        
        TestDataUtils.createSpecificAvailability(
                provider2, now.plusDays(1), now.plusDays(1).plusHours(2), 
                false, specificAvailabilityRepository);
        
        flushAndClear();

        // Act
        List<SpecificAvailability> availabilities = specificAvailabilityRepository.findByProvider_UserId(provider.getUserId());

        // Assert
        assertThat(availabilities).hasSize(1);
        assertThat(availabilities.get(0).getProvider().getUserId()).isEqualTo(provider.getUserId());
    }

    @Test
    void findByProviderAndDateRange_shouldReturnAvailabilitiesWithinRange() {
        // Arrange
        SpecificAvailability availability1 = TestDataUtils.createSpecificAvailability(
                provider, now.plusDays(1), now.plusDays(1).plusHours(2), 
                false, specificAvailabilityRepository);
        
        SpecificAvailability availability2 = TestDataUtils.createSpecificAvailability(
                provider, now.plusDays(5), now.plusDays(5).plusHours(2), 
                false, specificAvailabilityRepository);
        
        flushAndClear();

        // Act
        List<SpecificAvailability> result = specificAvailabilityRepository.findByProviderAndDateRange(
                provider.getUserId(), now, now.plusDays(3));

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStartTime()).isEqualTo(now.plusDays(1));
    }

    @Test
    void findByServiceRequest_Id_shouldReturnAvailabilitiesForRequest() {
        // Arrange
        SpecificAvailability availability = TestDataUtils.createSpecificAvailability(
                provider, now.plusDays(1), now.plusDays(1).plusHours(2), 
                false, specificAvailabilityRepository);
        availability.setServiceRequest(serviceRequest);
        specificAvailabilityRepository.save(availability);
        
        flushAndClear();

        // Act
        List<SpecificAvailability> result = specificAvailabilityRepository.findByServiceRequest_Id(serviceRequest.getId());

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getServiceRequest().getId()).isEqualTo(serviceRequest.getId());
    }

    @Test
    void findByReserved_shouldFilterByReservationStatus() {
        // Arrange
        TestDataUtils.createSpecificAvailability(
                provider, now.plusDays(1), now.plusDays(1).plusHours(2), 
                true, specificAvailabilityRepository);
        
        TestDataUtils.createSpecificAvailability(
                provider, now.plusDays(2), now.plusDays(2).plusHours(2), 
                false, specificAvailabilityRepository);
        
        flushAndClear();

        // Act
        List<SpecificAvailability> reserved = specificAvailabilityRepository.findByReserved(true);
        List<SpecificAvailability> available = specificAvailabilityRepository.findByReserved(false);

        // Assert
        assertThat(reserved).hasSize(1);
        assertThat(available).hasSize(1);
        assertThat(reserved.get(0).isReserved()).isTrue();
        assertThat(available.get(0).isReserved()).isFalse();
    }

    @Test
    void findByProviderAndStartTimeAfter_shouldReturnFutureAvailabilities() {
        // Arrange
        TestDataUtils.createSpecificAvailability(
                provider, now.minusDays(1), now.minusDays(1).plusHours(2), 
                false, specificAvailabilityRepository);
        
        TestDataUtils.createSpecificAvailability(
                provider, now.plusDays(1), now.plusDays(1).plusHours(2), 
                false, specificAvailabilityRepository);
        
        flushAndClear();

        // Act
        List<SpecificAvailability> futureAvailabilities = specificAvailabilityRepository.findByProviderAndStartTimeAfter(
                provider, now);

        // Assert
        assertThat(futureAvailabilities).hasSize(1);
        assertThat(futureAvailabilities.get(0).getStartTime()).isAfter(now);
    }

    @Test
    void findNextAvailableSlots_shouldReturnUpcomingAvailabilities() {
        // Arrange
        TestDataUtils.createSpecificAvailability(
                provider, now.plusHours(1), now.plusHours(2), 
                false, specificAvailabilityRepository);
        
        TestDataUtils.createSpecificAvailability(
                provider, now.plusHours(3), now.plusHours(4), 
                false, specificAvailabilityRepository);
        
        TestDataUtils.createSpecificAvailability(
                provider, now.plusDays(1), now.plusDays(1).plusHours(1), 
                false, specificAvailabilityRepository);
        
        flushAndClear();

        // Act
        List<SpecificAvailability> slots = specificAvailabilityRepository.findNextAvailableSlots(
                provider.getUserId(), now, PageRequest.of(0, 2));

        // Assert
        assertThat(slots).hasSize(2);
        assertThat(slots.get(0).getStartTime()).isBefore(slots.get(1).getStartTime());
    }

    @Test
    void hasAvailabilityForDate_shouldCheckAvailabilityExistence() {
        // Arrange
        LocalDateTime today = now.toLocalDate().atStartOfDay();
        LocalDateTime tomorrow = today.plusDays(1);
        
        TestDataUtils.createSpecificAvailability(
                provider, today.plusHours(9), today.plusHours(11), 
                false, specificAvailabilityRepository);
        
        flushAndClear();

        // Act & Assert
        assertThat(specificAvailabilityRepository.hasAvailabilityForDate(provider.getUserId(), today)).isTrue();
        assertThat(specificAvailabilityRepository.hasAvailabilityForDate(provider.getUserId(), tomorrow)).isFalse();
    }
}*/
