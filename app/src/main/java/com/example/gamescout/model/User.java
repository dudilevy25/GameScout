package com.example.gamescout.model;

/**
 * Model class representing a User in the GameScout application.
 */
public class User {
    private String uid;
    private String username;
    private String email;
    private long createdAt;

    /**
     * Empty constructor required for Firestore serialization.
     */
    public User() {
    }

    /**
     * Full constructor for creating a User instance.
     *
     * @param uid       The unique identifier for the user.
     * @param username  The display name of the user.
     * @param email     The email address of the user.
     * @param createdAt The timestamp when the user account was created.
     */
    public User(String uid, String username, String email, long createdAt) {
        this.uid = uid;
        this.username = username;
        this.email = email;
        this.createdAt = createdAt;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
