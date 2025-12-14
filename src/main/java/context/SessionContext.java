package context;

import model.User;

import java.util.Optional;

/**
 * Simple in-memory session holder for the currently authenticated user.
 */
public final class SessionContext {
    private static User currentUser;

    private SessionContext() {
    }

    public static Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static void clear() {
        currentUser = null;
    }
}
