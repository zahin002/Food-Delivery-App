package com.fooddelivery.model;

/**
 * Represents the lifecycle stages of an order.
 * Each order moves through these states in sequence.
 */
public enum OrderStatus {
    PENDING,        // Order placed, waiting for restaurant to confirm
    CONFIRMED,      // Restaurant accepted the order
    PREPARING,      // Food is being prepared
    OUT_FOR_DELIVERY, // Rider has picked up the food
    DELIVERED       // Order completed
}