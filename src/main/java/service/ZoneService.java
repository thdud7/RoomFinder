package service;

import model.Review;
import model.Zone;
import repository.ReviewRepository;
import repository.ZoneRepository;

import java.util.List;
import java.util.Optional;

public class ZoneService {
    private final ZoneRepository zoneRepository;
    private final ReviewRepository reviewRepository;

    public ZoneService(ZoneRepository zoneRepository, ReviewRepository reviewRepository) {
        this.zoneRepository = zoneRepository;
        this.reviewRepository = reviewRepository;
    }

    public List<Zone> getAllZones() {
        return zoneRepository.findAll();
    }

    public Optional<Zone> getZoneById(int zoneId) {
        return zoneRepository.findById(zoneId);
    }

    public Zone recalculateZoneStats(int zoneId) {
        Zone zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new IllegalArgumentException("Zone does not exist: " + zoneId));

        List<Review> reviews = reviewRepository.findByZoneId(zoneId);
        zone.setReviewCount(reviews.size());
        double avg = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        zone.setAverageRating(Math.round(avg * 10.0) / 10.0);
        zoneRepository.save(zone);
        return zone;
    }
}
