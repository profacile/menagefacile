package be.smc.services.eva_services.services.impl;

import be.smc.services.eva_services.domain.enums.ServiceRequestStatus;
import be.smc.services.eva_services.domain.models.EvaClient;
import be.smc.services.eva_services.domain.models.EvaProvider;
import be.smc.services.eva_services.domain.models.Review;
import be.smc.services.eva_services.domain.models.ServiceRequest;
import be.smc.services.eva_services.domain.repositories.EvaClientRepository;
import be.smc.services.eva_services.domain.repositories.EvaProviderRepository;
import be.smc.services.eva_services.domain.repositories.ReviewRepository;
import be.smc.services.eva_services.domain.repositories.ServiceRequestRepository;
import be.smc.services.eva_services.services.EvaProviderService;
import be.smc.services.eva_services.services.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final EvaClientRepository clientRepository;
    private final EvaProviderRepository providerRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final EvaProviderService providerService;

    @Override
    @Transactional
    public Review createReview(Long clientId, Long providerId, Long serviceRequestId, Integer rating, String comment, Boolean isPublic) {
        log.info("Creating review from client ID: {} for provider ID: {}", clientId, providerId);
        
        // Vérifier le client
        EvaClient client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Client not found with ID: " + clientId));
        
        // Vérifier le prestataire
        EvaProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found with ID: " + providerId));
        
        // Vérifier la demande de service
        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));
        
        // Vérifier si la demande est complétée
        if (serviceRequest.getStatus() != ServiceRequestStatus.COMPLETED) {
            throw new IllegalStateException("Cannot review a service request that is not completed");
        }
        
        // Vérifier si une évaluation existe déjà pour cette demande
        Optional<Review> existingReview = reviewRepository.findByServiceRequest(serviceRequest);
        if (existingReview.isPresent()) {
            throw new IllegalStateException("A review already exists for this service request");
        }
        
        // Vérifier la note
        validateRating(rating);
        
        // Créer l'évaluation
        Review review = Review.builder()
                .client(client)
                .provider(provider)
                .serviceRequest(serviceRequest)
                .rating(rating)
                .comment(comment)
                .isPublic(isPublic != null ? isPublic : true)
                .createdAt(LocalDateTime.now())
                .build();
        
        Review savedReview = reviewRepository.save(review);
        
        // Ajouter l'évaluation aux listes du client et du prestataire
        client.getReviews().add(savedReview);
        clientRepository.save(client);
        
        provider.getReviews().add(savedReview);
        providerRepository.save(provider);
        
        // Mettre à jour la note moyenne du prestataire
        providerService.updateProviderRating(providerId);
        
        return savedReview;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Review> getReviewById(Long id) {
        log.debug("Fetching review by ID: {}", id);
        return reviewRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> getReviewsByClient(Long clientId) {
        log.debug("Fetching reviews by client ID: {}", clientId);
        return reviewRepository.findByClient_UserId(clientId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> getReviewsByProvider(Long providerId) {
        log.debug("Fetching reviews for provider ID: {}", providerId);
        return reviewRepository.findByProvider_UserId(providerId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Review> getReviewByServiceRequest(Long serviceRequestId) {
        log.debug("Fetching review for service request ID: {}", serviceRequestId);
        
        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Service request not found with ID: " + serviceRequestId));
        
        return reviewRepository.findByServiceRequest(serviceRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> getPublicReviews(boolean isPublic) {
        log.debug("Fetching reviews by public status: {}", isPublic);
        return reviewRepository.findByIsPublic(isPublic);
    }

    @Override
    @Transactional
    public Review updateReview(Review review) {
        log.info("Updating review ID: {}", review.getId());
        
        // Vérifier si l'évaluation existe
        if (!reviewRepository.existsById(review.getId())) {
            throw new IllegalArgumentException("Review not found with ID: " + review.getId());
        }
        
        // Vérifier la note
        validateRating(review.getRating());
        
        Review updatedReview = reviewRepository.save(review);
        
        // Mettre à jour la note moyenne du prestataire
        providerService.updateProviderRating(updatedReview.getProvider().getUserId());
        
        return updatedReview;
    }

    @Override
    @Transactional
    public Review addProviderResponse(Long reviewId, String response) {
        log.info("Adding provider response to review ID: {}", reviewId);
        
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found with ID: " + reviewId));
        
        // Ajouter la réponse
        review.setProviderResponse(response);
        review.setProviderResponseDate(LocalDateTime.now());
        
        return reviewRepository.save(review);
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId) {
        log.info("Deleting review ID: {}", reviewId);
        
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found with ID: " + reviewId));
        
        // Supprimer les références
        EvaClient client = review.getClient();
        client.getReviews().remove(review);
        clientRepository.save(client);
        
        EvaProvider provider = review.getProvider();
        provider.getReviews().remove(review);
        providerRepository.save(provider);
        
        // Supprimer l'évaluation
        reviewRepository.deleteById(reviewId);
        
        // Mettre à jour la note moyenne du prestataire
        providerService.updateProviderRating(provider.getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public Float calculateAverageRatingForProvider(Long providerId) {
        log.debug("Calculating average rating for provider ID: {}", providerId);
        
        // Vérifier si le prestataire existe
        if (!providerRepository.existsById(providerId)) {
            throw new IllegalArgumentException("Provider not found with ID: " + providerId);
        }
        
        Float avgRating = reviewRepository.calculateAverageRatingForProvider(providerId);
        return avgRating != null ? avgRating : 0.0f;
    }

    @Override
    @Transactional(readOnly = true)
    public Long countPositiveReviewsForProvider(Long providerId, Integer minRating) {
        log.debug("Counting positive reviews (>= {}) for provider ID: {}", minRating, providerId);
        
        // Vérifier si le prestataire existe
        if (!providerRepository.existsById(providerId)) {
            throw new IllegalArgumentException("Provider not found with ID: " + providerId);
        }
        
        return reviewRepository.countPositiveReviewsForProvider(providerId, minRating);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> getReviewsByRatingRange(Long providerId, int minRating, int maxRating, boolean publicOnly) {
        log.debug("Fetching reviews for provider ID: {} with rating between {} and {}, public only: {}", 
                providerId, minRating, maxRating, publicOnly);
        
        // Vérifier la plage de notes
        validateRating(minRating);
        validateRating(maxRating);
        if (minRating > maxRating) {
            throw new IllegalArgumentException("Minimum rating cannot be greater than maximum rating");
        }
        
        return reviewRepository.findReviewsByRatingRange(providerId, minRating, maxRating, publicOnly);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Review> getTopReviewsForProvider(Long providerId, Pageable pageable) {
        log.debug("Fetching top reviews for provider ID: {}", providerId);
        
        // Vérifier si le prestataire existe
        if (!providerRepository.existsById(providerId)) {
            throw new IllegalArgumentException("Provider not found with ID: " + providerId);
        }
        
        return reviewRepository.findTopReviewsForProvider(providerId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getRatingDistributionForProvider(Long providerId) {
        log.debug("Fetching rating distribution for provider ID: {}", providerId);
        
        // Vérifier si le prestataire existe
        if (!providerRepository.existsById(providerId)) {
            throw new IllegalArgumentException("Provider not found with ID: " + providerId);
        }
        
        return reviewRepository.getRatingDistributionForProvider(providerId);
    }
    
    /**
     * Valide la note
     */
    private void validateRating(Integer rating) {
        if (rating == null) {
            throw new IllegalArgumentException("Rating cannot be null");
        }
        
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
    }
}