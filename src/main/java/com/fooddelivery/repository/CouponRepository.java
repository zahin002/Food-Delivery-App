package com.fooddelivery.repository;

import com.fooddelivery.model.Coupon;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;

/**
 * Handles all persistence operations for Coupon objects.
 * Reads from and writes to data/coupons.json.
 */
public class CouponRepository {

    private static final String FILE_PATH = "data/coupons.json";
    private static final Type  TYPE       = new TypeToken<List<Coupon>>(){}.getType();

    public List<Coupon> findAll() {
        return JsonFileUtil.readList(FILE_PATH, TYPE);
    }

    // ── Find by coupon code (for validation at checkout) ──────────────────────

    public Optional<Coupon> findByCode(String code) {
        return findAll().stream()
                .filter(c -> c.getCode().equalsIgnoreCase(code) && c.isActive())
                .findFirst();
    }

    public void save(Coupon coupon) {
        List<Coupon> coupons = findAll();
        coupons.add(coupon);
        JsonFileUtil.writeList(FILE_PATH, coupons);
    }

    public void update(Coupon updated) {
        List<Coupon> coupons = findAll();
        for (int i = 0; i < coupons.size(); i++) {
            if (coupons.get(i).getId().equals(updated.getId())) {
                coupons.set(i, updated);
                break;
            }
        }
        JsonFileUtil.writeList(FILE_PATH, coupons);
    }
}

