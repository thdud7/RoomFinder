package model;

/**
 * Represents a user who can author reviews.
 */
public class User {
    private String id;
    private String nickname;
    private String password;
    private String createdAt;

    public User() {
    }

    public User(String id, String nickname, String createdAt) {
        this(id, nickname, null, createdAt);
    }

    public User(String id, String nickname, String password, String createdAt) {
        this.id = id;
        this.nickname = nickname;
        this.password = password;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return nickname + " (" + id + ")";
    }
}
