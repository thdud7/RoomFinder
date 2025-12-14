package service.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Represents a partial update payload for an existing review.
 */
public class ReviewUpdateRequest {
    private Integer zoneId;
    private String nickname;
    private String title;
    private Integer rating;
    private Integer deposit;
    private Integer monthly;
    private Boolean maintenanceIncluded;
    private String content;
    private String date;
    private List<String> imagePaths;

    private ReviewUpdateRequest() {
    }

    public static Builder builder() {
        return new Builder();
    }

    public Optional<Integer> getZoneId() {
        return Optional.ofNullable(zoneId);
    }

    public Optional<String> getNickname() {
        return Optional.ofNullable(nickname);
    }

    public Optional<String> getTitle() {
        return Optional.ofNullable(title);
    }

    public Optional<Integer> getRating() {
        return Optional.ofNullable(rating);
    }

    public Optional<Integer> getDeposit() {
        return Optional.ofNullable(deposit);
    }

    public Optional<Integer> getMonthly() {
        return Optional.ofNullable(monthly);
    }

    public Optional<Boolean> getMaintenanceIncluded() {
        return Optional.ofNullable(maintenanceIncluded);
    }

    public Optional<String> getContent() {
        return Optional.ofNullable(content);
    }

    public Optional<String> getDate() {
        return Optional.ofNullable(date);
    }

    public Optional<List<String>> getImagePaths() {
        return Optional.ofNullable(imagePaths).map(ArrayList::new);
    }

    public static final class Builder {
        private final ReviewUpdateRequest request = new ReviewUpdateRequest();

        private Builder() {}

        public Builder zoneId(Integer zoneId) {
            request.zoneId = zoneId;
            return this;
        }

        public Builder nickname(String nickname) {
            request.nickname = nickname;
            return this;
        }

        public Builder title(String title) {
            request.title = title;
            return this;
        }

        public Builder rating(Integer rating) {
            request.rating = rating;
            return this;
        }

        public Builder deposit(Integer deposit) {
            request.deposit = deposit;
            return this;
        }

        public Builder monthly(Integer monthly) {
            request.monthly = monthly;
            return this;
        }

        public Builder maintenanceIncluded(Boolean maintenanceIncluded) {
            request.maintenanceIncluded = maintenanceIncluded;
            return this;
        }

        public Builder content(String content) {
            request.content = content;
            return this;
        }

        public Builder date(String date) {
            request.date = date;
            return this;
        }

        public Builder imagePaths(List<String> imagePaths) {
            request.imagePaths = imagePaths == null ? null : new ArrayList<>(imagePaths);
            return this;
        }

        public ReviewUpdateRequest build() {
            return request;
        }
    }
}
