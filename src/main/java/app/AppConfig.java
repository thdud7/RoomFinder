package app;

import model.User;
import repository.ReviewRepository;
import repository.UserRepository;
import repository.ZoneRepository;
import service.ReviewService;
import service.UserService;
import service.ZoneService;

import java.util.Optional;

public final class AppConfig {

    private static User currentUser;

    private AppConfig() {
    }

    public static UserService users() {
        return new UserService(new UserRepository());
    }

    public static ZoneService zones() {
        return new ZoneService(new ZoneRepository(), new ReviewRepository());
    }

    public static ReviewService reviews() {
        return new ReviewService(new ReviewRepository(), new ZoneService(new ZoneRepository(), new ReviewRepository()), new UserRepository());
    }

    public static Optional<User> currentUser() {
        return Optional.ofNullable(currentUser);
    }

    public static void signIn(User user) {
        currentUser = user;
    }

    public static void signOut() {
        currentUser = null;
    }
}
