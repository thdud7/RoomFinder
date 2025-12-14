package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import model.Review;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ReviewRepository extends JsonFileRepository<Review> {

    public ReviewRepository() {
        super("reviews.json", new TypeReference<>() {});
    }

    public List<Review> findAll() {
        List<Review> reviews = readAll();
        reviews.sort(Comparator.comparingInt(Review::getId));
        return reviews;
    }

    public Optional<Review> findById(int reviewId) {
        return readAll().stream()
                .filter(review -> review.getId() == reviewId)
                .findFirst();
    }

    public List<Review> findByZoneId(int zoneId) {
        return findAll().stream()
                .filter(review -> review.getZoneId() == zoneId)
                .collect(Collectors.toList());
    }

    public List<Review> findByUserId(String userId) {
        return findAll().stream()
                .filter(review -> review.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<Review> searchByKeyword(String keyword) {
        String lowered = keyword.toLowerCase();
        return findAll().stream()
                .filter(review ->
                        review.getContent().toLowerCase().contains(lowered) ||
                                review.getNickname().toLowerCase().contains(lowered))
                .collect(Collectors.toList());
    }

    public synchronized Review save(Review review) {
        List<Review> reviews = readAll();
        reviews.removeIf(existing -> existing.getId() == review.getId());
        reviews.add(review);
        writeAll(reviews);
        return review;
    }

    public synchronized void deleteById(int reviewId) {
        List<Review> reviews = readAll();
        boolean removed = reviews.removeIf(review -> review.getId() == reviewId);
        if (removed) {
            writeAll(reviews);
        }
    }
}
