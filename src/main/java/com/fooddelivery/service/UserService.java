package com.fooddelivery.service;

import com.fooddelivery.model.User;
import com.fooddelivery.model.UserRole;
import com.fooddelivery.repository.UserRepository;
import com.fooddelivery.util.PasswordUtil;
import com.fooddelivery.util.ValidationUtil;

import java.util.Optional;

/**
 * Handles all business logic related to users:
 * registration, login authentication, and profile updates.
 */
public class UserService {

    private final UserRepository userRepository;

    public UserService() {
        this.userRepository = new UserRepository();
    }

    // ── Registration ──────────────────────────────────────────────────────────

    /**
     * Registers a new user after validating all inputs.
     *
     * @return the created User on success
     * @throws IllegalArgumentException if any validation fails
     */
    public User register(String name, String email, String password,
                         String phone, String address, UserRole role) {

        // --- Validate inputs ---
        if (!ValidationUtil.isNotEmpty(name)) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        if (!ValidationUtil.isNotEmpty(phone)) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }

        // --- Check for duplicate email ---
        if (userRepository.emailExists(email)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        // --- Hash the password before storing ---
        String passwordHash = PasswordUtil.hash(password);

        // --- Create and save the user ---
        User user = new User(name, email, passwordHash, phone, address, role);
        userRepository.save(user);

        System.out.println("Registered new user: " + user);
        return user;
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    /**
     * Authenticates a user by email and password.
     *
     * @return the authenticated User
     * @throws IllegalArgumentException if credentials are wrong
     */
    public User login(String email, String password) {
        Optional<User> found = userRepository.findByEmail(email);

        // Use a generic error message — never tell the user which part was wrong
        if (found.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        User user = found.get();

        if (!PasswordUtil.verify(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        System.out.println("User logged in: " + user);
        return user;
    }

    // ── Profile update ────────────────────────────────────────────────────────

    public User updateProfile(String userId, String newName,
                              String newPhone, String newAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (ValidationUtil.isNotEmpty(newName))    user.setName(newName);
        if (ValidationUtil.isNotEmpty(newPhone))   user.setPhone(newPhone);
        if (ValidationUtil.isNotEmpty(newAddress)) user.setAddress(newAddress);

        userRepository.update(user);
        return user;
    }

    // ── Lookup ────────────────────────────────────────────────────────────────

    public User getUserById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }
}