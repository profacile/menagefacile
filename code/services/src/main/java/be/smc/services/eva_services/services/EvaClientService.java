package be.smc.services.eva_services.services;



import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaUser;
import be.smc.services.eva_services.domain.models.Review;
import be.smc.services.eva_services.domain.models.ServiceRequest;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service pour la gestion des clients
 */
public interface EvaClientService {
    EvaClient createClient(EvaUser user, String address, Map<String, Object> preferences);
    Optional<EvaClient> getClientById(Long userId);
    Optional<EvaClient> getClientByUsername(String username);
    Optional<EvaClient> getClientByEmail(String email);
    EvaClient updateClient(EvaClient client);
    void deleteClient(Long userId);
    List<ServiceRequest> getClientServiceRequests(Long clientId);
    List<Review> getClientReviews(Long clientId);
}