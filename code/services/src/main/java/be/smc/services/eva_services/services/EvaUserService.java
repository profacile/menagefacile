package be.smc.services.eva_services.services;

import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * Service pour la gestion des utilisateurs
 */
public interface EvaUserService {
    EvaUser createUser(String username, String email, String password, String firstName, String lastName, UserRole role);
    Optional<EvaUser> getUserById(Long id);
    Optional<EvaUser> getUserByUsername(String username);
    Optional<EvaUser> getUserByEmail(String email);
    List<EvaUser> getAllUsers();
    List<EvaUser> getUsersByRole(UserRole role);
    EvaUser updateUser(EvaUser user);
    void deleteUser(Long id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}