package be.smc.services.eva_services.services.impl;

import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.GeneralAvailability;
import be.smc.services.eva_services.domain.repositories.EvaProviderRepository;
import be.smc.services.eva_services.domain.repositories.GeneralAvailabilityRepository;
import be.smc.services.eva_services.services.GeneralAvailabilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeneralAvailabilityServiceImpl implements GeneralAvailabilityService {

    private final GeneralAvailabilityRepository availabilityRepository;
    private final EvaProviderRepository providerRepository;

    @Override
    @Transactional
    public GeneralAvailability addAvailability(Long providerId, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, boolean active) {
        log.info("Adding general availability for provider ID: {} on {}", providerId, dayOfWeek);
        
        // Vérifier le prestataire
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        // Valider les heures
        validateTimeRange(startTime, endTime);
        
        // Vérifier les chevauchements avec d'autres disponibilités
        checkForTimeOverlaps(provider, dayOfWeek, startTime, endTime);
        
        // Créer la disponibilité
        GeneralAvailability availability = GeneralAvailability.builder()
                .provider(provider)
                .dayOfWeek(dayOfWeek)
                .startTime(startTime)
                .endTime(endTime)
                .active(active)
                .build();
        
        GeneralAvailability savedAvailability = availabilityRepository.save(availability);
        
        // Ajouter à la liste des disponibilités du prestataire
        provider.getGeneralAvailabilities().add(savedAvailability);
        providerRepository.save(provider);
        
        return savedAvailability;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeneralAvailability> getProviderAvailabilities(Long providerId) {
        log.debug("Fetching general availabilities for provider ID: {}", providerId);
        return availabilityRepository.findByProvider_UserId(providerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeneralAvailability> getProviderActiveAvailabilities(Long providerId) {
        log.debug("Fetching active general availabilities for provider ID: {}", providerId);
        return availabilityRepository.findByProvider_UserIdAndActive(providerId, true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeneralAvailability> getAvailabilitiesByDayOfWeek(DayOfWeek dayOfWeek) {
        log.debug("Fetching general availabilities for day: {}", dayOfWeek);
        return availabilityRepository.findByDayOfWeek(dayOfWeek);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeneralAvailability> getProviderAvailabilitiesByDayOfWeek(Long providerId, DayOfWeek dayOfWeek) {
        log.debug("Fetching general availabilities for provider ID: {} on day: {}", providerId, dayOfWeek);
        
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        return availabilityRepository.findByProviderAndDayOfWeek(provider, dayOfWeek);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeneralAvailability> getProviderAvailabilitiesForDays(Long providerId, List<DayOfWeek> daysOfWeek) {
        log.debug("Fetching general availabilities for provider ID: {} on days: {}", providerId, daysOfWeek);
        
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        return availabilityRepository.findByProviderAndDayOfWeekIn(provider, daysOfWeek);
    }

    @Override
    @Transactional
    public GeneralAvailability updateAvailability(GeneralAvailability availability) {
        log.info("Updating general availability ID: {}", availability.getId());
        
        // Vérifier si la disponibilité existe
        if (!availabilityRepository.existsById(availability.getId())) {
            throw new IllegalArgumentException("General availability not found with ID: " + availability.getId());
        }
        
        // Valider les heures
        validateTimeRange(availability.getStartTime(), availability.getEndTime());
        
        return availabilityRepository.save(availability);
    }

    @Override
    @Transactional
    public void deleteAvailability(Long availabilityId) {
        log.info("Deleting general availability ID: {}", availabilityId);
        
        GeneralAvailability availability = availabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new IllegalArgumentException("General availability not found with ID: " + availabilityId));
        
        // Supprimer la référence dans le prestataire
        EvaProvider provider = availability.getProvider();
        provider.getGeneralAvailabilities().remove(availability);
        providerRepository.save(provider);
        
        // Supprimer la disponibilité
        availabilityRepository.deleteById(availabilityId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getProvidersAvailableOnDay(DayOfWeek dayOfWeek) {
        log.debug("Fetching providers available on day: {}", dayOfWeek);
        return availabilityRepository.findProvidersAvailableOnDay(dayOfWeek);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getProvidersAvailableAtTime(DayOfWeek dayOfWeek, LocalTime time) {
        log.debug("Fetching providers available on day: {} at time: {}", dayOfWeek, time);
        return availabilityRepository.findProvidersAvailableAtTime(dayOfWeek, time);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isProviderAvailable(Long providerId, DayOfWeek dayOfWeek, LocalTime time) {
        log.debug("Checking if provider ID: {} is available on day: {} at time: {}", providerId, dayOfWeek, time);
        return availabilityRepository.isProviderAvailable(providerId, dayOfWeek, time);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getProvidersAvailableDuringTimeRange(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        log.debug("Fetching providers available on day: {} between {} and {}", dayOfWeek, startTime, endTime);
        
        // Valider les heures
        validateTimeRange(startTime, endTime);
        
        return availabilityRepository.findProvidersAvailableDuringTimeRange(dayOfWeek, startTime, endTime);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getProvidersAvailableOnWeekends() {
        log.debug("Fetching providers available on weekends");
        return availabilityRepository.findProvidersAvailableOnWeekends();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getProvidersAvailableEvenings() {
        log.debug("Fetching providers available in the evenings");
        return availabilityRepository.findProvidersAvailableEvenings(LocalTime.now());
    }
    
    /**
     * Valide la plage horaire
     */
    private void validateTimeRange(LocalTime startTime, LocalTime endTime) {
        // Vérifier que l'heure de début est avant l'heure de fin
        if (startTime.equals(endTime) || startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
    }
    
    /**
     * Vérifie les chevauchements avec d'autres disponibilités du même prestataire pour le même jour
     */
    private void checkForTimeOverlaps(EvaProvider provider, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        List<GeneralAvailability> existingAvailabilities = availabilityRepository.findByProviderAndDayOfWeek(provider, dayOfWeek);
        
        for (GeneralAvailability existing : existingAvailabilities) {
            // Vérifier si les plages horaires se chevauchent
            if (!(endTime.isBefore(existing.getStartTime()) || startTime.isAfter(existing.getEndTime()))) {
                throw new IllegalStateException("There is already an availability for this provider on " + dayOfWeek + 
                                             " that overlaps with the time range " + startTime + " - " + endTime);
            }
        }
    }
}