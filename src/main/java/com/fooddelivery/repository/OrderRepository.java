package com.fooddelivery.repository;

import com.fooddelivery.model.Order;
import com.fooddelivery.model.OrderStatus;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Handles all persistence operations for Order objects.
 * Reads from and writes to data/orders.json.
 */
public class OrderRepository {

    private static final String FILE_PATH = "data/orders.json";
    private static final Type  TYPE       = new TypeToken<List<Order>>(){}.getType();

    // ── Read all ──────────────────────────────────────────────────────────────

    public List<Order> findAll() {
        return JsonFileUtil.readList(FILE_PATH, TYPE);
    }

    // ── Find by ID ────────────────────────────────────────────────────────────

    public Optional<Order> findById(String id) {
        return findAll().stream()
                .filter(o -> o.getId().equals(id))
                .findFirst();
    }

    // ── Find all orders placed by a customer ──────────────────────────────────

    public List<Order> findByUserId(String userId) {
        return findAll().stream()
                .filter(o -> o.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    // ── Find all orders received by a restaurant ──────────────────────────────

    public List<Order> findByRestaurantId(String restaurantId) {
        return findAll().stream()
                .filter(o -> o.getRestaurantId().equals(restaurantId))
                .collect(Collectors.toList());
    }

    // ── Find active (non-delivered) orders for a restaurant ───────────────────

    public List<Order> findActiveByRestaurantId(String restaurantId) {
        return findAll().stream()
                .filter(o -> o.getRestaurantId().equals(restaurantId)
                        && o.getStatus() != OrderStatus.DELIVERED)
                .collect(Collectors.toList());
    }

    // ── Save ──────────────────────────────────────────────────────────────────

    public void save(Order order) {
        List<Order> orders = findAll();
        orders.add(order);
        JsonFileUtil.writeList(FILE_PATH, orders);
    }

    // ── Update (used when advancing order status) ─────────────────────────────

    public void update(Order updated) {
        List<Order> orders = findAll();
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId().equals(updated.getId())) {
                orders.set(i, updated);
                break;
            }
        }
        JsonFileUtil.writeList(FILE_PATH, orders);
    }
}