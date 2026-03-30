package com.fooddelivery.model;

import java.util.UUID;

/**
 * Represents a user of the system.
 * A user can be either a CUSTOMER or a RESTAURANT_OWNER.
 * Encapsulation is maintained through private fields and public getters/setters.
 */
public class User {

    private String id;
    private String name;
    private String email;
    private String passwordHash;   // We never store plain-text passwords
    private String phone;
    private String address;        // Default delivery address
    private UserRole role;

    // ── Constructors ──────────────────────────────────────────────────────────

    public User() {
        // Required by Gson for JSON deserialization
    }

    public User(String name, String email, String passwordHash,
                String phone, String address, UserRole role) {
        this.id           = UUID.randomUUID().toString(); // Auto-generate unique ID
        this.name         = name;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.phone        = phone;
        this.address      = address;
        this.role         = role;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getId()           { return id; }
    public String getName()         { return name; }
    public String getEmail()        { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getPhone()        { return phone; }
    public String getAddress()      { return address; }
    public UserRole getRole()       { return role; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setName(String name)                 { this.name = name; }
    public void setEmail(String email)               { this.email = email; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setPhone(String phone)               { this.phone = phone; }
    public void setAddress(String address)           { this.address = address; }
    public void setRole(UserRole role)               { this.role = role; }

    // ── Utility ───────────────────────────────────────────────────────────────

    public boolean isOwner() {
        return this.role == UserRole.RESTAURANT_OWNER;
    }

    @Override
    public String toString() {
        return "User{id='" + id + "', name='" + name + "', role=" + role + "}";
    }
}