package com.fooddelivery.repository;

import com.fooddelivery.model.User;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;

/**
 * Handles all persistence operations for User objects.
 * Reads from and writes to data/users.json.
 */
public class UserRepository {

    private static final String FILE_PATH = "data/users.json";
    private static final Type  TYPE       = new TypeToken<List<User>>(){}.getType();

    // ── Read all ──────────────────────────────────────────────────────────────

    public List<User> findAll() {
        return JsonFileUtil.readList(FILE_PATH, TYPE);
    }

    // ── Find by ID ────────────────────────────────────────────────────────────

    public Optional<User> findById(String id) {
        return findAll().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst();
    }

    // ── Find by email (for login) ─────────────────────────────────────────────

    public Optional<User> findByEmail(String email) {
        return findAll().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    // ── Save (insert new user) ────────────────────────────────────────────────

    public void save(User user) {
        List<User> users = findAll();
        users.add(user);
        JsonFileUtil.writeList(FILE_PATH, users);
    }

    // ── Update (replace existing user by ID) ──────────────────────────────────

    public void update(User updatedUser) {
        List<User> users = findAll();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(updatedUser.getId())) {
                users.set(i, updatedUser);  // Replace in-place
                break;
            }
        }
        JsonFileUtil.writeList(FILE_PATH, users);
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    public void delete(String id) {
        List<User> users = findAll();
        users.removeIf(u -> u.getId().equals(id));
        JsonFileUtil.writeList(FILE_PATH, users);
    }

    // ── Check email already taken ─────────────────────────────────────────────

    public boolean emailExists(String email) {
        return findByEmail(email).isPresent();
    }
}