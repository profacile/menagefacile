package be.smc.services.eva_services.services;

import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.GeneralAvailability;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * Service pour la gestion des disponibilités générales
 */
public interface GeneralAvailabilityService {
    GeneralAvailability addAvailability(Long providerId, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, boolean active);
    List<GeneralAvailability> getProviderAvailabilities(Long providerId);
    List<GeneralAvailability> getProviderActiveAvailabilities(Long providerId);
    List<GeneralAvailability> getAvailabilitiesByDayOfWeek(DayOfWeek dayOfWeek);
    List<GeneralAvailability> getProviderAvailabilitiesByDayOfWeek(Long providerId, DayOfWeek dayOfWeek);
    List<GeneralAvailability> getProviderAvailabilitiesForDays(Long providerId, List<DayOfWeek> daysOfWeek);
    GeneralAvailability updateAvailability(GeneralAvailability availability);
    void deleteAvailability(Long availabilityId);
    List<EvaProvider> getProvidersAvailableOnDay(DayOfWeek dayOfWeek);
    List<EvaProvider> getProvidersAvailableAtTime(DayOfWeek dayOfWeek, LocalTime time);
    boolean isProviderAvailable(Long providerId, DayOfWeek dayOfWeek, LocalTime time);
    List<EvaProvider> getProvidersAvailableDuringTimeRange(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime);
    List<EvaProvider> getProvidersAvailableOnWeekends();
    List<EvaProvider> getProvidersAvailableEvenings();
}