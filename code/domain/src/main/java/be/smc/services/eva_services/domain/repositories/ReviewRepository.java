package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.Review;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Review entity.
 * Provides methods to interact with review data in the database.
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    /**
     * Find all reviews written by a specific client.
     */
    List<Review> findByClient_UserId(Long clientId);

    /**
     * Find all reviews for a specific provider.
     */
    List<Review> findByProvider_UserId(Long providerId);

    /**
     * Find all reviews for a specific service request.
     */
    List<Review> findByServiceRequest_Id(Long serviceRequestId);

    /**
     * Find all reviews by their public visibility status.
     */
    List<Review> findByIsPublic(boolean isPublic);

    /**
     * Calculate the average rating for a provider.
     */
    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM Review r WHERE r.provider.userId = :providerId")
    Float calculateAverageRatingForProvider(@Param("providerId") Long providerId);

    /**
     * Count positive reviews (above a minimum rating) for a provider.
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.provider.userId = :providerId AND r.rating >= :minRating")
    Long countPositiveReviewsForProvider(
            @Param("providerId") Long providerId,
            @Param("minRating") Integer minRating
    );

    /**
     * Find all reviews for a specific provider.
     */
    List<Review> findByProvider(EvaProvider provider);

    /**
     * Find all reviews for a provider with pagination.
     */
    Page<Review> findByProvider(EvaProvider provider, Pageable pageable);

    /**
     * Find all reviews written by a specific client.
     */
    List<Review> findByClient(EvaClient client);

    /**
     * Find all reviews written by a client with pagination.
     */
    Page<Review> findByClient(EvaClient client, Pageable pageable);

    /**
     * Find review for a specific service request.
     */
    Optional<Review> findByServiceRequest(ServiceRequest serviceRequest);

    /**
     * Find all public reviews for a provider.
     */
    List<Review> findByProviderAndIsPublic(EvaProvider provider, boolean isPublic);

    /**
     * Find all public reviews for a provider with pagination.
     */
    Page<Review> findByProviderAndIsPublic(EvaProvider provider, boolean isPublic, Pageable pageable);

    /**
     * Find reviews with a specific rating or higher.
     */
    List<Review> findByProviderAndRatingGreaterThanEqual(EvaProvider provider, int minRating);

    /**
     * Find reviews with a specific rating or lower.
     */
    List<Review> findByProviderAndRatingLessThanEqual(EvaProvider provider, int maxRating);

    /**
     * Count reviews for a provider.
     */
    long countByProvider(EvaProvider provider);

    /**
     * Find reviews that have provider responses.
     */
    List<Review> findByProviderAndProviderResponseIsNotNull(EvaProvider provider);

    /**
     * Find reviews that need provider responses.
     */
    List<Review> findByProviderAndProviderResponseIsNull(EvaProvider provider);

    /**
     * Find the most recent reviews.
     */
    Page<Review> findByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Find top reviews (highest rating) for a provider.
     */
    @Query("SELECT r FROM Review r WHERE r.provider.userId = :providerId AND r.isPublic = true ORDER BY r.rating DESC")
    Page<Review> findTopReviewsForProvider(@Param("providerId") Long providerId, Pageable pageable);

    /**
     * Find reviews by rating range.
     */
    @Query("SELECT r FROM Review r " +
            "WHERE r.provider.userId = :providerId " +
            "AND r.rating BETWEEN :minRating AND :maxRating " +
            "AND (:publicOnly = false OR r.isPublic = true)")
    List<Review> findReviewsByRatingRange(
            @Param("providerId") Long providerId,
            @Param("minRating") int minRating,
            @Param("maxRating") int maxRating,
            @Param("publicOnly") boolean publicOnly);

    /**
     * Get distribution of ratings for a provider.
     */
    @Query("SELECT r.rating as rating, COUNT(r) as count FROM Review r " +
            "WHERE r.provider.userId = :providerId " +
            "GROUP BY r.rating " +
            "ORDER BY r.rating DESC")
    List<Object[]> getRatingDistributionForProvider(@Param("providerId") Long providerId);
}