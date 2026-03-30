package com.fooddelivery.model;

import java.util.UUID;

/**
 * Represents a restaurant registered on the platform.
 * Owned by a RESTAURANT_OWNER user.
 */
public class Restaurant {

    private String id;
    private String ownerId;          // Links to the User who owns this restaurant
    private String name;
    private String area;             // Delivery area / neighbourhood
    private String cuisineType;      // e.g. "Italian", "Bengali", "Fast Food"
    private String phone;
    private double deliveryFee;
    private int estimatedDeliveryMinutes;
    private boolean isOpen;          // Owner can open/close manually
    private String openingTime;      // e.g. "09:00"
    private String closingTime;      // e.g. "23:00"
    private double minimumOrderAmount;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Restaurant() {
        // Required by Gson
    }

    public Restaurant(String ownerId, String name, String area,
                      String cuisineType, String phone,
                      double deliveryFee, int estimatedDeliveryMinutes,
                      String openingTime, String closingTime,
                      double minimumOrderAmount) {
        this.id                       = UUID.randomUUID().toString();
        this.ownerId                  = ownerId;
        this.name                     = name;
        this.area                     = area;
        this.cuisineType              = cuisineType;
        this.phone                    = phone;
        this.deliveryFee              = deliveryFee;
        this.estimatedDeliveryMinutes = estimatedDeliveryMinutes;
        this.isOpen                   = false;  // Closed by default until owner opens
        this.openingTime              = openingTime;
        this.closingTime              = closingTime;
        this.minimumOrderAmount       = minimumOrderAmount;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getId()                     { return id; }
    public String getOwnerId()                { return ownerId; }
    public String getName()                   { return name; }
    public String getArea()                   { return area; }
    public String getCuisineType()            { return cuisineType; }
    public String getPhone()                  { return phone; }
    public double getDeliveryFee()            { return deliveryFee; }
    public int getEstimatedDeliveryMinutes()  { return estimatedDeliveryMinutes; }
    public boolean isOpen()                   { return isOpen; }
    public String getOpeningTime()            { return openingTime; }
    public String getClosingTime()            { return closingTime; }
    public double getMinimumOrderAmount()     { return minimumOrderAmount; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setName(String name)                               { this.name = name; }
    public void setArea(String area)                               { this.area = area; }
    public void setCuisineType(String cuisineType)                 { this.cuisineType = cuisineType; }
    public void setPhone(String phone)                             { this.phone = phone; }
    public void setDeliveryFee(double deliveryFee)                 { this.deliveryFee = deliveryFee; }
    public void setEstimatedDeliveryMinutes(int minutes)           { this.estimatedDeliveryMinutes = minutes; }
    public void setOpen(boolean open)                              { this.isOpen = open; }
    public void setOpeningTime(String openingTime)                 { this.openingTime = openingTime; }
    public void setClosingTime(String closingTime)                 { this.closingTime = closingTime; }
    public void setMinimumOrderAmount(double minimumOrderAmount)   { this.minimumOrderAmount = minimumOrderAmount; }

    // ── Utility ───────────────────────────────────────────────────────────────

    /**
     * Toggles the restaurant's open/closed status.
     * Called by the restaurant owner from the dashboard.
     */
    public void toggleOpen() {
        this.isOpen = !this.isOpen;
    }

    @Override
    public String toString() {
        return "Restaurant{name='" + name + "', area='" + area
                + "', open=" + isOpen + "}";
    }
}