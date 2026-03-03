package repository;

import model.Review;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ReviewRepository extends JsonFileRepository<Review> {

    public ReviewRepository() {
        super("reviews.json");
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

    @Override
    protected Review fromJson(Map<String, Object> json) {
        Review review = new Review();
        review.setId(asInt(json.get("id")));
        review.setZoneId(asInt(json.get("zoneId")));
        review.setUserId((String) json.getOrDefault("userId", ""));
        review.setNickname((String) json.getOrDefault("nickname", ""));
        review.setTitle((String) json.getOrDefault("title", ""));
        review.setRating(asInt(json.get("rating")));
        review.setDeposit(asInt(json.get("deposit")));
        review.setMonthly(asInt(json.get("monthly")));
        review.setMaintenanceIncluded(asBoolean(json.get("maintenanceIncluded")));
        review.setContent((String) json.getOrDefault("content", ""));
        review.setDate((String) json.getOrDefault("date", ""));
        review.setImagePaths(asStringList(json.get("imagePaths")));
        return review;
    }

    @Override
    protected Map<String, Object> toJson(Review review) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", review.getId());
        map.put("zoneId", review.getZoneId());
        map.put("userId", review.getUserId());
        map.put("nickname", review.getNickname());
        map.put("title", review.getTitle());
        map.put("rating", review.getRating());
        map.put("deposit", review.getDeposit());
        map.put("monthly", review.getMonthly());
        map.put("maintenanceIncluded", review.isMaintenanceIncluded());
        map.put("content", review.getContent());
        map.put("date", review.getDate());
        map.put("imagePaths", new ArrayList<>(review.getImagePaths()));
        return map;
    }

    private int asInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String str && !str.isBlank()) {
            return Integer.parseInt(str.trim());
        }
        return 0;
    }

    private boolean asBoolean(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value instanceof String str) {
            return Boolean.parseBoolean(str);
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private List<String> asStringList(Object value) {
        if (value instanceof List<?> list) {
            List<String> result = new ArrayList<>();
            for (Object item : list) {
                if (item instanceof String str) {
                    result.add(str);
                }
            }
            return result;
        }
        return new ArrayList<>();
    }
}
