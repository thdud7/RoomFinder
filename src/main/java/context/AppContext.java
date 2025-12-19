package context;

import repository.ReviewRepository;
import repository.UserRepository;
import repository.ZoneRepository;
import service.ReviewService;
import service.UserService;
import service.ZoneService;

/**
 * Simple application context that wires repositories and services together
 * so Swing screens can reuse them easily.
 */
public final class AppContext {
    private static final UserRepository USER_REPOSITORY = new UserRepository();
    private static final ReviewRepository REVIEW_REPOSITORY = new ReviewRepository();
    private static final ZoneRepository ZONE_REPOSITORY = new ZoneRepository();

    private static final ZoneService ZONE_SERVICE = new ZoneService(ZONE_REPOSITORY, REVIEW_REPOSITORY);
    private static final UserService USER_SERVICE = new UserService(USER_REPOSITORY);
    private static final ReviewService REVIEW_SERVICE =
            new ReviewService(REVIEW_REPOSITORY, ZONE_SERVICE, USER_REPOSITORY);

    private AppContext() {
    }

    public static UserService userService() {
        return USER_SERVICE;
    }

    public static ZoneService zoneService() {
        return ZONE_SERVICE;
    }

    public static ReviewService reviewService() {
        return REVIEW_SERVICE;
    }
}
