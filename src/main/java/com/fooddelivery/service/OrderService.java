package com.fooddelivery.service;

import com.fooddelivery.model.*;
import com.fooddelivery.repository.MenuRepository;
import com.fooddelivery.repository.OrderRepository;

import java.util.List;

/**
 * Handles the complete order lifecycle:
 * placing orders, applying coupons, advancing status, and tracking.
 *
 * This is the most complex service — it coordinates between
 * MenuRepository, OrderRepository, and CouponService.
 */
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuRepository  menuRepository;
    private final CouponService   couponService;

    public OrderService() {
        this.orderRepository = new OrderRepository();
        this.menuRepository  = new MenuRepository();
        this.couponService   = new CouponService();
    }

    // ── Place order ───────────────────────────────────────────────────────────

    /**
     * Places a new order after validating cart, stock, and coupon.
     *
     * @param userId          the customer placing the order
     * @param restaurantId    the restaurant being ordered from
     * @param restaurantName  stored in the order for display
     * @param cartItems       the items in the customer's cart
     * @param couponCode      coupon to apply, or null if none
     * @param deliveryAddress the address to deliver to
     * @return the saved Order object
     */
    public Order placeOrder(String userId, String restaurantId,
                            String restaurantName, List<CartItem> cartItems,
                            String couponCode, String deliveryAddress) {

        // --- 1. Validate cart is not empty ---
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cannot place an empty order.");
        }

        // --- 2. Validate each item is still available and has enough stock ---
        for (CartItem cartItem : cartItems) {
            MenuItem item = menuRepository.findById(cartItem.getMenuItemId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Item '" + cartItem.getMenuItemName() + "' no longer exists."));

            if (!item.isAvailable()) {
                throw new IllegalArgumentException(
                        "'" + item.getName() + "' is no longer available.");
            }

            if (item.getQuantityAvailable() < cartItem.getQuantity()) {
                throw new IllegalArgumentException(
                        "Only " + item.getQuantityAvailable()
                                + " of '" + item.getName() + "' remaining.");
            }
        }

        // --- 3. Calculate subtotal ---
        double subtotal = cartItems.stream()
                .mapToDouble(CartItem::getSubtotal)
                .sum();

        // --- 4. Get delivery fee from restaurant ---
        // (Passed in from UI via RestaurantService — kept simple here)
        double deliveryFee = 0;  // Caller should pass this — simplified for now

        // --- 5. Validate and apply coupon if provided ---
        double discountAmount = 0;
        String appliedCoupon  = null;

        if (couponCode != null && !couponCode.trim().isEmpty()) {
            Coupon coupon    = couponService.validateCoupon(couponCode, subtotal);
            discountAmount   = couponService.calculateDiscount(coupon, subtotal);
            appliedCoupon    = couponCode.toUpperCase();
        }

        // --- 6. Create the order ---
        Order order = new Order(
                userId, restaurantId, restaurantName,
                cartItems, subtotal, deliveryFee,
                discountAmount, appliedCoupon, deliveryAddress
        );

        // --- 7. Decrement stock for each ordered item ---
        for (CartItem cartItem : cartItems) {
            menuRepository.findById(cartItem.getMenuItemId()).ifPresent(item -> {
                for (int i = 0; i < cartItem.getQuantity(); i++) {
                    item.decrementQuantity();   // Delegates to model method
                }
                menuRepository.update(item);
            });
        }

        // --- 8. Save the order ---
        orderRepository.save(order);

        System.out.println("Order placed: " + order);
        return order;
    }

    // ── Advance order status ──────────────────────────────────────────────────

    /**
     * Moves an order to its next status in the lifecycle.
     * Called by the restaurant owner from their dashboard.
     */
    public Order advanceOrderStatus(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Order is already delivered.");
        }

        order.advanceStatus();     // Delegates to the model's own method
        orderRepository.update(order);

        System.out.println("Order " + orderId + " advanced to: " + order.getStatus());
        return order;
    }

    // ── Tracking ──────────────────────────────────────────────────────────────

    public Order getOrderById(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
    }

    public List<Order> getOrdersByUser(String userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<Order> getOrdersByRestaurant(String restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }

    public List<Order> getActiveOrdersByRestaurant(String restaurantId) {
        return orderRepository.findActiveByRestaurantId(restaurantId);
    }
}