package com.fooddelivery.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * Represents a customer's placed order.
 * Contains a snapshot of all cart items, pricing, and the order lifecycle status.
 */
public class Order {

    private String id;
    private String userId;           // Who placed the order
    private String restaurantId;     // Which restaurant
    private String restaurantName;   // Stored for display
    private List<CartItem> items;    // Snapshot of cart at time of order
    private double subtotal;         // Sum of all CartItem subtotals
    private double deliveryFee;
    private double discountAmount;   // From coupon, 0 if none applied
    private double totalAmount;      // Final amount customer pays
    private String couponCode;       // The coupon applied, null if none
    private String deliveryAddress;
    private OrderStatus status;
    private String placedAt;         // Timestamp string

    // ── Constructors ──────────────────────────────────────────────────────────

    public Order() {
        // Required by Gson
    }

    public Order(String userId, String restaurantId, String restaurantName,
                 List<CartItem> items, double subtotal, double deliveryFee,
                 double discountAmount, String couponCode, String deliveryAddress) {
        this.id              = UUID.randomUUID().toString();
        this.userId          = userId;
        this.restaurantId    = restaurantId;
        this.restaurantName  = restaurantName;
        this.items           = items;
        this.subtotal        = subtotal;
        this.deliveryFee     = deliveryFee;
        this.discountAmount  = discountAmount;
        this.totalAmount     = subtotal + deliveryFee - discountAmount;
        this.couponCode      = couponCode;
        this.deliveryAddress = deliveryAddress;
        this.status          = OrderStatus.PENDING;  // Always starts as PENDING
        this.placedAt        = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getId()               { return id; }
    public String getUserId()           { return userId; }
    public String getRestaurantId()     { return restaurantId; }
    public String getRestaurantName()   { return restaurantName; }
    public List<CartItem> getItems()    { return items; }
    public double getSubtotal()         { return subtotal; }
    public double getDeliveryFee()      { return deliveryFee; }
    public double getDiscountAmount()   { return discountAmount; }
    public double getTotalAmount()      { return totalAmount; }
    public String getCouponCode()       { return couponCode; }
    public String getDeliveryAddress()  { return deliveryAddress; }
    public OrderStatus getStatus()      { return status; }
    public String getPlacedAt()         { return placedAt; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setStatus(OrderStatus status) { this.status = status; }

    // ── Utility ───────────────────────────────────────────────────────────────

    /**
     * Advances the order to the next logical status in the lifecycle.
     * Called by the restaurant owner or delivery system.
     */
    public void advanceStatus() {
        switch (this.status) {
            case PENDING            -> this.status = OrderStatus.CONFIRMED;
            case CONFIRMED          -> this.status = OrderStatus.PREPARING;
            case PREPARING          -> this.status = OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY   -> this.status = OrderStatus.DELIVERED;
            case DELIVERED          -> { /* Already final, do nothing */ }
        }
    }

    @Override
    public String toString() {
        return "Order{id='" + id + "', restaurant='" + restaurantName
                + "', total=" + totalAmount + ", status=" + status + "}";
    }
}