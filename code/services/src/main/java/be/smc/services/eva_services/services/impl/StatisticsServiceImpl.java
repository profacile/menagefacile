package be.smc.services.eva_services.services.impl;

import be.smc.services.eva_services.domain.enums.ServiceRequestStatus;
import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.RequestProposal;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import be.smc.services.eva_services.domain.repositories.*;
import be.smc.services.eva_services.services.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatisticsServiceImpl implements StatisticsService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final RequestProposalRepository proposalRepository;
    private final ReviewRepository reviewRepository;
    private final EvaClientRepository clientRepository;
    private final EvaProviderRepository providerRepository;

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getServiceRequestCountByStatus() {
        log.debug("Calculating service request count by status");
        
        Map<String, Long> result = new HashMap<>();
        
        // Compter le nombre de demandes par statut
        for (ServiceRequestStatus status : ServiceRequestStatus.values()) {
            long count = serviceRequestRepository.countByStatus(status);
            result.put(status.name(), count);
        }
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getServiceRequestCountByType() {
        log.debug("Calculating service request count by type");
        
        Map<String, Long> result = new HashMap<>();
        
        // Récupérer toutes les demandes
        List<ServiceRequest> allRequests = serviceRequestRepository.findAll();
        
        // Regrouper et compter par type de service
        result = allRequests.stream()
                .collect(Collectors.groupingBy(
                        ServiceRequest::getServiceType,
                        Collectors.counting()
                ));
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Double> getAverageRatingByServiceType() {
        log.debug("Calculating average rating by service type");
        
        Map<String, Double> result = new HashMap<>();
        
        // Récupérer tous les prestataires
        List<EvaProvider> providers = providerRepository.findAll();
        
        // Grouper les prestataires par type de service
        Map<String, List<EvaProvider>> providersByType = providers.stream()
                .collect(Collectors.groupingBy(EvaProvider::getServiceType));
        
        // Calculer la note moyenne pour chaque type de service
        for (Map.Entry<String, List<EvaProvider>> entry : providersByType.entrySet()) {
            String serviceType = entry.getKey();
            List<EvaProvider> typeProviders = entry.getValue();
            
            double avgRating = typeProviders.stream()
                    .mapToDouble(EvaProvider::getAvgRating)
                    .average()
                    .orElse(0.0);
            
            result.put(serviceType, avgRating);
        }
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<LocalDateTime, Long> getServiceRequestTrend(int days) {
        log.debug("Calculating service request trend over {} days", days);
        
        Map<LocalDateTime, Long> result = new TreeMap<>();
        
        // Récupérer les demandes récentes
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        List<ServiceRequest> recentRequests = serviceRequestRepository.findRecentRequests(since);
        
        // Regrouper par jour
        Map<LocalDateTime, List<ServiceRequest>> requestsByDay = recentRequests.stream()
                .collect(Collectors.groupingBy(
                        req -> req.getCreatedAt().truncatedTo(ChronoUnit.DAYS)
                ));
        
        // Remplir tous les jours dans la plage spécifiée
        for (int i = 0; i < days; i++) {
            LocalDateTime day = LocalDateTime.now().minusDays(i).truncatedTo(ChronoUnit.DAYS);
            long count = requestsByDay.getOrDefault(day, Collections.emptyList()).size();
            result.put(day, count);
        }
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getTopRatedProviders(int limit) {
        log.debug("Finding top {} rated providers", limit);
        
        List<Object[]> result = new ArrayList<>();
        
        // Récupérer tous les prestataires
        List<EvaProvider> providers = providerRepository.findAll();
        
        // Trier par note moyenne décroissante
        providers.sort(Comparator.comparing(EvaProvider::getAvgRating).reversed());
        
        // Limiter au nombre demandé
        List<EvaProvider> topProviders = providers.stream()
                .limit(limit)
                .collect(Collectors.toList());
        
        // Créer le résultat
        for (EvaProvider provider : topProviders) {
            Object[] data = new Object[3];
            data[0] = provider.getUserId();
            data[1] = provider.getEvaUser().getFirstName() + " " + provider.getEvaUser().getLastName();
            data[2] = provider.getAvgRating();
            
            result.add(data);
        }
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getMostActiveClients(int limit) {
        log.debug("Finding {} most active clients", limit);
        
        List<Object[]> result = new ArrayList<>();
        
        // Récupérer tous les clients
        List<EvaClient> clients = clientRepository.findAll();
        
        // Trier par nombre de demandes de service décroissant
        clients.sort(Comparator.comparing(client -> client.getServiceRequests().size(), Comparator.reverseOrder()));
        
        // Limiter au nombre demandé
        List<EvaClient> topClients = clients.stream()
                .limit(limit)
                .collect(Collectors.toList());
        
        // Créer le résultat
        for (EvaClient client : topClients) {
            Object[] data = new Object[3];
            data[0] = client.getUserId();
            data[1] = client.getEvaUser().getFirstName() + " " + client.getEvaUser().getLastName();
            data[2] = client.getServiceRequests().size();
            
            result.add(data);
        }
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getMostPopularServiceTypes(int limit) {
        log.debug("Finding {} most popular service types", limit);
        
        List<Object[]> result = new ArrayList<>();
        
        // Récupérer toutes les demandes
        List<ServiceRequest> allRequests = serviceRequestRepository.findAll();
        
        // Compter les occurrences de chaque type de service
        Map<String, Long> countByType = allRequests.stream()
                .collect(Collectors.groupingBy(
                        ServiceRequest::getServiceType,
                        Collectors.counting()
                ));
        
        // Trier par nombre d'occurrences décroissant
        List<Map.Entry<String, Long>> sortedTypes = new ArrayList<>(countByType.entrySet());
        sortedTypes.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        
        // Limiter au nombre demandé
        List<Map.Entry<String, Long>> topTypes = sortedTypes.stream()
                .limit(limit)
                .collect(Collectors.toList());
        
        // Créer le résultat
        for (Map.Entry<String, Long> entry : topTypes) {
            Object[] data = new Object[2];
            data[0] = entry.getKey();
            data[1] = entry.getValue();
            
            result.add(data);
        }
        
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Double> getAverageResponseTimeByServiceType() {
        log.debug("Calculating average response time by service type");
        
        Map<String, Double> result = new HashMap<>();
        
        // Récupérer toutes les propositions
        List<RequestProposal> allProposals = proposalRepository.findAll();
        
        // Grouper par type de service
        Map<String, List<RequestProposal>> proposalsByType = new HashMap<>();
        
        for (RequestProposal proposal : allProposals) {
            ServiceRequest request = proposal.getServiceRequest();
            String serviceType = request.getServiceType();
            
            proposalsByType.computeIfAbsent(serviceType, k -> new ArrayList<>()).add(proposal);
        }
        
        // Calculer le temps de réponse moyen pour chaque type de service
        for (Map.Entry<String, List<RequestProposal>> entry : proposalsByType.entrySet()) {
            String serviceType = entry.getKey();
            List<RequestProposal> proposals = entry.getValue();
            
            double avgResponseTime = proposals.stream()
                    .mapToDouble(proposal -> {
                        // Calculer la différence entre la date de création de la demande et la date de création de la proposition
                        LocalDateTime requestCreatedAt = proposal.getServiceRequest().getCreatedAt();
                        LocalDateTime proposalCreatedAt = proposal.getCreatedAt();
                        
                        return ChronoUnit.HOURS.between(requestCreatedAt, proposalCreatedAt);
                    })
                    .average()
                    .orElse(0.0);
            
            result.put(serviceType, avgResponseTime);
        }
        
        return result;
    }
}