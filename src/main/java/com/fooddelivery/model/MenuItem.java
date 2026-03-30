package com.fooddelivery.model;

import java.util.List;
import java.util.UUID;

/**
 * Represents a single item on a restaurant's menu.
 * Includes quantity tracking, availability toggle, and customization options.
 */
public class MenuItem {

    private String id;
    private String restaurantId;    // Which restaurant this item belongs to
    private String name;
    private String description;
    private double price;
    private int quantityAvailable;  // Stock tracking
    private boolean available;      // Owner can toggle this on/off
    private String category;        // e.g. "Burger", "Drinks", "Dessert"
    private List<String> addOns;    // e.g. ["Extra cheese", "No onion"]

    // ── Constructors ──────────────────────────────────────────────────────────

    public MenuItem() {
        // Required by Gson
    }

    public MenuItem(String restaurantId, String name, String description,
                    double price, int quantityAvailable,
                    String category, List<String> addOns) {
        this.id                = UUID.randomUUID().toString();
        this.restaurantId      = restaurantId;
        this.name              = name;
        this.description       = description;
        this.price             = price;
        this.quantityAvailable = quantityAvailable;
        this.available         = true;   // Available by default when created
        this.category          = category;
        this.addOns            = addOns;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getId()               { return id; }
    public String getRestaurantId()     { return restaurantId; }
    public String getName()             { return name; }
    public String getDescription()      { return description; }
    public double getPrice()            { return price; }
    public int getQuantityAvailable()   { return quantityAvailable; }
    public boolean isAvailable()        { return available; }
    public String getCategory()         { return category; }
    public List<String> getAddOns()     { return addOns; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setName(String name)                       { this.name = name; }
    public void setDescription(String description)         { this.description = description; }
    public void setPrice(double price)                     { this.price = price; }
    public void setQuantityAvailable(int qty)              { this.quantityAvailable = qty; }
    public void setAvailable(boolean available)            { this.available = available; }
    public void setCategory(String category)               { this.category = category; }
    public void setAddOns(List<String> addOns)             { this.addOns = addOns; }

    // ── Utility ───────────────────────────────────────────────────────────────

    /**
     * Reduces stock by 1 when an item is ordered.
     * If stock hits 0, item is automatically marked unavailable.
     */
    public void decrementQuantity() {
        if (this.quantityAvailable > 0) {
            this.quantityAvailable--;
        }
        if (this.quantityAvailable == 0) {
            this.available = false;
        }
    }

    @Override
    public String toString() {
        return "MenuItem{name='" + name + "', price=" + price + ", available=" + available + "}";
    }
}