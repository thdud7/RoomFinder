package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import model.User;

import java.util.List;
import java.util.Optional;

public class UserRepository extends JsonFileRepository<User> {

    public UserRepository() {
        super("users.json", new TypeReference<>() {});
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
}
