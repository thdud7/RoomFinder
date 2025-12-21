package service;

import model.Review;
import model.User;
import model.Zone;
import repository.ReviewRepository;
import repository.UserRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final ZoneService zoneService;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         ZoneService zoneService,
                         UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.zoneService = zoneService;
        this.userRepository = userRepository;
    }


    public Review getReviewById(int reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review does not exist: " + reviewId));
    }

    public List<Review> getReviewsByZone(int zoneId) {
        ensureZoneExists(zoneId);
        List<Review> reviews = reviewRepository.findByZoneId(zoneId);
        reviews.sort(Comparator.comparing(Review::getDate).reversed());
        return reviews;
    }

    public Review createReview(ReviewCreateRequest request) {
        Zone zone = ensureZoneExists(request.getZoneId());
        User user = ensureUserExists(request.getUserId());
        validateRating(request.getRating());
        validateMoney(request.getDeposit(), "Deposit");
        validateMoney(request.getMonthly(), "Monthly rent");
        validateTitle(request.getTitle());
        validateContent(request.getContent());

        int nextId = reviewRepository.findAll().stream()
                .mapToInt(Review::getId)
                .max()
                .orElse(100) + 1;

        String nickname = sanitizeNickname(request.getNickname(), user.getNickname());
        String title = sanitizeTitle(request.getTitle());
        String date = (request.getDate() == null || request.getDate().isBlank())
                ? LocalDate.now().toString()
                : request.getDate();
        List<String> imagePaths = sanitizeImagePaths(request.getImagePaths());

        Review review = new Review(
                nextId,
                zone.getId(),
                user.getId(),
                nickname,
                title,
                request.getRating(),
                request.getDeposit(),
                request.getMonthly(),
                request.isMaintenanceIncluded(),
                request.getContent().trim(),
                date,
                imagePaths
        );

        reviewRepository.save(review);
        zoneService.recalculateZoneStats(zone.getId());
        return review;
    }

    public void deleteReview(int reviewId) {
        Review review = getReviewById(reviewId);
        reviewRepository.deleteById(reviewId);
        zoneService.recalculateZoneStats(review.getZoneId());
    }


    private Zone ensureZoneExists(int zoneId) {
        return zoneService.getZoneById(zoneId)
                .orElseThrow(() -> new IllegalArgumentException("Zone does not exist: " + zoneId));
    }

    private User ensureUserExists(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User does not exist: " + userId));
    }

    private void validateRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
    }

    private void validateMoney(int value, String field) {
        if (value < 0) {
            throw new IllegalArgumentException(field + " must be zero or positive.");
        }
    }

    private void validateContent(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Review content is required.");
        }
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Please enter a review title.");
        }
    }

    private String sanitizeNickname(String provided, String fallback) {
        if (provided != null && !provided.isBlank()) {
            return provided.trim();
        }
        return fallback;
    }

    private String sanitizeTitle(String provided) {
        if (provided == null || provided.isBlank()) {
            throw new IllegalArgumentException("Enter title.");
        }
        return provided.trim();
    }

    private List<String> sanitizeImagePaths(List<String> paths) {
        List<String> sanitized = new ArrayList<>();
        if (paths == null) {
            return sanitized;
        }
        for (String path : paths) {
            if (path != null && !path.isBlank()) {
                sanitized.add(path.trim());
            }
        }
        return sanitized;
    }
}
