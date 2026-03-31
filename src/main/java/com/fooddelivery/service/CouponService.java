package com.fooddelivery.service;

import com.fooddelivery.model.Coupon;
import com.fooddelivery.repository.CouponRepository;

import java.time.LocalDate;

/**
 * Handles coupon validation and discount calculation.
 * Validates expiry, minimum order value, and active status.
 */
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService() {
        this.couponRepository = new CouponRepository();
    }

    /**
     * Validates a coupon code against an order subtotal.
     *
     * @param code          the coupon code entered by the user
     * @param orderSubtotal the cart total before discount
     * @return the Coupon object if valid
     * @throws IllegalArgumentException with a user-friendly reason if invalid
     */
    public Coupon validateCoupon(String code, double orderSubtotal) {

        Coupon coupon = couponRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Coupon code '" + code + "' is invalid or inactive."));

        // Check expiry date
        LocalDate expiry = LocalDate.parse(coupon.getExpiryDate());
        if (LocalDate.now().isAfter(expiry)) {
            throw new IllegalArgumentException("This coupon has expired.");
        }

        // Check minimum order requirement
        if (orderSubtotal < coupon.getMinimumOrderValue()) {
            throw new IllegalArgumentException(
                    "Minimum order of ৳" + coupon.getMinimumOrderValue()
                            + " required for this coupon.");
        }

        return coupon;
    }

    /**
     * Calculates the discount amount for a valid coupon.
     * Delegates the calculation to the Coupon model itself.
     */
    public double calculateDiscount(Coupon coupon, double orderSubtotal) {
        return coupon.calculateDiscount(orderSubtotal);
    }

    public void addCoupon(Coupon coupon) {
        couponRepository.save(coupon);
    }

    public void deactivateCoupon(String code) {
        couponRepository.findByCode(code).ifPresent(c -> {
            c.setActive(false);
            couponRepository.update(c);
        });
    }
}