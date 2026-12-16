package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.models.EvaClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for EvaClient entity.
 * Provides methods to interact with client data in the database.
 * The primary key is userId which is linked to EvaUser.
 */
@Repository
public interface EvaClientRepository extends JpaRepository<EvaClient, Long> {
    /**
     * Find a client by the email of their associated user.
     */
    Optional<EvaClient> findByEvaUser_Email(String email);

    /**
     * Find a client by the username of their associated user.
     */
    Optional<EvaClient> findByEvaUser_Username(String username);
}