package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.EvaUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
class EvaUserRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:14-3.4-alpine")
                    .asCompatibleSubstituteFor("postgres")
    );

    @Autowired
    private EvaUserRepository evaUserRepository;

    @Test
    void shouldFindUserByEmail() {
        // GIVEN: sauvegarde un utilisateur en base
        EvaUser user = EvaUser.builder()
                .username("testuser")
                .email("test@example.com")
                .password("hashed_password")
                .firstName("Test")
                .lastName("User")
                .role(UserRole.CLIENT)
                .active(true)
                .build();

        evaUserRepository.save(user);

        // WHEN: recherche de l'utilisateur par email
        Optional<EvaUser> foundUser = evaUserRepository.findByEmail("test@example.com");

        // THEN: vérification que l'utilisateur est trouvé et correct
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("testuser");
    }

    @Test
    void shouldReturnEmptyWhenEmailNotFound() {
        // GIVEN: aucun utilisateur enregistré en base

        // WHEN: recherche par un email inconnu
        Optional<EvaUser> foundUser = evaUserRepository.findByEmail("unknown@example.com");

        // THEN: vérification que l'utilisateur n'est pas trouvé
        assertThat(foundUser).isNotPresent();
    }

    @Test
    void shouldCheckUsernameExists() {
        // GIVEN: sauvegarde un utilisateur en base
        EvaUser user = EvaUser.builder()
                .username("existinguser")
                .email("existing@example.com")
                .password("hashed_password")
                .firstName("Existing")
                .lastName("User")
                .role(UserRole.PROVIDER)
                .active(true)
                .build();

        evaUserRepository.save(user);

        // WHEN & THEN
        assertThat(evaUserRepository.existsByUsername("existinguser")).isTrue();
        assertThat(evaUserRepository.existsByUsername("unknownuser")).isFalse();
    }
}
