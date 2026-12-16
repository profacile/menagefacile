package be.smc.services.eva_services.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {"be.smc.services.eva_services.domain.models"})
@EnableJpaRepositories(basePackages = {"be.smc.services.eva_services.domain.repositories"})
@ComponentScan(basePackages = {"be.smc.services.eva_services"})
public class EvaServicesApplication {
    public static void main(String[] args) {
        SpringApplication.run(EvaServicesApplication.class, args);
    }
}