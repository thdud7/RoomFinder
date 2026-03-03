package repository;

import model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class UserRepository extends JsonFileRepository<User> {

    public UserRepository() {
        super("users.json");
    }

    public List<User> findAll() {
        return readAll();
    }

    public Optional<User> findById(String userId) {
        return readAll().stream()
                .filter(user -> user.getId().equals(userId))
                .findFirst();
    }

    public synchronized User save(User user) {
        List<User> users = readAll();
        users.removeIf(existing -> existing.getId().equals(user.getId()));
        users.add(user);
        writeAll(users);
        return user;
    }

    @Override
    protected User fromJson(Map<String, Object> json) {
        User user = new User();
        user.setId((String) json.getOrDefault("id", ""));
        user.setNickname((String) json.getOrDefault("nickname", ""));
        user.setPassword((String) json.getOrDefault("password", null));
        user.setCreatedAt((String) json.getOrDefault("createdAt", ""));
        return user;
    }

    @Override
    protected Map<String, Object> toJson(User user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("nickname", user.getNickname());
        map.put("password", user.getPassword());
        map.put("createdAt", user.getCreatedAt());
        return map;
    }
}
