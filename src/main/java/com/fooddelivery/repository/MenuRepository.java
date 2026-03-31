package com.fooddelivery.repository;

import com.fooddelivery.model.MenuItem;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Handles all persistence operations for MenuItem objects.
 * All menu items for all restaurants are stored together in data/menus.json
 * and filtered by restaurantId at query time.
 */
public class MenuRepository {

    private static final String FILE_PATH = "data/menus.json";
    private static final Type  TYPE       = new TypeToken<List<MenuItem>>(){}.getType();

    // ── Read all ──────────────────────────────────────────────────────────────

    public List<MenuItem> findAll() {
        return JsonFileUtil.readList(FILE_PATH, TYPE);
    }

    // ── Find by ID ────────────────────────────────────────────────────────────

    public Optional<MenuItem> findById(String id) {
        return findAll().stream()
                .filter(m -> m.getId().equals(id))
                .findFirst();
    }

    // ── Find all items for a given restaurant ─────────────────────────────────

    public List<MenuItem> findByRestaurantId(String restaurantId) {
        return findAll().stream()
                .filter(m -> m.getRestaurantId().equals(restaurantId))
                .collect(Collectors.toList());
    }

    // ── Find only available items for a restaurant ────────────────────────────

    public List<MenuItem> findAvailableByRestaurantId(String restaurantId) {
        return findAll().stream()
                .filter(m -> m.getRestaurantId().equals(restaurantId)
                        && m.isAvailable())
                .collect(Collectors.toList());
    }

    // ── Find by category ──────────────────────────────────────────────────────

    public List<MenuItem> findByCategory(String restaurantId, String category) {
        return findAll().stream()
                .filter(m -> m.getRestaurantId().equals(restaurantId)
                        && m.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    // ── Save ──────────────────────────────────────────────────────────────────

    public void save(MenuItem item) {
        List<MenuItem> items = findAll();
        items.add(item);
        JsonFileUtil.writeList(FILE_PATH, items);
    }

    // ── Update ────────────────────────────────────────────────────────────────

    public void update(MenuItem updated) {
        List<MenuItem> items = findAll();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(updated.getId())) {
                items.set(i, updated);
                break;
            }
        }
        JsonFileUtil.writeList(FILE_PATH, items);
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    public void delete(String id) {
        List<MenuItem> items = findAll();
        items.removeIf(m -> m.getId().equals(id));
        JsonFileUtil.writeList(FILE_PATH, items);
    }

    // ── Delete all items for a restaurant (when restaurant is deleted) ─────────

    public void deleteAllByRestaurantId(String restaurantId) {
        List<MenuItem> items = findAll();
        items.removeIf(m -> m.getRestaurantId().equals(restaurantId));
        JsonFileUtil.writeList(FILE_PATH, items);
    }
}