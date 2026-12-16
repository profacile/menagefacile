package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
class EvaClientRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:14-3.4-alpine")
                    .asCompatibleSubstituteFor("postgres")
    );

    @Autowired
    EvaUserRepository evaUserRepository;

    @Autowired
    EvaClientRepository evaClientRepository;

    private EvaClient createClient(String email, String username) {
        EvaUser user = EvaUser.builder()
                .email(email)
                .username(username)
                .password("hashedPassword")
                .firstName("First")
                .lastName("Last")
                .active(true)
                .role(UserRole.CLIENT)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        evaUserRepository.save(user);

        EvaClient client = EvaClient.builder()
                .evaUser(user)
                .build();

        return evaClientRepository.save(client);
    }

    @Test
    void shouldFindClientByEmail() {
        createClient("client1@example.com", "client1");

        Optional<EvaClient> result = evaClientRepository.findByEvaUser_Email("client1@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getEvaUser().getUsername()).isEqualTo("client1");
    }

    @Test
    void shouldFindClientByUsername() {
        createClient("client2@example.com", "client2");

        Optional<EvaClient> result = evaClientRepository.findByEvaUser_Username("client2");

        assertThat(result).isPresent();
        assertThat(result.get().getEvaUser().getEmail()).isEqualTo("client2@example.com");
    }
}
