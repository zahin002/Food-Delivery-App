package com.fooddelivery.service;

import com.fooddelivery.model.MenuItem;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.repository.MenuRepository;
import com.fooddelivery.repository.RestaurantRepository;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles all search, filter, and sort operations.
 * Entirely read-only — never modifies any data.
 */
public class SearchService {

    private final RestaurantRepository restaurantRepository;
    private final MenuRepository       menuRepository;

    public SearchService() {
        this.restaurantRepository = new RestaurantRepository();
        this.menuRepository       = new MenuRepository();
    }

    // ── Restaurant search ─────────────────────────────────────────────────────

    /**
     * Returns restaurants matching the search keyword in name or cuisine type.
     * Case-insensitive. Empty query returns all open restaurants.
     */
    public List<Restaurant> searchRestaurants(String keyword) {
        List<Restaurant> all = restaurantRepository.findAll();

        if (keyword == null || keyword.trim().isEmpty()) {
            return all.stream()
                    .filter(Restaurant::isOpen)
                    .collect(Collectors.toList());
        }

        String lower = keyword.toLowerCase().trim();
        return all.stream()
                .filter(r -> r.getName().toLowerCase().contains(lower)
                        || r.getCuisineType().toLowerCase().contains(lower)
                        || r.getArea().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    /**
     * Returns restaurants in a specific delivery area.
     */
    public List<Restaurant> searchByArea(String area) {
        return restaurantRepository.findByArea(area);
    }

    // ── Sort restaurants ──────────────────────────────────────────────────────

    public enum SortOption {
        NAME,             // A → Z
        DELIVERY_FEE,     // Cheapest first
        DELIVERY_TIME     // Fastest first
    }

    /**
     * Sorts a list of restaurants by the chosen option.
     * Operates on an existing list so it can be chained with search.
     */
    public List<Restaurant> sortRestaurants(List<Restaurant> restaurants,
                                            SortOption sortBy) {
        Comparator<Restaurant> comparator = switch (sortBy) {
            case NAME          -> Comparator.comparing(Restaurant::getName);
            case DELIVERY_FEE  -> Comparator.comparingDouble(Restaurant::getDeliveryFee);
            case DELIVERY_TIME -> Comparator.comparingInt(Restaurant::getEstimatedDeliveryMinutes);
        };

        return restaurants.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    // ── Menu search ───────────────────────────────────────────────────────────

    /**
     * Searches menu items within a restaurant by name or category.
     */
    public List<MenuItem> searchMenuItems(String restaurantId, String keyword) {
        List<MenuItem> items = menuRepository.findAvailableByRestaurantId(restaurantId);

        if (keyword == null || keyword.trim().isEmpty()) {
            return items;
        }

        String lower = keyword.toLowerCase().trim();
        return items.stream()
                .filter(m -> m.getName().toLowerCase().contains(lower)
                        || m.getCategory().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    /**
     * Filters menu items by price range.
     */
    public List<MenuItem> filterMenuByPrice(String restaurantId,
                                            double minPrice, double maxPrice) {
        return menuRepository.findAvailableByRestaurantId(restaurantId).stream()
                .filter(m -> m.getPrice() >= minPrice && m.getPrice() <= maxPrice)
                .sorted(Comparator.comparingDouble(MenuItem::getPrice))
                .collect(Collectors.toList());
    }
}