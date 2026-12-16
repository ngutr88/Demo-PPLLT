package com.aopdemo.sales.security;

public final class UserContext {

    public static final String SESSION_ATTR = "CURRENT_USER";
    private static final ThreadLocal<UserSession> HOLDER = new ThreadLocal<>();

    private UserContext() {}

    public static void setCurrentUser(UserSession user) {
        HOLDER.set(user);
    }

    public static UserSession getCurrentUser() {
        return HOLDER.get();
    }

    public static String getCurrentUsername() {
        UserSession u = HOLDER.get();
        return u != null ? u.getUsername() : "ANONYMOUS";
    }

    public static String getCurrentRoleName() {
        UserSession u = HOLDER.get();
        return u != null ? u.getRole().name() : "GUEST";
    }

    public static void clear() {
        HOLDER.remove();
    }
}
