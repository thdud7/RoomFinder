package service.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the payload for creating a new review.
 */
public class ReviewCreateRequest {
    private final int zoneId;
    private final String userId;
    private final String nickname;
    private final String title;
    private final int rating;
    private final int deposit;
    private final int monthly;
    private final boolean maintenanceIncluded;
    private final String content;
    private final String date;
    private final List<String> imagePaths;

    public ReviewCreateRequest(int zoneId,
                               String userId,
                               String nickname,
                               String title,
                               int rating,
                               int deposit,
                               int monthly,
                               boolean maintenanceIncluded,
                               String content,
                               String date,
                               List<String> imagePaths) {
        this.zoneId = zoneId;
        this.userId = userId;
        this.nickname = nickname;
        this.title = title;
        this.rating = rating;
        this.deposit = deposit;
        this.monthly = monthly;
        this.maintenanceIncluded = maintenanceIncluded;
        this.content = content;
        this.date = date;
        this.imagePaths = imagePaths == null ? new ArrayList<>() : new ArrayList<>(imagePaths);
    }

    public int getZoneId() {
        return zoneId;
    }

    public String getUserId() {
        return userId;
    }

    public String getNickname() {
        return nickname;
    }

    public String getTitle() {
        return title;
    }

    public int getRating() {
        return rating;
    }

    public int getDeposit() {
        return deposit;
    }

    public int getMonthly() {
        return monthly;
    }

    public boolean isMaintenanceIncluded() {
        return maintenanceIncluded;
    }

    public String getContent() {
        return content;
    }

    public String getDate() {
        return date;
    }

    public List<String> getImagePaths() {
        return new ArrayList<>(imagePaths);
    }
}
