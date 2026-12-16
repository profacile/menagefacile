package be.smc.services.eva_services.rest.service;

import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.EvaUser;

/**
 * Service pour l'authentification et la sécurité
 */
public interface AuthService {
    String authenticateUser(String username, String password);
    EvaUser registerUser(String username, String email, String password, String firstName, String lastName, UserRole role);
    void logoutUser(String token);
    EvaUser getCurrentUser();
    boolean isAuthenticated();
    boolean hasRole(UserRole role);
}