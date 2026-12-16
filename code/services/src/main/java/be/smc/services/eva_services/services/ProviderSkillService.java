package be.smc.services.eva_services.services;

import be.smc.services.eva_services.domain.enums.SkilLevel;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.ProviderSkill;

import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des compétences des prestataires
 */
public interface ProviderSkillService {
    ProviderSkill addSkill(EvaProvider provider, String skillName, Integer experienceYears, SkilLevel skillLevel, boolean hasCertification, String certificationDetails);
    List<ProviderSkill> getProviderSkills(Long providerId);
    Optional<ProviderSkill> getSkillById(Long skillId);
    ProviderSkill updateSkill(ProviderSkill skill);
    void deleteSkill(Long skillId);
    boolean hasExpertSkill(Long providerId, String skillName);
    List<EvaProvider> getProvidersBySkills(List<String> skillNames);
    List<EvaProvider> getCertifiedProvidersForSkill(String skillName);
    long countProviderSkills(Long providerId);
}