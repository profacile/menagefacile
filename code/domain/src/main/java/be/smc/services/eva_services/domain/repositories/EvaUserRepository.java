package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.EvaUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for EvaUser entity.
 * Provides methods to interact with user data in the database.
 */
@Repository
public interface EvaUserRepository extends JpaRepository<EvaUser, Long> {
    /**
     * Find a user by their username.
     */
    Optional<EvaUser> findByUsername(String username);

    /**
     * Find a user by their email address.
     */
    Optional<EvaUser> findByEmail(String email);

    /**
     * Check if a username already exists.
     */
    boolean existsByUsername(String username);

    /**
     * Check if an email address already exists.
     */
    boolean existsByEmail(String email);

    /**
     * Find all users with a specific role.
     */
    List<EvaUser> findByRole(UserRole role);
}