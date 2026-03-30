package com.fooddelivery.repository;

import com.fooddelivery.model.Restaurant;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Handles all persistence operations for Restaurant objects.
 * Reads from and writes to data/restaurants.json.
 */
public class RestaurantRepository {

    private static final String FILE_PATH = "data/restaurants.json";
    private static final Type  TYPE       = new TypeToken<List<Restaurant>>(){}.getType();

    // ── Read all ──────────────────────────────────────────────────────────────

    public List<Restaurant> findAll() {
        return JsonFileUtil.readList(FILE_PATH, TYPE);
    }

    // ── Find by ID ────────────────────────────────────────────────────────────

    public Optional<Restaurant> findById(String id) {
        return findAll().stream()
                .filter(r -> r.getId().equals(id))
                .findFirst();
    }

    // ── Find all restaurants owned by a specific user ─────────────────────────

    public List<Restaurant> findByOwnerId(String ownerId) {
        return findAll().stream()
                .filter(r -> r.getOwnerId().equals(ownerId))
                .collect(Collectors.toList());
    }

    // ── Find restaurants by area (for user's delivery address) ────────────────

    public List<Restaurant> findByArea(String area) {
        return findAll().stream()
                .filter(r -> r.getArea().equalsIgnoreCase(area))
                .collect(Collectors.toList());
    }

    // ── Find only open restaurants ────────────────────────────────────────────

    public List<Restaurant> findAllOpen() {
        return findAll().stream()
                .filter(Restaurant::isOpen)
                .collect(Collectors.toList());
    }

    // ── Save ──────────────────────────────────────────────────────────────────

    public void save(Restaurant restaurant) {
        List<Restaurant> restaurants = findAll();
        restaurants.add(restaurant);
        JsonFileUtil.writeList(FILE_PATH, restaurants);
    }

    // ── Update ────────────────────────────────────────────────────────────────

    public void update(Restaurant updated) {
        List<Restaurant> restaurants = findAll();
        for (int i = 0; i < restaurants.size(); i++) {
            if (restaurants.get(i).getId().equals(updated.getId())) {
                restaurants.set(i, updated);
                break;
            }
        }
        JsonFileUtil.writeList(FILE_PATH, restaurants);
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    public void delete(String id) {
        List<Restaurant> restaurants = findAll();
        restaurants.removeIf(r -> r.getId().equals(id));
        JsonFileUtil.writeList(FILE_PATH, restaurants);
    }
}