package com.fooddelivery.model;

/**
 * Represents one line in a customer's cart.
 * Links a MenuItem to a chosen quantity and optional add-on.
 */
public class CartItem {

    private String menuItemId;
    private String menuItemName;   // Stored for display without re-fetching
    private double unitPrice;      // Price at time of adding to cart
    private int quantity;
    private String selectedAddOn;  // The chosen customization, if any

    // ── Constructors ──────────────────────────────────────────────────────────

    public CartItem() {
        // Required by Gson
    }

    public CartItem(String menuItemId, String menuItemName,
                    double unitPrice, int quantity, String selectedAddOn) {
        this.menuItemId    = menuItemId;
        this.menuItemName  = menuItemName;
        this.unitPrice     = unitPrice;
        this.quantity      = quantity;
        this.selectedAddOn = selectedAddOn;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getMenuItemId()    { return menuItemId; }
    public String getMenuItemName()  { return menuItemName; }
    public double getUnitPrice()     { return unitPrice; }
    public int getQuantity()         { return quantity; }
    public String getSelectedAddOn() { return selectedAddOn; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setQuantity(int quantity)           { this.quantity = quantity; }
    public void setSelectedAddOn(String addOn)      { this.selectedAddOn = addOn; }

    // ── Utility ───────────────────────────────────────────────────────────────

    /**
     * Calculates total cost for this line item.
     */
    public double getSubtotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        return "CartItem{item='" + menuItemName + "', qty=" + quantity
                + ", subtotal=" + getSubtotal() + "}";
    }
}