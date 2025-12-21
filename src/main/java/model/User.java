package model;

public class User {
    private String id;
    private String nickname;
    private String password;

    public User() {
    }

    public User(String id, String nickname) {
        this(id, nickname, null);
    }

    public User(String id, String nickname, String password) {
        this.id = id;
        this.nickname = nickname;
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

    public String getPassword() {
        return password;
    }


//    @Override
//    public String toString() {
//        return nickname + " (" + id + ")";
//    }
}
