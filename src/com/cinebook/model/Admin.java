package com.cinebook.model;

/**
 * Admin — Represents an admin user.
 *
 * OOP Concepts:
 * - Inheritance: extends User
 * - Method Overriding: overrides getDashboardTitle()
 */
public class Admin extends User {

    public Admin(int userId, String name, String username, String password) {
        super(userId, name, username, password, "ADMIN");
    }

    @Override
    public String getDashboardTitle() {
        return "Admin Dashboard — Welcome, " + getName();
    }
}