package be.smc.services.eva_services.services.impl;

import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import be.smc.services.eva_services.domain.models.SpecificAvailability;
import be.smc.services.eva_services.domain.repositories.EvaProviderRepository;
import be.smc.services.eva_services.domain.repositories.ServiceRequestRepository;
import be.smc.services.eva_services.domain.repositories.SpecificAvailabilityRepository;
import be.smc.services.eva_services.services.SpecificAvailabilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpecificAvailabilityServiceImpl implements SpecificAvailabilityService {

    private final SpecificAvailabilityRepository availabilityRepository;
    private final EvaProviderRepository providerRepository;
    private final ServiceRequestRepository serviceRequestRepository;

    @Override
    @Transactional
    public SpecificAvailability addAvailability(Long providerId, LocalDateTime startTime, LocalDateTime endTime, boolean reserved, String notes) {
        log.info("Adding specific availability for provider ID: {} from {} to {}", providerId, startTime, endTime);
        
        // Vérifier le prestataire
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        // Valider les heures
        validateTimeRange(startTime, endTime);
        
        // Vérifier les chevauchements avec d'autres disponibilités
        checkForTimeOverlaps(providerId, startTime, endTime);
        
        // Créer la disponibilité
        SpecificAvailability availability = SpecificAvailability.builder()
                .provider(provider)
                .startTime(startTime)
                .endTime(endTime)
                .reserved(reserved)
                .notes(notes)
                .build();
        
        SpecificAvailability savedAvailability = availabilityRepository.save(availability);
        
        // Ajouter à la liste des disponibilités du prestataire
        provider.getSpecificAvailabilities().add(savedAvailability);
        providerRepository.save(provider);
        
        return savedAvailability;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpecificAvailability> getProviderAvailabilities(Long providerId) {
        log.debug("Fetching specific availabilities for provider ID: {}", providerId);
        return availabilityRepository.findByProvider_UserId(providerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpecificAvailability> getProviderAvailabilitiesForDateRange(Long providerId, LocalDateTime from, LocalDateTime to) {
        log.debug("Fetching specific availabilities for provider ID: {} between {} and {}", providerId, from, to);
        return availabilityRepository.findByProviderAndDateRange(providerId, from, to);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpecificAvailability> getServiceRequestAvailabilities(Long serviceRequestId) {
        log.debug("Fetching specific availabilities for service request ID: {}", serviceRequestId);
        return availabilityRepository.findByServiceRequest_Id(serviceRequestId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpecificAvailability> getAvailabilitiesByReservationStatus(boolean reserved) {
        log.debug("Fetching specific availabilities by reservation status: {}", reserved);
        return availabilityRepository.findByReserved(reserved);
    }

    @Override
    @Transactional
    public SpecificAvailability updateAvailability(SpecificAvailability availability) {
        log.info("Updating specific availability ID: {}", availability.getId());
        
        // Vérifier si la disponibilité existe
        if (!availabilityRepository.existsById(availability.getId())) {
            throw new IllegalArgumentException("Specific availability not found with ID: " + availability.getId());
        }
        
        // Valider les heures
        validateTimeRange(availability.getStartTime(), availability.getEndTime());
        
        return availabilityRepository.save(availability);
    }

    @Override
    @Transactional
    public boolean reserveAvailability(Long availabilityId, Long serviceRequestId) {
        log.info("Reserving availability ID: {} for service request ID: {}", availabilityId, serviceRequestId);
        
        SpecificAvailability availability = availabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new IllegalArgumentException("Specific availability not found with ID: " + availabilityId));
        
        // Vérifier si la disponibilité est déjà réservée
        if (availability.isReserved()) {
            log.warn("Availability ID: {} is already reserved", availabilityId);
            return false;
        }
        
        // Vérifier si la demande de service existe
        ServiceRequest serviceRequest = null;
        if (serviceRequestId != null) {
            serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                    .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));
        }
        
        // Réserver la disponibilité
        availability.setReserved(true);
        availability.setServiceRequest(serviceRequest);
        availabilityRepository.save(availability);
        
        return true;
    }

    @Override
    @Transactional
    public void deleteAvailability(Long availabilityId) {
        log.info("Deleting specific availability ID: {}", availabilityId);
        
        SpecificAvailability availability = availabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new IllegalArgumentException("Specific availability not found with ID: " + availabilityId));
        
        // Si la disponibilité est réservée, ne pas la supprimer
        if (availability.isReserved()) {
            throw new IllegalStateException("Cannot delete a reserved availability");
        }
        
        // Supprimer la référence dans le prestataire
        EvaProvider provider = availability.getProvider();
        provider.getSpecificAvailabilities().remove(availability);
        providerRepository.save(provider);
        
        // Supprimer la disponibilité
        availabilityRepository.deleteById(availabilityId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpecificAvailability> getUnreservedAvailabilities(Long providerId) {
        log.debug("Fetching unreserved availabilities for provider ID: {}", providerId);
        
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        return availabilityRepository.findByProviderAndReserved(provider, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpecificAvailability> getFutureAvailabilities(Long providerId, LocalDateTime after) {
        log.debug("Fetching future availabilities for provider ID: {} after {}", providerId, after);
        
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        return availabilityRepository.findByProviderAndStartTimeAfter(provider, after);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpecificAvailability> getAvailabilitiesForDate(Long providerId, LocalDateTime date) {
        log.debug("Fetching availabilities for provider ID: {} on date: {}", providerId, date);
        return availabilityRepository.findAvailabilitiesForDate(providerId, date);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAvailabilityForDate(Long providerId, LocalDateTime date) {
        log.debug("Checking if provider ID: {} has availability on date: {}", providerId, date);
        return availabilityRepository.hasAvailabilityForDate(providerId, date);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpecificAvailability> getNextAvailableSlots(Long providerId, int count) {
        log.debug("Fetching next {} available slots for provider ID: {}", count, providerId);
        return availabilityRepository.findNextAvailableSlots(providerId, LocalDateTime.now(), PageRequest.of(0, count));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpecificAvailability> getSuitableAvailabilitiesForService(String serviceType, int hoursNeeded) {
        log.debug("Finding suitable availabilities for service type: {} requiring {} hours", serviceType, hoursNeeded);
        return availabilityRepository.findSuitableAvailabilitiesForService(serviceType, LocalDateTime.now(), hoursNeeded);
    }

    @Override
    @Transactional
    public void cleanupOldAvailabilities(LocalDateTime cutoffDate) {
        log.info("Cleaning up old unreserved availabilities before: {}", cutoffDate);
        availabilityRepository.deleteOldUnreservedAvailabilities(cutoffDate);
    }
    
    /**
     * Valide la plage horaire
     */
    private void validateTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        // Vérifier que la date de début est avant la date de fin
        if (startTime.isEqual(endTime) || startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
        
        // Vérifier que la date de début est dans le futur
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Start time must be in the future");
        }
    }
    
    /**
     * Vérifie les chevauchements avec d'autres disponibilités
     */
    private void checkForTimeOverlaps(Long providerId, LocalDateTime startTime, LocalDateTime endTime) {
        List<SpecificAvailability> overlappingAvailabilities = 
                availabilityRepository.findAvailabilitiesOverlappingWithTimeRange(providerId, startTime, endTime);
        
        if (!overlappingAvailabilities.isEmpty()) {
            throw new IllegalStateException("There are overlapping availabilities during this time range");
        }
    }
}