package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.enums.ServiceType;
import be.smc.services.eva_services.domain.enums.SkilLevel;
import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.EvaUser;
import be.smc.services.eva_services.domain.models.ProviderSkill;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
class EvaProviderRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:14-3.4-alpine")
                    .asCompatibleSubstituteFor("postgres")
    );

    @Autowired
    EvaProviderRepository evaProviderRepository;

    @Autowired
    EvaUserRepository evaUserRepository;

    private EvaProvider createProvider(String email, String username, ServiceType serviceType, boolean verified, Float rating) {
        EvaUser user = EvaUser.builder()
                .email(email)
                .username(username)
                .password("testpasswordhash")
                .firstName("Test")
                .lastName("Provider")
                .active(true)
                .role(UserRole.PROVIDER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        evaUserRepository.save(user);

        EvaProvider provider = EvaProvider.builder()
                .evaUser(user)
                .bio("Bio of " + username)
                .serviceType(serviceType)
                .verified(verified)
                .verificationDate(verified ? LocalDateTime.now() : null)
                .avgRating(rating)
                .skills(new ArrayList<>()) // ← Obligatoire pour éviter le NullPointerException
                .generalAvailabilities(new ArrayList<>()) // recommandé aussi pour ces listes
                .specificAvailabilities(new ArrayList<>())
                .proposals(new ArrayList<>())
                .reviews(new ArrayList<>())
                .assignedRequests(new ArrayList<>())
                .build();

        return evaProviderRepository.save(provider);
    }



    @Test
    void shouldFindProviderByUserEmail() {
        createProvider("provider1@example.com", "provider1", ServiceType.COIFFEUSE, true, 4.5f);

        Optional<EvaProvider> result = evaProviderRepository.findByEvaUser_Email("provider1@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getEvaUser().getUsername()).isEqualTo("provider1");
    }

    @Test
    void shouldFindProviderByUserUsername() {
        createProvider("provider2@example.com", "provider2", ServiceType.PLOMBIER, false, 3.8f);

        Optional<EvaProvider> result = evaProviderRepository.findByEvaUser_Username("provider2");

        assertThat(result).isPresent();
        assertThat(result.get().getEvaUser().getEmail()).isEqualTo("provider2@example.com");
    }

    @Test
    void shouldFindProvidersByServiceType() {
        createProvider("provider3@example.com", "provider3", ServiceType.JARDINIER, true, 4.0f);
        createProvider("provider4@example.com", "provider4", ServiceType.COIFFEUSE, true, 4.2f);

        List<EvaProvider> jardinierProviders = evaProviderRepository.findByServiceType(ServiceType.JARDINIER);

        assertThat(jardinierProviders).hasSize(1);
        assertThat(jardinierProviders.get(0).getEvaUser().getUsername()).isEqualTo("provider3");
    }

    @Test
    void shouldFindAllVerifiedProviders() {
        createProvider("provider5@example.com", "provider5", ServiceType.JARDINIER, true, 4.0f);
        createProvider("provider6@example.com", "provider6", ServiceType.COIFFEUSE, false, 3.5f);

        List<EvaProvider> verifiedProviders = evaProviderRepository.findAllVerified();

        assertThat(verifiedProviders).hasSize(1);
        assertThat(verifiedProviders.get(0).getEvaUser().getUsername()).isEqualTo("provider5");
    }

    @Test
    void shouldFindProvidersBySkillName() {
        EvaProvider provider = createProvider("provider7@example.com", "provider7", ServiceType.COIFFEUSE, true, 4.3f);

        ProviderSkill skill = ProviderSkill.builder()
                .skillName("Tresses")
                .skillLevel(SkilLevel.ADVANCED)
                .hasCertification(false)
                .experienceYears(2)
                .provider(provider)
                .build();

        provider.getSkills().add(skill);
        evaProviderRepository.save(provider);

        List<EvaProvider> skilledProviders = evaProviderRepository.findBySkillName("tresses");

        assertThat(skilledProviders).hasSize(1);
        assertThat(skilledProviders.get(0).getEvaUser().getUsername()).isEqualTo("provider7");
    }


    @Test
    void shouldFindProvidersByMinimumRating() {
        createProvider("provider8@example.com", "provider8", ServiceType.COIFFEUSE, true, 4.5f);
        createProvider("provider9@example.com", "provider9", ServiceType.COIFFEUSE, true, 3.2f);

        List<EvaProvider> highlyRatedProviders = evaProviderRepository.findByMinimumRating(4.0f);

        assertThat(highlyRatedProviders).hasSize(1);
        assertThat(highlyRatedProviders.get(0).getEvaUser().getUsername()).isEqualTo("provider8");
    }
}
