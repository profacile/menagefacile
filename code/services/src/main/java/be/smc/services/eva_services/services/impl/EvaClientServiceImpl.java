package be.smc.services.eva_services.services.impl;

import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaUser;
import be.smc.services.eva_services.domain.models.Review;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import be.smc.services.eva_services.domain.repositories.EvaClientRepository;
import be.smc.services.eva_services.domain.repositories.EvaUserRepository;
import be.smc.services.eva_services.domain.repositories.ReviewRepository;
import be.smc.services.eva_services.domain.repositories.ServiceRequestRepository;
import be.smc.services.eva_services.services.EvaClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EvaClientServiceImpl implements EvaClientService {

    private final EvaClientRepository clientRepository;
    private final EvaUserRepository userRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final ReviewRepository reviewRepository;

    @Override
    @Transactional
    public EvaClient createClient(EvaUser user, String address, Map<String, Object> preferences) {
        log.info("Creating client profile for user ID: {}", user.getId());
        
        // Vérifier si l'utilisateur existe
        if (!userRepository.existsById(user.getId())) {
            throw new IllegalArgumentException("User not found with ID: " + user.getId());
        }
        
        // Vérifier si l'utilisateur a déjà un profil client
        if (clientRepository.findById(user.getId()).isPresent()) {
            throw new IllegalStateException("User already has a client profile with ID: " + user.getId());
        }
        
        // Créer le profil client
        EvaClient client = EvaClient.builder()
                .userId(user.getId())
                .evaUser(user)
                .address(address)
                .preferences(preferences)
                .build();
        
        return clientRepository.save(client);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EvaClient> getClientById(Long userId) {
        log.debug("Fetching client by user ID: {}", userId);
        return clientRepository.findById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EvaClient> getClientByUsername(String username) {
        log.debug("Fetching client by username: {}", username);
        return clientRepository.findByEvaUser_Username(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EvaClient> getClientByEmail(String email) {
        log.debug("Fetching client by email: {}", email);
        return clientRepository.findByEvaUser_Email(email);
    }

    @Override
    @Transactional
    public EvaClient updateClient(EvaClient client) {
        log.info("Updating client profile for user ID: {}", client.getUserId());
        
        // Vérifier si le client existe
        if (!clientRepository.existsById(client.getUserId())) {
            throw new IllegalArgumentException("Client not found with user ID: " + client.getUserId());
        }
        
        return clientRepository.save(client);
    }

    @Override
    @Transactional
    public void deleteClient(Long userId) {
        log.info("Deleting client profile for user ID: {}", userId);
        
        // Vérifier si le client existe
        if (!clientRepository.existsById(userId)) {
            throw new IllegalArgumentException("Client not found with user ID: " + userId);
        }
        
        // Supprimer le client
        clientRepository.deleteById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequest> getClientServiceRequests(Long clientId) {
        log.debug("Fetching service requests for client ID: {}", clientId);
        
        // Vérifier si le client existe
        if (!clientRepository.existsById(clientId)) {
            throw new IllegalArgumentException("Client not found with user ID: " + clientId);
        }
        
        return serviceRequestRepository.findByClient_UserId(clientId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> getClientReviews(Long clientId) {
        log.debug("Fetching reviews by client ID: {}", clientId);
        
        // Vérifier si le client existe
        if (!clientRepository.existsById(clientId)) {
            throw new IllegalArgumentException("Client not found with user ID: " + clientId);
        }
        
        return reviewRepository.findByClient_UserId(clientId);
    }
}