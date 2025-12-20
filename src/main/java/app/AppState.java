package app;

import model.User;
import repository.ReviewRepository;
import repository.UserRepository;
import repository.ZoneRepository;
import service.ReviewService;
import service.UserService;
import service.ZoneService;

import java.util.Optional;

public final class AppState {
    private static final UserRepository USER_REPO = new UserRepository();
    private static final ReviewRepository REVIEW_REPO = new ReviewRepository();
    private static final ZoneRepository ZONE_REPO = new ZoneRepository();

    private static final ZoneService ZONE_SERVICE = new ZoneService(ZONE_REPO, REVIEW_REPO);
    private static final UserService USER_SERVICE = new UserService(USER_REPO);
    private static final ReviewService REVIEW_SERVICE = new ReviewService(REVIEW_REPO, ZONE_SERVICE, USER_REPO);

    private static User currentUser;

    private AppState() {
    }

    public static UserService users() {
        return USER_SERVICE;
    }

    public static ZoneService zones() {
        return ZONE_SERVICE;
    }

    public static ReviewService reviews() {
        return REVIEW_SERVICE;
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
