package be.smc.services.eva_services.domain;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(exclude = {FlywayAutoConfiguration.class})
@EntityScan(basePackages = {"be.smc.services.eva_services.domain.models"})
@EnableJpaRepositories(basePackages = {"be.smc.services.eva_services.domain.repositories"})
public class TestBootstrap {
    // Classe vide pour la configuration des tests
}