package be.smc.services.eva_services.services;

import be.smc.services.eva_services.domain.models.SpecificAvailability;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service pour la gestion des disponibilités spécifiques
 */
public interface SpecificAvailabilityService {
    SpecificAvailability addAvailability(Long providerId, LocalDateTime startTime, LocalDateTime endTime, boolean reserved, String notes);
    List<SpecificAvailability> getProviderAvailabilities(Long providerId);
    List<SpecificAvailability> getProviderAvailabilitiesForDateRange(Long providerId, LocalDateTime from, LocalDateTime to);
    List<SpecificAvailability> getServiceRequestAvailabilities(Long serviceRequestId);
    List<SpecificAvailability> getAvailabilitiesByReservationStatus(boolean reserved);
    SpecificAvailability updateAvailability(SpecificAvailability availability);
    boolean reserveAvailability(Long availabilityId, Long serviceRequestId);
    void deleteAvailability(Long availabilityId);
    List<SpecificAvailability> getUnreservedAvailabilities(Long providerId);
    List<SpecificAvailability> getFutureAvailabilities(Long providerId, LocalDateTime after);
    List<SpecificAvailability> getAvailabilitiesForDate(Long providerId, LocalDateTime date);
    boolean hasAvailabilityForDate(Long providerId, LocalDateTime date);
    List<SpecificAvailability> getNextAvailableSlots(Long providerId, int count);
    List<SpecificAvailability> getSuitableAvailabilitiesForService(String serviceType, int hoursNeeded);
    void cleanupOldAvailabilities(LocalDateTime cutoffDate);
}
