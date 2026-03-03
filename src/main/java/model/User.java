package model;

public class User {
    private String id;
    private String nickname;
    private String password;
    private String createdAt;

    public User() {
    }

    public User(String id, String nickname) {
        this(id, nickname, null);
    }

    public User(String id, String nickname, String password) {
        this(id, nickname, password, null);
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

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setPassword(String password) {
        this.password = password;
    }


}
