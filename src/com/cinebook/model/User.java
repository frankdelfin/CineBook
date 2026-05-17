package com.cinebook.model;


public abstract class User {

    private int userId;
    private String name;
    private String username;
    private String password;
    private String role;

    // Constructor
    public User(int userId, String name, String username, String password, String role) {
        this.userId   = userId;
        this.name     = name;
        this.username = username;
        this.password = password;
        this.role     = role;
    }

    // Abstract method — each subclass must implement this
    public abstract String getDashboardTitle();

    // Getters
    public int getUserId()       { return userId; }
    public String getName()      { return name; }
    public String getUsername()  { return username; }
    public String getPassword()  { return password; }
    public String getRole()      { return role; }

    // Setters
    public void setUserId(int userId)       { this.userId = userId; }
    public void setName(String name)        { this.name = name; }
    public void setUsername(String username){ this.username = username; }
    public void setPassword(String password){ this.password = password; }
    public void setRole(String role)        { this.role = role; }

    @Override
    public String toString() {
        return "User{id=" + userId + ", name=" + name + ", role=" + role + "}";
    }
}