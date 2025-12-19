package service;

import model.User;
import repository.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(String userId) {
        return userRepository.findById(userId);
    }

    public User createUser(String nickname) {
        return createUser(nickname, null);
    }

    public User createUser(String nickname, String password) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("Nickname is required.");
        }

        String trimmed = nickname.trim();
        String newId = generateUniqueUserId();
        User newUser = new User(newId, trimmed, password, LocalDate.now().toString());
        return userRepository.save(newUser);
    }

    public Optional<User> authenticate(String userId, String password) {
        if (userId == null || password == null) {
            return Optional.empty();
        }
        String trimmedId = userId.trim();
        return userRepository.findById(trimmedId)
                .filter(user -> user.getPassword() != null && user.getPassword().equals(password));
    }

    private String generateUniqueUserId() {
        for (int attempt = 0; attempt < 10_000; attempt++) {
            int candidate = ThreadLocalRandom.current().nextInt(1000, 10_000);
            String candidateId = String.valueOf(candidate);
            if (userRepository.findById(candidateId).isEmpty()) {
                return candidateId;
            }
        }
        throw new IllegalStateException("Unable to generate a user ID. Check the data files.");
    }
}
