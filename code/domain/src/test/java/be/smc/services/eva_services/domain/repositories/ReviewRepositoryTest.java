/*
package be.smc.services.eva_services.domain.repositories;

import be.smc.services.eva_services.domain.TestDataUtils;
import be.smc.services.eva_services.domain.enums.UserRole;
import be.smc.services.eva_services.domain.models.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
class ReviewRepositoryTest extends BaseRepositoryTest {

    private EvaUser clientUser;
    private EvaClient client;
    private EvaUser providerUser;
    private EvaProvider provider;
    private ServiceRequest serviceRequest;

    @BeforeEach
    void setUp() {
        cleanAllTables();

        // Create client
        clientUser = TestDataUtils.createUser(
                "clientUser", "client@example.com", "John", "Doe",
                UserRole.CLIENT, true, evaUserRepository);
        client = TestDataUtils.createClient(
                clientUser, "123 Main St", evaClientRepository);

        // Create provider
        providerUser = TestDataUtils.createUser(
                "providerUser", "provider@example.com", "Jane", "Smith",
                UserRole.PROVIDER, true, evaUserRepository);
        provider = TestDataUtils.createProvider(
                providerUser, "Professional plumber", "plumbing", true, evaProviderRepository);

        // Create service request
        serviceRequest = TestDataUtils.createServiceRequest(
                client, "Fix leaky faucet", "plumbing",
                "Kitchen faucet is leaking", "123 Main St", provider, serviceRequestRepository);

        flushAndClear();
    }

    @AfterEach
    void tearDown() {
        cleanAllTables();
    }

    @Test
    void findByClient_UserId_shouldReturnReviews_writtenByClient() {
        // Arrange
        Review review1 = TestDataUtils.createReview(
                client, provider, serviceRequest, 4, "Good job fixing the faucet", reviewRepository);

        // Create another client and review
        EvaUser client2User = TestDataUtils.createUser(
                "client2", "client2@example.com", "Bob", "Brown",
                UserRole.CLIENT, true, evaUserRepository);
        EvaClient client2 = TestDataUtils.createClient(
                client2User, "456 Oak St", evaClientRepository);

        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client2, "Fix shower", "plumbing",
                "Shower is not draining properly", "456 Oak St", provider, serviceRequestRepository);

        Review review2 = TestDataUtils.createReview(
                client2, provider, request2, 5, "Excellent service", reviewRepository);

        flushAndClear();

        // Act
        List<Review> client1Reviews = reviewRepository.findByClient_UserId(client.getUserId());
        List<Review> client2Reviews = reviewRepository.findByClient_UserId(client2.getUserId());

        // Assert
        assertThat(client1Reviews).hasSize(1);
        assertThat(client1Reviews).extracting("comment").containsExactly("Good job fixing the faucet");

        assertThat(client2Reviews).hasSize(1);
        assertThat(client2Reviews).extracting("comment").containsExactly("Excellent service");
    }

    @Test
    void findByProvider_UserId_shouldReturnReviews_forProvider() {
        // Arrange
        Review review1 = TestDataUtils.createReview(
                client, provider, serviceRequest, 4, "Good job fixing the faucet", reviewRepository);

        // Create another provider and review
        EvaUser provider2User = TestDataUtils.createUser(
                "provider2", "provider2@example.com", "Bob", "Brown",
                UserRole.PROVIDER, true, evaUserRepository);
        EvaProvider provider2 = TestDataUtils.createProvider(
                provider2User, "Professional electrician", "electrical", true, evaProviderRepository);

        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Fix electrical outlet", "electrical",
                "Outlet not working", "123 Main St", provider2, serviceRequestRepository);

        Review review2 = TestDataUtils.createReview(
                client, provider2, request2, 5, "Excellent electrician service", reviewRepository);

        flushAndClear();

        // Act
        List<Review> provider1Reviews = reviewRepository.findByProvider_UserId(provider.getUserId());
        List<Review> provider2Reviews = reviewRepository.findByProvider_UserId(provider2.getUserId());

        // Assert
        assertThat(provider1Reviews).hasSize(1);
        assertThat(provider1Reviews).extracting("comment").containsExactly("Good job fixing the faucet");

        assertThat(provider2Reviews).hasSize(1);
        assertThat(provider2Reviews).extracting("comment").containsExactly("Excellent electrician service");
    }

    @Test
    void findByServiceRequest_Id_shouldReturnReview_forSpecificServiceRequest() {
        // Arrange
        Review review1 = TestDataUtils.createReview(
                client, provider, serviceRequest, 4, "Good job fixing the faucet", reviewRepository);

        // Create another service request and review
        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Fix toilet", "plumbing",
                "Toilet running constantly", "123 Main St", provider, serviceRequestRepository);

        Review review2 = TestDataUtils.createReview(
                client, provider, request2, 3, "Toilet fixed but took longer than expected", reviewRepository);

        flushAndClear();

        // Act
        List<Review> request1Reviews = reviewRepository.findByServiceRequest_Id(serviceRequest.getId());
        List<Review> request2Reviews = reviewRepository.findByServiceRequest_Id(request2.getId());

        // Assert
        assertThat(request1Reviews).hasSize(1);
        assertThat(request1Reviews).extracting("comment").containsExactly("Good job fixing the faucet");

        assertThat(request2Reviews).hasSize(1);
        assertThat(request2Reviews).extracting("comment").containsExactly("Toilet fixed but took longer than expected");
    }

    @Test
    void findByIsPublic_shouldReturnReviews_byPublicStatus() {
        // Arrange
        Review review1 = TestDataUtils.createReview(
                client, provider, serviceRequest, 4, "Good job fixing the faucet", reviewRepository);
        review1.setIsPublic(true);

        // Create another review that's private
        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Fix toilet", "plumbing",
                "Toilet running constantly", "123 Main St", provider, serviceRequestRepository);

        Review review2 = TestDataUtils.createReview(
                client, provider, request2, 2, "Not satisfied with service", reviewRepository);
        review2.setIsPublic(false);

        reviewRepository.saveAll(List.of(review1, review2));
        flushAndClear();

        // Act
        List<Review> publicReviews = reviewRepository.findByIsPublic(true);
        List<Review> privateReviews = reviewRepository.findByIsPublic(false);

        // Assert
        assertThat(publicReviews).hasSize(1);
        assertThat(publicReviews).extracting("comment").containsExactly("Good job fixing the faucet");

        assertThat(privateReviews).hasSize(1);
        assertThat(privateReviews).extracting("comment").containsExactly("Not satisfied with service");
    }

    @Test
    void calculateAverageRatingForProvider_shouldReturnCorrectAverage() {
        // Arrange
        Review review1 = TestDataUtils.createReview(
                client, provider, serviceRequest, 4, "Good job fixing the faucet", reviewRepository);

        // Create additional service requests and reviews
        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Fix toilet", "plumbing",
                "Toilet running constantly", "123 Main St", provider, serviceRequestRepository);

        Review review2 = TestDataUtils.createReview(
                client, provider, request2, 5, "Excellent job with the toilet", reviewRepository);

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Unclog drain", "plumbing",
                "Kitchen sink is clogged", "123 Main St", provider, serviceRequestRepository);

        Review review3 = TestDataUtils.createReview(
                client, provider, request3, 3, "Drain fixed but area left messy", reviewRepository);

        flushAndClear();

        // Act
        Float averageRating = reviewRepository.calculateAverageRatingForProvider(provider.getUserId());

        // Assert
        assertThat(averageRating).isEqualTo(4.0f);
    }

    @Test
    void countPositiveReviewsForProvider_shouldReturnCorrectCount() {
        // Arrange
        Review review1 = TestDataUtils.createReview(
                client, provider, serviceRequest, 4, "Good job fixing the faucet", reviewRepository);

        // Create additional service requests and reviews
        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Fix toilet", "plumbing",
                "Toilet running constantly", "123 Main St", provider, serviceRequestRepository);

        Review review2 = TestDataUtils.createReview(
                client, provider, request2, 5, "Excellent job with the toilet", reviewRepository);

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Unclog drain", "plumbing",
                "Kitchen sink is clogged", "123 Main St", provider, serviceRequestRepository);

        Review review3 = TestDataUtils.createReview(
                client, provider, request3, 2, "Drain still partially clogged", reviewRepository);

        flushAndClear();

        // Act
        Long positiveReviewsCount = reviewRepository.countPositiveReviewsForProvider(provider.getUserId(), 4);
        Long allPositiveReviewsCount = reviewRepository.countPositiveReviewsForProvider(provider.getUserId(), 3);

        // Assert
        assertThat(positiveReviewsCount).isEqualTo(2L); // Only 4 and 5 star reviews
        assertThat(allPositiveReviewsCount).isEqualTo(3L); // 3, 4, and 5 star reviews
    }

    @Test
    void findByServiceRequest_shouldReturnReview_forSpecificServiceRequest() {
        // Arrange
        Review review = TestDataUtils.createReview(
                client, provider, serviceRequest, 4, "Good job fixing the faucet", reviewRepository);

        flushAndClear();

        // Act
        Optional<Review> foundReview = reviewRepository.findByServiceRequest(serviceRequest);

        // Assert
        assertThat(foundReview).isPresent();
        assertThat(foundReview.get().getComment()).isEqualTo("Good job fixing the faucet");
        assertThat(foundReview.get().getRating()).isEqualTo(4);
    }

    @Test
    void findByProviderAndRatingGreaterThanEqual_shouldReturnReviews_aboveRatingThreshold() {
        // Arrange
        Review review1 = TestDataUtils.createReview(
                client, provider, serviceRequest, 5, "Excellent service", reviewRepository);

        // Create additional service requests and reviews with varying ratings
        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Fix toilet", "plumbing",
                "Toilet running constantly", "123 Main St", provider, serviceRequestRepository);

        Review review2 = TestDataUtils.createReview(
                client, provider, request2, 4, "Good service", reviewRepository);

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Unclog drain", "plumbing",
                "Kitchen sink is clogged", "123 Main St", provider, serviceRequestRepository);

        Review review3 = TestDataUtils.createReview(
                client, provider, request3, 2, "Poor service", reviewRepository);

        flushAndClear();

        // Act
        List<Review> highRatings = reviewRepository.findByProviderAndRatingGreaterThanEqual(provider, 4);
        List<Review> averageRatings = reviewRepository.findByProviderAndRatingGreaterThanEqual(provider, 3);

        // Assert
        assertThat(highRatings).hasSize(2);
        assertThat(highRatings).extracting("comment").containsExactlyInAnyOrder(
                "Excellent service", "Good service");

        assertThat(averageRatings).hasSize(2);
    }

    @Test
    void findReviewsByRatingRange_shouldReturnReviews_withinSpecifiedRange() {
        // Arrange
        Review review1 = TestDataUtils.createReview(
                client, provider, serviceRequest, 5, "Excellent service", reviewRepository);
        review1.setIsPublic(true);

        // Create additional service requests and reviews with varying ratings
        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Fix toilet", "plumbing",
                "Toilet running constantly", "123 Main St", provider, serviceRequestRepository);

        Review review2 = TestDataUtils.createReview(
                client, provider, request2, 3, "Average service", reviewRepository);
        review2.setIsPublic(true);

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Unclog drain", "plumbing",
                "Kitchen sink is clogged", "123 Main St", provider, serviceRequestRepository);

        Review review3 = TestDataUtils.createReview(
                client, provider, request3, 1, "Terrible service", reviewRepository);
        review3.setIsPublic(false);

        reviewRepository.saveAll(List.of(review1, review2, review3));
        flushAndClear();

        // Act
        List<Review> mediumRatings = reviewRepository.findReviewsByRatingRange(
                provider.getUserId(), 2, 4, false);

        List<Review> publicMediumRatings = reviewRepository.findReviewsByRatingRange(
                provider.getUserId(), 2, 4, true);

        List<Review> allRatingsPublic = reviewRepository.findReviewsByRatingRange(
                provider.getUserId(), 1, 5, true);

        // Assert
        assertThat(mediumRatings).hasSize(1);
        assertThat(mediumRatings).extracting("comment").containsExactly("Average service");

        assertThat(publicMediumRatings).hasSize(1);
        assertThat(publicMediumRatings).extracting("comment").containsExactly("Average service");

        assertThat(allRatingsPublic).hasSize(2);
        assertThat(allRatingsPublic).extracting("comment").containsExactlyInAnyOrder(
                "Excellent service", "Average service");
    }

    @Test
    void getRatingDistributionForProvider_shouldReturnCorrectDistribution() {
        // Arrange
        Review review1 = TestDataUtils.createReview(
                client, provider, serviceRequest, 5, "Excellent service", reviewRepository);

        // Create additional service requests and reviews with varying ratings
        ServiceRequest request2 = TestDataUtils.createServiceRequest(
                client, "Fix toilet", "plumbing",
                "Toilet running constantly", "123 Main St", provider, serviceRequestRepository);

        Review review2 = TestDataUtils.createReview(
                client, provider, request2, 5, "Another excellent service", reviewRepository);

        ServiceRequest request3 = TestDataUtils.createServiceRequest(
                client, "Unclog drain", "plumbing",
                "Kitchen sink is clogged", "123 Main St", provider, serviceRequestRepository);

        Review review3 = TestDataUtils.createReview(
                client, provider, request3, 3, "Average service", reviewRepository);

        ServiceRequest request4 = TestDataUtils.createServiceRequest(
                client, "Fix showerhead", "plumbing",
                "Showerhead is leaking", "123 Main St", provider, serviceRequestRepository);

        Review review4 = TestDataUtils.createReview(
                client, provider, request4, 1, "Poor service", reviewRepository);

        flushAndClear();

        // Act
        List<Object[]> ratingDistribution = reviewRepository.getRatingDistributionForProvider(provider.getUserId());

        // Assert
        assertThat(ratingDistribution).hasSize(3); // Should have entries for ratings 5, 3, and 1

        // Check the distribution counts
        // Format is [rating, count]
        Map<Integer, Long> distributionMap = new java.util.HashMap<>();
        for (Object[] row : ratingDistribution) {
            Integer rating = (Integer) row[0];
            Long count = (Long) row[1];
            distributionMap.put(rating, count);
        }

        assertThat(distributionMap).containsEntry(5, 2L);
        assertThat(distributionMap).containsEntry(3, 1L);
        assertThat(distributionMap).containsEntry(1, 1L);
    }
}*/
