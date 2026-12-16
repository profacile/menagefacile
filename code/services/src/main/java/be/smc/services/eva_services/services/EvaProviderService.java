package be.smc.services.eva_services.services;

import be.smc.services.eva_services.domain.enums.SkilLevel;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.EvaUser;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service pour la gestion des prestataires
 */
public interface EvaProviderService {
    EvaProvider createProvider(EvaUser user, String bio, String serviceType, Map<String, Object> serviceZone);
    Optional<EvaProvider> getProviderById(Long userId);
    Optional<EvaProvider> getProviderByUsername(String username);
    Optional<EvaProvider> getProviderByEmail(String email);
    List<EvaProvider> getAllProviders();
    List<EvaProvider> getProvidersByServiceType(String serviceType);
    List<EvaProvider> getVerifiedProviders();
    List<EvaProvider> getProvidersBySkill(String skillName);
    List<EvaProvider> getProvidersByMinRating(Float minRating);
    EvaProvider updateProvider(EvaProvider provider);
    void deleteProvider(Long userId);
    boolean verifyProvider(Long providerId);
    void addSkill(Long providerId, String skillName, Integer experienceYears, SkilLevel skillLevel, boolean hasCertification, String certificationDetails);
    void updateProviderRating(Long providerId);
}