package com.fooddelivery.model;

import java.util.UUID;

/**
 * Represents a discount coupon that can be applied to an order.
 * Supports both flat-amount and percentage-based discounts.
 */
public class Coupon {

    public enum DiscountType {
        FLAT,       // e.g. ৳50 off
        PERCENTAGE  // e.g. 10% off
    }

    private String id;
    private String code;             // e.g. "SAVE50"
    private DiscountType discountType;
    private double discountValue;    // 50 for flat ৳50, or 10 for 10%
    private double minimumOrderValue; // Order must be at least this to apply
    private String expiryDate;       // "yyyy-MM-dd" format
    private boolean active;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Coupon() {
        // Required by Gson
    }

    public Coupon(String code, DiscountType discountType, double discountValue,
                  double minimumOrderValue, String expiryDate) {
        this.id                = UUID.randomUUID().toString();
        this.code              = code.toUpperCase();  // Codes always uppercase
        this.discountType      = discountType;
        this.discountValue     = discountValue;
        this.minimumOrderValue = minimumOrderValue;
        this.expiryDate        = expiryDate;
        this.active            = true;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getId()                  { return id; }
    public String getCode()                { return code; }
    public DiscountType getDiscountType()  { return discountType; }
    public double getDiscountValue()       { return discountValue; }
    public double getMinimumOrderValue()   { return minimumOrderValue; }
    public String getExpiryDate()          { return expiryDate; }
    public boolean isActive()              { return active; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setActive(boolean active) { this.active = active; }

    // ── Utility ───────────────────────────────────────────────────────────────

    /**
     * Calculates the actual discount amount for a given order subtotal.
     */
    public double calculateDiscount(double orderSubtotal) {
        if (discountType == DiscountType.FLAT) {
            return discountValue;
        } else {
            return orderSubtotal * (discountValue / 100.0);
        }
    }

    @Override
    public String toString() {
        return "Coupon{code='" + code + "', type=" + discountType
                + ", value=" + discountValue + "}";
    }
}