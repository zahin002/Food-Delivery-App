package com.fooddelivery.service;

import com.fooddelivery.model.MenuItem;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.repository.MenuRepository;
import com.fooddelivery.repository.RestaurantRepository;
import com.fooddelivery.util.ValidationUtil;

import java.util.List;

/**
 * Handles all business logic for restaurant management:
 * registering restaurants, managing menus, and toggling open/close status.
 */
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final MenuRepository       menuRepository;

    public RestaurantService() {
        this.restaurantRepository = new RestaurantRepository();
        this.menuRepository       = new MenuRepository();
    }

    // ── Restaurant registration ───────────────────────────────────────────────

    public Restaurant registerRestaurant(String ownerId, String name, String area,
                                         String cuisineType, String phone,
                                         double deliveryFee, int estimatedMinutes,
                                         String openingTime, String closingTime,
                                         double minimumOrderAmount) {

        if (!ValidationUtil.isNotEmpty(name))
            throw new IllegalArgumentException("Restaurant name cannot be empty.");
        if (!ValidationUtil.isNotEmpty(area))
            throw new IllegalArgumentException("Delivery area cannot be empty.");
        if (deliveryFee < 0)
            throw new IllegalArgumentException("Delivery fee cannot be negative.");

        Restaurant restaurant = new Restaurant(
                ownerId, name, area, cuisineType, phone,
                deliveryFee, estimatedMinutes,
                openingTime, closingTime, minimumOrderAmount
        );

        restaurantRepository.save(restaurant);
        return restaurant;
    }

    // ── Open / close toggle ───────────────────────────────────────────────────

    /**
     * Toggles a restaurant between open and closed.
     * Only the restaurant's owner can do this — caller must verify ownership first.
     */
    public Restaurant toggleOpenStatus(String restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found."));

        restaurant.toggleOpen();   // Delegates to model method
        restaurantRepository.update(restaurant);
        return restaurant;
    }

    // ── Menu item management ──────────────────────────────────────────────────

    public MenuItem addMenuItem(String restaurantId, String name, String description,
                                double price, int quantity,
                                String category, List<String> addOns) {

        if (!ValidationUtil.isNotEmpty(name))
            throw new IllegalArgumentException("Item name cannot be empty.");
        if (!ValidationUtil.isValidPrice(price))
            throw new IllegalArgumentException("Price must be greater than zero.");
        if (quantity < 0)
            throw new IllegalArgumentException("Quantity cannot be negative.");

        MenuItem item = new MenuItem(restaurantId, name, description,
                price, quantity, category, addOns);
        menuRepository.save(item);
        return item;
    }

    public MenuItem updateMenuItem(String itemId, String name, String description,
                                   double price, int quantity, String category,
                                   List<String> addOns) {

        MenuItem item = menuRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found."));

        item.setName(name);
        item.setDescription(description);
        item.setPrice(price);
        item.setQuantityAvailable(quantity);
        item.setCategory(category);
        item.setAddOns(addOns);

        menuRepository.update(item);
        return item;
    }

    /**
     * Toggles a menu item between available and unavailable.
     * Used by the restaurant owner from their dashboard.
     */
    public MenuItem toggleItemAvailability(String itemId) {
        MenuItem item = menuRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found."));

        item.setAvailable(!item.isAvailable());
        menuRepository.update(item);
        return item;
    }

    public void deleteMenuItem(String itemId) {
        menuRepository.delete(itemId);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public List<Restaurant> getRestaurantsByOwner(String ownerId) {
        return restaurantRepository.findByOwnerId(ownerId);
    }

    public Restaurant getRestaurantById(String id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found."));
    }

    public List<MenuItem> getMenuForRestaurant(String restaurantId) {
        return menuRepository.findByRestaurantId(restaurantId);
    }

    public List<MenuItem> getAvailableMenuItems(String restaurantId) {
        return menuRepository.findAvailableByRestaurantId(restaurantId);
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }
}