package model;

public class Zone {
    private int id;
    private String name;
    private String description;
    private double averageRating;
    private int reviewCount;

    public Zone() {
    }

    public Zone(int id, String name, double averageRating, int reviewCount) {
        this.id = id;
        this.name = name;
        this.averageRating = averageRating;
        this.reviewCount = reviewCount;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }


    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }
}
