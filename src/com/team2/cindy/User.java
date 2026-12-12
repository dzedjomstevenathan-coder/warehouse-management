// Author: Cindy Ebangha (Team 2) | Part: models
package com.team2.cindy;

/** A person who can log in. The role decides what they are allowed to do. */
public class User {
    public static final String ADMIN = "ADMIN";
    public static final String STAFF = "STAFF";

    private int id;
    private String username;
    private String passwordHash; // never the real password
    private String fullName;
    private String phone;
    private String role;         // ADMIN or STAFF

    public User(int id, String username, String passwordHash, String fullName, String phone, String role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }

    public void setId(int id) { this.id = id; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setRole(String role) { this.role = role; }

    public boolean isAdmin() { return ADMIN.equals(role); }
}
