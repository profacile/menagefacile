package be.smc.services.eva_services.services;

import be.smc.services.eva_services.domain.models.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des évaluations
 */
public interface ReviewService {
    Review createReview(Long clientId, Long providerId, Long serviceRequestId, Integer rating, String comment, Boolean isPublic);
    Optional<Review> getReviewById(Long id);
    List<Review> getReviewsByClient(Long clientId);
    List<Review> getReviewsByProvider(Long providerId);
    Optional<Review> getReviewByServiceRequest(Long serviceRequestId);
    List<Review> getPublicReviews(boolean isPublic);
    Review updateReview(Review review);
    Review addProviderResponse(Long reviewId, String response);
    void deleteReview(Long reviewId);
    Float calculateAverageRatingForProvider(Long providerId);
    Long countPositiveReviewsForProvider(Long providerId, Integer minRating);
    List<Review> getReviewsByRatingRange(Long providerId, int minRating, int maxRating, boolean publicOnly);
    Page<Review> getTopReviewsForProvider(Long providerId, Pageable pageable);
    List<Object[]> getRatingDistributionForProvider(Long providerId);
}