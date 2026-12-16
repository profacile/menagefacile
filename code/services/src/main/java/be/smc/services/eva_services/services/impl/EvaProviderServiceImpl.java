package be.smc.services.eva_services.services.impl;

import be.smc.services.eva_services.domain.enums.SkilLevel;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.EvaUser;
import be.smc.services.eva_services.domain.models.ProviderSkill;
import be.smc.services.eva_services.domain.repositories.EvaProviderRepository;
import be.smc.services.eva_services.domain.repositories.EvaUserRepository;
import be.smc.services.eva_services.domain.repositories.ProviderSkillRepository;
import be.smc.services.eva_services.domain.repositories.ReviewRepository;
import be.smc.services.eva_services.services.EvaProviderService;
import be.smc.services.eva_services.services.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EvaProviderServiceImpl implements EvaProviderService {

    private final EvaProviderRepository providerRepository;
    private final EvaUserRepository userRepository;
    private final ProviderSkillRepository skillRepository;
    private final ReviewRepository reviewRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public EvaProvider createProvider(EvaUser user, String bio, String serviceType, Map<String, Object> serviceZone) {
        log.info("Creating provider profile for user ID: {}", user.getId());
        
        // Vérifier si l'utilisateur existe
        if (!userRepository.existsById(user.getId())) {
            throw new IllegalArgumentException("User not found with ID: " + user.getId());
        }
        
        // Vérifier si l'utilisateur a déjà un profil prestataire
        if (providerRepository.findById(user.getId()).isPresent()) {
            throw new IllegalStateException("User already has a provider profile with ID: " + user.getId());
        }
        
        // Créer le profil prestataire
        EvaProvider provider = EvaProvider.builder()
                .userId(user.getId())
                .evaUser(user)
                .bio(bio)
                .serviceType(serviceType)
                .serviceZone(serviceZone)
                .avgRating(0.0f)
                .verified(false)
                .build();
        
        return providerRepository.save(provider);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EvaProvider> getProviderById(Long userId) {
        log.debug("Fetching provider by user ID: {}", userId);
        return providerRepository.findById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EvaProvider> getProviderByUsername(String username) {
        log.debug("Fetching provider by username: {}", username);
        return providerRepository.findByEvaUser_Username(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EvaProvider> getProviderByEmail(String email) {
        log.debug("Fetching provider by email: {}", email);
        return providerRepository.findByEvaUser_Email(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getAllProviders() {
        log.debug("Fetching all providers");
        return providerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getProvidersByServiceType(String serviceType) {
        log.debug("Fetching providers by service type: {}", serviceType);
        return providerRepository.findByServiceType(serviceType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getVerifiedProviders() {
        log.debug("Fetching all verified providers");
        return providerRepository.findAllVerified();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getProvidersBySkill(String skillName) {
        log.debug("Fetching providers by skill: {}", skillName);
        return providerRepository.findBySkillName(skillName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getProvidersByMinRating(Float minRating) {
        log.debug("Fetching providers with minimum rating: {}", minRating);
        return providerRepository.findByMinimumRating(minRating);
    }

    @Override
    @Transactional
    public EvaProvider updateProvider(EvaProvider provider) {
        log.info("Updating provider profile for user ID: {}", provider.getUserId());
        
        // Vérifier si le prestataire existe
        if (!providerRepository.existsById(provider.getUserId())) {
            throw new IllegalArgumentException("Provider not found with user ID: " + provider.getUserId());
        }
        
        return providerRepository.save(provider);
    }

    @Override
    @Transactional
    public void deleteProvider(Long userId) {
        log.info("Deleting provider profile for user ID: {}", userId);
        
        // Vérifier si le prestataire existe
        if (!providerRepository.existsById(userId)) {
            throw new IllegalArgumentException("Provider not found with user ID: " + userId);
        }
        
        // Supprimer le prestataire
        providerRepository.deleteById(userId);
    }

    @Override
    @Transactional
    public boolean verifyProvider(Long providerId) {
        log.info("Verifying provider with ID: {}", providerId);
        
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        if (provider.isVerified()) {
            log.debug("Provider already verified: {}", providerId);
            return false;
        }
        
        provider.setVerified(true);
        provider.setVerificationDate(LocalDateTime.now());
        providerRepository.save(provider);
        
        // Envoyer notification de vérification
        notificationService.sendProviderVerificationNotification(providerId);
        
        return true;
    }

    @Override
    @Transactional
    public void addSkill(Long providerId, String skillName, Integer experienceYears, SkilLevel skillLevel, boolean hasCertification, String certificationDetails) {
        log.info("Adding skill '{}' to provider ID: {}", skillName, providerId);
        
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        // Vérifier si la compétence existe déjà
        Optional<ProviderSkill> existingSkill = skillRepository.findByProviderAndSkillNameIgnoreCase(provider, skillName);
        if (existingSkill.isPresent()) {
            throw new IllegalStateException("Skill already exists for this provider");
        }
        
        // Créer et enregistrer la nouvelle compétence
        ProviderSkill skill = ProviderSkill.builder()
                .provider(provider)
                .skillName(skillName)
                .experienceYears(experienceYears)
                .skillLevel(skillLevel)
                .hasCertification(hasCertification)
                .certificationDetails(certificationDetails)
                .build();
        
        skillRepository.save(skill);
        
        // Ajouter la compétence à la liste du prestataire
        provider.getSkills().add(skill);
        providerRepository.save(provider);
    }

    @Override
    @Transactional
    public void updateProviderRating(Long providerId) {
        log.info("Updating average rating for provider ID: {}", providerId);
        
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        // Calculer la note moyenne
        Float avgRating = reviewRepository.calculateAverageRatingForProvider(providerId);
        
        // Mettre à jour si une note existe
        if (avgRating != null) {
            provider.setAvgRating(avgRating);
            providerRepository.save(provider);
            log.debug("Updated provider ID: {} with new rating: {}", providerId, avgRating);
        } else {
            log.debug("No reviews found for provider ID: {}", providerId);
        }
    }
}