package com.cinebook.session;

import com.cinebook.model.User;

/**
 * SessionManager — Tracks the currently logged-in user.
 *
 * OOP Concepts:
 * - Encapsulation: private static field with controlled access
 * - Single Responsibility: only manages session state
 */
public class SessionManager {

    private static User currentUser = null;

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.getRole().equals("ADMIN");
    }
}