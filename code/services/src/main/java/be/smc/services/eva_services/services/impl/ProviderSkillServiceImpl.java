package be.smc.services.eva_services.services.impl;

import be.smc.services.eva_services.domain.enums.SkilLevel;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.ProviderSkill;
import be.smc.services.eva_services.domain.repositories.EvaProviderRepository;
import be.smc.services.eva_services.domain.repositories.ProviderSkillRepository;
import be.smc.services.eva_services.services.ProviderSkillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProviderSkillServiceImpl implements ProviderSkillService {

    private final ProviderSkillRepository skillRepository;
    private final EvaProviderRepository providerRepository;

    @Override
    @Transactional
    public ProviderSkill addSkill(EvaProvider provider, String skillName, Integer experienceYears, SkilLevel skillLevel, boolean hasCertification, String certificationDetails) {
        log.info("Adding skill '{}' to provider ID: {}", skillName, provider.getUserId());
        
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
        
        ProviderSkill savedSkill = skillRepository.save(skill);
        
        // Ajouter la compétence à la liste du prestataire
        provider.getSkills().add(savedSkill);
        providerRepository.save(provider);
        
        return savedSkill;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProviderSkill> getProviderSkills(Long providerId) {
        log.debug("Fetching skills for provider ID: {}", providerId);
        
        // Vérifier si le prestataire existe
        if (!providerRepository.existsById(providerId)) {
            throw new IllegalArgumentException("Provider not found with ID: " + providerId);
        }
        
        return skillRepository.findByProvider_UserId(providerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProviderSkill> getSkillById(Long skillId) {
        log.debug("Fetching skill by ID: {}", skillId);
        return skillRepository.findById(skillId);
    }

    @Override
    @Transactional
    public ProviderSkill updateSkill(ProviderSkill skill) {
        log.info("Updating skill ID: {}", skill.getId());
        
        // Vérifier si la compétence existe
        if (!skillRepository.existsById(skill.getId())) {
            throw new IllegalArgumentException("Skill not found with ID: " + skill.getId());
        }
        
        return skillRepository.save(skill);
    }

    @Override
    @Transactional
    public void deleteSkill(Long skillId) {
        log.info("Deleting skill ID: {}", skillId);
        
        ProviderSkill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new IllegalArgumentException("Skill not found with ID: " + skillId));
        
        // Supprimer la référence dans le prestataire
        EvaProvider provider = skill.getProvider();
        provider.getSkills().remove(skill);
        providerRepository.save(provider);
        
        // Supprimer la compétence
        skillRepository.deleteById(skillId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasExpertSkill(Long providerId, String skillName) {
        log.debug("Checking if provider ID: {} has expert skill: {}", providerId, skillName);
        
        // Vérifier si le prestataire existe
        if (!providerRepository.existsById(providerId)) {
            throw new IllegalArgumentException("Provider not found with ID: " + providerId);
        }
        
        return skillRepository.hasExpertSkill(providerId, skillName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getProvidersBySkills(List<String> skillNames) {
        log.debug("Fetching providers with skills: {}", skillNames);
        
        if (skillNames == null || skillNames.isEmpty()) {
            throw new IllegalArgumentException("Skill names list cannot be empty");
        }
        
        return skillRepository.findProvidersBySkills(skillNames, (long) skillNames.size());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaProvider> getCertifiedProvidersForSkill(String skillName) {
        log.debug("Fetching certified providers for skill: {}", skillName);
        return skillRepository.findCertifiedProvidersForSkill(skillName);
    }

    @Override
    @Transactional(readOnly = true)
    public long countProviderSkills(Long providerId) {
        log.debug("Counting skills for provider ID: {}", providerId);
        
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        return skillRepository.countByProvider(provider);
    }
}