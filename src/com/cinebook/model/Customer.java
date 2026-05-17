package com.cinebook.model;

/**
 * Customer — Represents a customer user.
 *
 * OOP Concepts:
 * - Inheritance: extends User
 * - Method Overriding: overrides getDashboardTitle()
 */
public class Customer extends User {

    public Customer(int userId, String name, String username, String password) {
        super(userId, name, username, password, "CUSTOMER");
    }

    @Override
    public String getDashboardTitle() {
        return "Welcome to CineBook, " + getName() + "!";
    }
}