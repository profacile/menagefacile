/*
package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.TestDataUtils;
import be.smc.services.eva_services.domain.enums.SkilLevel;
import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.EvaUser;
import be.smc.services.eva_services.domain.models.ProviderSkill;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class ProviderSkillRepositoryTest extends BaseRepositoryTest {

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
    void findByProvider_UserId_shouldReturnSkills_forSpecificProvider() {
        // Arrange
        ProviderSkill skill1 = TestDataUtils.createProviderSkill(
                provider1, "Pipe fitting", SkilLevel.EXPERT, providerSkillRepository);
        ProviderSkill skill2 = TestDataUtils.createProviderSkill(
                provider1, "Soldering", SkilLevel.ADVANCED, providerSkillRepository);
        ProviderSkill skill3 = TestDataUtils.createProviderSkill(
                provider2, "Pipe fitting", SkilLevel.INTERMEDIATE, providerSkillRepository);

        flushAndClear();

        // Act
        List<ProviderSkill> provider1Skills = providerSkillRepository.findByProvider_UserId(provider1.getUserId());
        List<ProviderSkill> provider2Skills = providerSkillRepository.findByProvider_UserId(provider2.getUserId());

        // Assert
        assertThat(provider1Skills).hasSize(2);
        assertThat(provider1Skills).extracting("skillName").containsExactlyInAnyOrder("Pipe fitting", "Soldering");

        assertThat(provider2Skills).hasSize(1);
        assertThat(provider2Skills).extracting("skillName").containsExactly("Pipe fitting");
    }

    @Test
    void findBySkillName_shouldReturnSkills_withSpecificName() {
        // Arrange
        ProviderSkill skill1 = TestDataUtils.createProviderSkill(
                provider1, "Pipe fitting", SkilLevel.EXPERT, providerSkillRepository);
        ProviderSkill skill2 = TestDataUtils.createProviderSkill(
                provider1, "Soldering", SkilLevel.ADVANCED, providerSkillRepository);
        ProviderSkill skill3 = TestDataUtils.createProviderSkill(
                provider2, "Pipe fitting", SkilLevel.INTERMEDIATE, providerSkillRepository);

        flushAndClear();

        // Act
        List<ProviderSkill> pipeFittingSkills = providerSkillRepository.findBySkillName("Pipe fitting");
        List<ProviderSkill> solderingSkills = providerSkillRepository.findBySkillName("Soldering");

        // Assert
        assertThat(pipeFittingSkills).hasSize(2);
        assertThat(pipeFittingSkills).extracting("provider.userId")
                .containsExactlyInAnyOrder(provider1.getUserId(), provider2.getUserId());

        assertThat(solderingSkills).hasSize(1);
        assertThat(solderingSkills).extracting("provider.userId").containsExactly(provider1.getUserId());
    }

    @Test
    void findByProviderAndSkillNameIgnoreCase_shouldReturnSkill_matchingProviderAndName() {
        // Arrange
        ProviderSkill skill1 = TestDataUtils.createProviderSkill(
                provider1, "Pipe fitting", SkilLevel.EXPERT, providerSkillRepository);
        ProviderSkill skill2 = TestDataUtils.createProviderSkill(
                provider1, "Soldering", SkilLevel.ADVANCED, providerSkillRepository);

        flushAndClear();

        // Act
        Optional<ProviderSkill> exactMatch = providerSkillRepository.findByProviderAndSkillNameIgnoreCase(
                provider1, "Pipe fitting");
        Optional<ProviderSkill> caseInsensitiveMatch = providerSkillRepository.findByProviderAndSkillNameIgnoreCase(
                provider1, "pipe FITTING");
        Optional<ProviderSkill> nonExistentMatch = providerSkillRepository.findByProviderAndSkillNameIgnoreCase(
                provider1, "Welding");

        // Assert
        assertThat(exactMatch).isPresent();
        assertThat(exactMatch.get().getSkillLevel()).isEqualTo(SkilLevel.EXPERT);

        assertThat(caseInsensitiveMatch).isPresent();
        assertThat(caseInsensitiveMatch.get().getSkillLevel()).isEqualTo(SkilLevel.EXPERT);

        assertThat(nonExistentMatch).isEmpty();
    }

    @Test
    void findByProviderAndExperienceYearsGreaterThanEqual_shouldReturnSkills_aboveExperienceThreshold() {
        // Arrange
        ProviderSkill skill1 = TestDataUtils.createProviderSkill(
                provider1, "Pipe fitting", SkilLevel.EXPERT, providerSkillRepository);
        skill1.setExperienceYears(10);

        ProviderSkill skill2 = TestDataUtils.createProviderSkill(
                provider1, "Soldering", SkilLevel.ADVANCED, providerSkillRepository);
        skill2.setExperienceYears(5);

        ProviderSkill skill3 = TestDataUtils.createProviderSkill(
                provider1, "Drain cleaning", SkilLevel.INTERMEDIATE, providerSkillRepository);
        skill3.setExperienceYears(2);

        providerSkillRepository.saveAll(Arrays.asList(skill1, skill2, skill3));
        flushAndClear();

        // Act
        List<ProviderSkill> seniorSkills = providerSkillRepository.findByProviderAndExperienceYearsGreaterThanEqual(provider1, 5);
        List<ProviderSkill> allSkills = providerSkillRepository.findByProviderAndExperienceYearsGreaterThanEqual(provider1, 1);

        // Assert
        assertThat(seniorSkills).hasSize(2);
        assertThat(seniorSkills).extracting("skillName").containsExactlyInAnyOrder("Pipe fitting", "Soldering");

        assertThat(allSkills).hasSize(3);
    }

    @Test
    void findByProviderAndHasCertification_shouldReturnSkills_withSpecificCertificationStatus() {
        // Arrange
        ProviderSkill skill1 = TestDataUtils.createProviderSkill(
                provider1, "Pipe fitting", SkilLevel.EXPERT, providerSkillRepository);
        skill1.setHasCertification(true);
        skill1.setCertificationDetails("Master Plumber Association");

        ProviderSkill skill2 = TestDataUtils.createProviderSkill(
                provider1, "Soldering", SkilLevel.ADVANCED, providerSkillRepository);
        skill2.setHasCertification(true);
        skill2.setCertificationDetails("Advanced Soldering Institute");

        ProviderSkill skill3 = TestDataUtils.createProviderSkill(
                provider1, "Drain cleaning", SkilLevel.INTERMEDIATE, providerSkillRepository);
        skill3.setHasCertification(false);

        providerSkillRepository.saveAll(Arrays.asList(skill1, skill2, skill3));
        flushAndClear();

        // Act
        List<ProviderSkill> certifiedSkills = providerSkillRepository.findByProviderAndHasCertification(provider1, true);
        List<ProviderSkill> uncertifiedSkills = providerSkillRepository.findByProviderAndHasCertification(provider1, false);

        // Assert
        assertThat(certifiedSkills).hasSize(2);
        assertThat(certifiedSkills).extracting("skillName").containsExactlyInAnyOrder("Pipe fitting", "Soldering");

        assertThat(uncertifiedSkills).hasSize(1);
        assertThat(uncertifiedSkills).extracting("skillName").containsExactly("Drain cleaning");
    }

    @Test
    void findProvidersBySkill_shouldReturnProviders_withSpecificSkill() {
        // Arrange
        ProviderSkill skill1 = TestDataUtils.createProviderSkill(
                provider1, "Pipe fitting", SkilLevel.EXPERT, providerSkillRepository);
        ProviderSkill skill2 = TestDataUtils.createProviderSkill(
                provider1, "Soldering", SkilLevel.ADVANCED, providerSkillRepository);
        ProviderSkill skill3 = TestDataUtils.createProviderSkill(
                provider2, "Pipe fitting", SkilLevel.INTERMEDIATE, providerSkillRepository);

        flushAndClear();

        // Act
        List<EvaProvider> pipeFittingProviders = providerSkillRepository.findProvidersBySkill("pipe fitting");
        List<EvaProvider> solderingProviders = providerSkillRepository.findProvidersBySkill("soldering");

        // Assert
        assertThat(pipeFittingProviders).hasSize(2);
        assertThat(pipeFittingProviders).extracting("bio")
                .containsExactlyInAnyOrder("Experienced plumber", "Novice plumber");

        assertThat(solderingProviders).hasSize(1);
        assertThat(solderingProviders).extracting("bio").containsExactly("Experienced plumber");
    }

    @Test
    void findProvidersBySkills_shouldReturnProviders_withAllSpecifiedSkills() {
        // Arrange
        ProviderSkill skill1 = TestDataUtils.createProviderSkill(
                provider1, "Pipe fitting", SkilLevel.EXPERT, providerSkillRepository);
        ProviderSkill skill2 = TestDataUtils.createProviderSkill(
                provider1, "Soldering", SkilLevel.ADVANCED, providerSkillRepository);
        ProviderSkill skill3 = TestDataUtils.createProviderSkill(
                provider1, "Drain cleaning", SkilLevel.INTERMEDIATE, providerSkillRepository);
        ProviderSkill skill4 = TestDataUtils.createProviderSkill(
                provider2, "Pipe fitting", SkilLevel.INTERMEDIATE, providerSkillRepository);
        ProviderSkill skill5 = TestDataUtils.createProviderSkill(
                provider2, "Drain cleaning", SkilLevel.BEGINNER, providerSkillRepository);

        flushAndClear();

        // Act
        List<EvaProvider> providersWithBothSkills = providerSkillRepository.findProvidersBySkills(
                Arrays.asList("pipe fitting", "drain cleaning"), 2);
        List<EvaProvider> providersWithAllThreeSkills = providerSkillRepository.findProvidersBySkills(
                Arrays.asList("pipe fitting", "drain cleaning", "soldering"), 3);

        // Assert
        assertThat(providersWithBothSkills).hasSize(2);
        assertThat(providersWithBothSkills).extracting("bio")
                .containsExactlyInAnyOrder("Experienced plumber", "Novice plumber");

        assertThat(providersWithAllThreeSkills).hasSize(1);
        assertThat(providersWithAllThreeSkills).extracting("bio").containsExactly("Experienced plumber");
    }

    @Test
    void hasExpertSkill_shouldReturnTrue_whenProviderHasExpertLevelSkill() {
        // Arrange
        ProviderSkill skill1 = TestDataUtils.createProviderSkill(
                provider1, "Pipe fitting", SkilLevel.EXPERT, providerSkillRepository);
        ProviderSkill skill2 = TestDataUtils.createProviderSkill(
                provider1, "Soldering", SkilLevel.ADVANCED, providerSkillRepository);
        ProviderSkill skill3 = TestDataUtils.createProviderSkill(
                provider2, "Pipe fitting", SkilLevel.INTERMEDIATE, providerSkillRepository);

        flushAndClear();

        // Act
        boolean provider1HasExpertPipeFitting = providerSkillRepository.hasExpertSkill(
                provider1.getUserId(), "pipe fitting");
        boolean provider1HasExpertSoldering = providerSkillRepository.hasExpertSkill(
                provider1.getUserId(), "soldering");
        boolean provider2HasExpertPipeFitting = providerSkillRepository.hasExpertSkill(
                provider2.getUserId(), "pipe fitting");

        // Assert
        assertThat(provider1HasExpertPipeFitting).isTrue();
        assertThat(provider1HasExpertSoldering).isFalse();
        assertThat(provider2HasExpertPipeFitting).isFalse();
    }
}*/
