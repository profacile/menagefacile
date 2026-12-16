package be.smc.services.eva_services.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Service pour la gestion des statistiques et rapports
 */
public interface StatisticsService {
    Map<String, Long> getServiceRequestCountByStatus();
    Map<String, Long> getServiceRequestCountByType();
    Map<String, Double> getAverageRatingByServiceType();
    Map<LocalDateTime, Long> getServiceRequestTrend(int days);
    List<Object[]> getTopRatedProviders(int limit);
    List<Object[]> getMostActiveClients(int limit);
    List<Object[]> getMostPopularServiceTypes(int limit);
    Map<String, Double> getAverageResponseTimeByServiceType();
}