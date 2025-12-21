package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import model.User;

import java.util.List;
import java.util.Optional;

public class UserRepository extends JsonFileRepository<User> {

    public UserRepository() {
        super("users.json", new TypeReference<>() {});
    }

    public Optional<User> findById(String userId) {
        return readAll().stream()
                .filter(user -> user.getId().equals(userId))
                .findFirst();
    }
}
