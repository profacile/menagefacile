/*
package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.TestDataUtils;
import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.EvaUser;
import be.smc.services.eva_services.domain.models.GeneralAvailability;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class GeneralAvailabilityRepositoryTest extends BaseRepositoryTest {

    private EvaUser provider1User;
    private EvaProvider provider1;
    private EvaUser provider2User;
    private EvaProvider provider2;

    @BeforeEach
    void setUp() {
        cleanAllTables();

        // Create providers
        provider1User = TestDataUtils.createUser(
                "provider1", "provider1@example.com", "Jane", "Smith",
                UserRole.PROVIDER, true, evaUserRepository);
        provider1 = TestDataUtils.createProvider(
                provider1User, "Experienced plumber", "plumbing", true, evaProviderRepository);

        provider2User = TestDataUtils.createUser(
                "provider2", "provider2@example.com", "Bob", "Brown",
                UserRole.PROVIDER, true, evaUserRepository);
        provider2 = TestDataUtils.createProvider(
                provider2User, "Novice plumber", "plumbing", false, evaProviderRepository);

        flushAndClear();
    }

    @AfterEach
    void tearDown() {
        cleanAllTables();
    }

    @Test
    void findByProvider_UserId_shouldReturnAvailabilities_forSpecificProvider() {
        // Arrange
        GeneralAvailability availability1 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);

        GeneralAvailability availability2 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.WEDNESDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);

        GeneralAvailability availability3 = TestDataUtils.createGeneralAvailability(
                provider2, DayOfWeek.TUESDAY,
                LocalTime.of(10, 0), LocalTime.of(18, 0),
                generalAvailabilityRepository);

        flushAndClear();

        // Act
        List<GeneralAvailability> provider1Availabilities = generalAvailabilityRepository.findByProvider_UserId(provider1.getUserId());
        List<GeneralAvailability> provider2Availabilities = generalAvailabilityRepository.findByProvider_UserId(provider2.getUserId());

        // Assert
        assertThat(provider1Availabilities).hasSize(2);
        assertThat(provider1Availabilities).extracting("dayOfWeek")
                .containsExactlyInAnyOrder(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);

        assertThat(provider2Availabilities).hasSize(1);
        assertThat(provider2Availabilities).extracting("dayOfWeek")
                .containsExactly(DayOfWeek.TUESDAY);
    }

    @Test
    void findByProvider_UserIdAndActive_shouldReturnAvailabilities_byActiveStatus() {
        // Arrange
        GeneralAvailability availability1 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);
        availability1.setActive(true);

        GeneralAvailability availability2 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.WEDNESDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);
        availability2.setActive(false);

        generalAvailabilityRepository.saveAll(Arrays.asList(availability1, availability2));
        flushAndClear();

        // Act
        List<GeneralAvailability> activeAvailabilities = generalAvailabilityRepository.findByProvider_UserIdAndActive(
                provider1.getUserId(), true);
        List<GeneralAvailability> inactiveAvailabilities = generalAvailabilityRepository.findByProvider_UserIdAndActive(
                provider1.getUserId(), false);

        // Assert
        assertThat(activeAvailabilities).hasSize(1);
        assertThat(activeAvailabilities).extracting("dayOfWeek").containsExactly(DayOfWeek.MONDAY);

        assertThat(inactiveAvailabilities).hasSize(1);
        assertThat(inactiveAvailabilities).extracting("dayOfWeek").containsExactly(DayOfWeek.WEDNESDAY);
    }

    @Test
    void findByDayOfWeek_shouldReturnAvailabilities_forSpecificDay() {
        // Arrange
        GeneralAvailability availability1 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);

        GeneralAvailability availability2 = TestDataUtils.createGeneralAvailability(
                provider2, DayOfWeek.MONDAY,
                LocalTime.of(10, 0), LocalTime.of(18, 0),
                generalAvailabilityRepository);

        GeneralAvailability availability3 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.WEDNESDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);

        flushAndClear();

        // Act
        List<GeneralAvailability> mondayAvailabilities = generalAvailabilityRepository.findByDayOfWeek(DayOfWeek.MONDAY);
        List<GeneralAvailability> wednesdayAvailabilities = generalAvailabilityRepository.findByDayOfWeek(DayOfWeek.WEDNESDAY);
        List<GeneralAvailability> fridayAvailabilities = generalAvailabilityRepository.findByDayOfWeek(DayOfWeek.FRIDAY);

        // Assert
        assertThat(mondayAvailabilities).hasSize(2);
        assertThat(mondayAvailabilities).extracting("provider.userId")
                .containsExactlyInAnyOrder(provider1.getUserId(), provider2.getUserId());

        assertThat(wednesdayAvailabilities).hasSize(1);
        assertThat(wednesdayAvailabilities).extracting("provider.userId")
                .containsExactly(provider1.getUserId());

        assertThat(fridayAvailabilities).isEmpty();
    }

    @Test
    void findByProviderAndDayOfWeekIn_shouldReturnAvailabilities_forMultipleDays() {
        // Arrange
        GeneralAvailability availability1 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);

        GeneralAvailability availability2 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.WEDNESDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);

        GeneralAvailability availability3 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.FRIDAY,
                LocalTime.of(9, 0), LocalTime.of(15, 0),
                generalAvailabilityRepository);

        flushAndClear();

        // Act
        List<GeneralAvailability> weekdayAvailabilities = generalAvailabilityRepository.findByProviderAndDayOfWeekIn(
                provider1, Arrays.asList(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY));

        List<GeneralAvailability> weekendAvailabilities = generalAvailabilityRepository.findByProviderAndDayOfWeekIn(
                provider1, Arrays.asList(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY));

        // Assert
        assertThat(weekdayAvailabilities).hasSize(2);
        assertThat(weekdayAvailabilities).extracting("dayOfWeek")
                .containsExactlyInAnyOrder(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);

        assertThat(weekendAvailabilities).isEmpty();
    }

    @Test
    void findAvailabilitiesForTime_shouldReturnAvailabilities_includingSpecificTime() {
        // Arrange
        GeneralAvailability availability1 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);

        GeneralAvailability availability2 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.MONDAY,
                LocalTime.of(18, 0), LocalTime.of(21, 0),
                generalAvailabilityRepository);

        flushAndClear();

        // Act
        List<GeneralAvailability> morningAvailabilities = generalAvailabilityRepository.findAvailabilitiesForTime(
                provider1.getUserId(), DayOfWeek.MONDAY, LocalTime.of(10, 0));

        List<GeneralAvailability> eveningAvailabilities = generalAvailabilityRepository.findAvailabilitiesForTime(
                provider1.getUserId(), DayOfWeek.MONDAY, LocalTime.of(19, 0));

        List<GeneralAvailability> lunchAvailabilities = generalAvailabilityRepository.findAvailabilitiesForTime(
                provider1.getUserId(), DayOfWeek.MONDAY, LocalTime.of(17, 30));

        // Assert
        assertThat(morningAvailabilities).hasSize(1);
        assertThat(morningAvailabilities).extracting("startTime").containsExactly(LocalTime.of(9, 0));

        assertThat(eveningAvailabilities).hasSize(1);
        assertThat(eveningAvailabilities).extracting("startTime").containsExactly(LocalTime.of(18, 0));

        assertThat(lunchAvailabilities).isEmpty();
    }

    @Test
    void findProvidersAvailableOnDay_shouldReturnProviders_availableOnSpecificDay() {
        // Arrange
        GeneralAvailability availability1 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);

        GeneralAvailability availability2 = TestDataUtils.createGeneralAvailability(
                provider2, DayOfWeek.TUESDAY,
                LocalTime.of(10, 0), LocalTime.of(18, 0),
                generalAvailabilityRepository);

        GeneralAvailability availability3 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.WEDNESDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);

        flushAndClear();

        // Act
        List<EvaProvider> mondayProviders = generalAvailabilityRepository.findProvidersAvailableOnDay(DayOfWeek.MONDAY);
        List<EvaProvider> tuesdayProviders = generalAvailabilityRepository.findProvidersAvailableOnDay(DayOfWeek.TUESDAY);
        List<EvaProvider> fridayProviders = generalAvailabilityRepository.findProvidersAvailableOnDay(DayOfWeek.FRIDAY);

        // Assert
        assertThat(mondayProviders).hasSize(1);
        assertThat(mondayProviders).extracting("userId").containsExactly(provider1.getUserId());

        assertThat(tuesdayProviders).hasSize(1);
        assertThat(tuesdayProviders).extracting("userId").containsExactly(provider2.getUserId());

        assertThat(fridayProviders).isEmpty();
    }

    @Test
    void isProviderAvailable_shouldReturnCorrectAvailabilityStatus() {
        // Arrange
        GeneralAvailability availability1 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);

        flushAndClear();

        // Act
        boolean availableDuringWorkHours = generalAvailabilityRepository.isProviderAvailable(
                provider1.getUserId(), DayOfWeek.MONDAY, LocalTime.of(14, 0));

        boolean unavailableAfterHours = generalAvailabilityRepository.isProviderAvailable(
                provider1.getUserId(), DayOfWeek.MONDAY, LocalTime.of(18, 0));

        boolean unavailableOtherDay = generalAvailabilityRepository.isProviderAvailable(
                provider1.getUserId(), DayOfWeek.TUESDAY, LocalTime.of(14, 0));

        // Assert
        assertThat(availableDuringWorkHours).isTrue();
        assertThat(unavailableAfterHours).isFalse();
        assertThat(unavailableOtherDay).isFalse();
    }

    @Test
    void findProvidersAvailableDuringTimeRange_shouldReturnProviders_availableDuringSpecificRange() {
        // Arrange
        GeneralAvailability availability1 = TestDataUtils.createGeneralAvailability(
                provider1, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                generalAvailabilityRepository);

        GeneralAvailability availability2 = TestDataUtils.createGeneralAvailability(
                provider2, DayOfWeek.MONDAY,
                LocalTime.of(14, 0), LocalTime.of(22, 0),
                generalAvailabilityRepository);

        flushAndClear();

        // Act
        List<EvaProvider> morningProviders = generalAvailabilityRepository.findProvidersAvailableDuringTimeRange(
                DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(12, 0));

        List<EvaProvider> afternoonProviders = generalAvailabilityRepository.findProvidersAvailableDuringTimeRange(
                DayOfWeek.MONDAY, LocalTime.of(15, 0), LocalTime.of(16, 0));

        List<EvaProvider> eveningProviders = generalAvailabilityRepository.findProvidersAvailableDuringTimeRange(
                DayOfWeek.MONDAY, LocalTime.of(18, 0), LocalTime.of(20, 0));

        // Assert
        assertThat(morningProviders).hasSize(1);
        assertThat(morningProviders).extracting("userId").containsExactly(provider1.getUserId());

        assertThat(afternoonProviders).hasSize(2);
        assertThat(afternoonProviders).extracting("userId")
                .containsExactlyInAnyOrder(provider1.getUserId(), provider2.getUserId());

        assertThat(eveningProviders).hasSize(1);
        assertThat(eveningProviders).extracting("userId").containsExactly(provider2.getUserId());
    }
}*/
