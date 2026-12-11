package com.pms.util;

import com.pms.model.User;

/** Sesi aplikasi desktop, juga dibaca oleh worker JDBC. */
public final class SessionManager {
    private static volatile User currentUser;

    private SessionManager() {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void start(User user) {
        currentUser = user;
    }

    public static void clear() {
        currentUser = null;
    }
}
