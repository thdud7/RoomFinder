package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an individual review for a zone.
 */
public class Review {
    private int id;
    private int zoneId;
    private String userId;
    private String nickname;
    private String title;
    private int rating;
    private int deposit;
    private int monthly;
    private boolean maintenanceIncluded;
    private String content;
    private String date;
    private List<String> imagePaths = new ArrayList<>();

    public Review() {
    }

    public Review(int id,
                  int zoneId,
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
        this.id = id;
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

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getZoneId() {
        return zoneId;
    }

    public void setZoneId(int zoneId) {
        this.zoneId = zoneId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public int getDeposit() {
        return deposit;
    }

    public void setDeposit(int deposit) {
        this.deposit = deposit;
    }

    public int getMonthly() {
        return monthly;
    }

    public void setMonthly(int monthly) {
        this.monthly = monthly;
    }

    public boolean isMaintenanceIncluded() {
        return maintenanceIncluded;
    }

    public void setMaintenanceIncluded(boolean maintenanceIncluded) {
        this.maintenanceIncluded = maintenanceIncluded;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public List<String> getImagePaths() {
        return imagePaths;
    }

    public void setImagePaths(List<String> imagePaths) {
        this.imagePaths = imagePaths == null ? new ArrayList<>() : new ArrayList<>(imagePaths);
    }
}
