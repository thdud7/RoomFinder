package service;

import model.User;
import repository.UserRepository;

import java.util.Optional;

public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public Optional<User> authenticate(String userId, String password) {
        if (userId == null || password == null) {
            return Optional.empty();
        }
        String trimmedId = userId.trim();
        return userRepository.findById(trimmedId)
                .filter(user -> user.getPassword() != null && user.getPassword().equals(password));
    }

}
