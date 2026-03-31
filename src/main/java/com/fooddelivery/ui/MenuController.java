// MenuController.java — top of file, replace ALL imports with these exact ones
package com.fooddelivery.ui;

import com.fooddelivery.model.MenuItem;      // ← fully qualify OUR MenuItem
import com.fooddelivery.model.CartItem;
import com.fooddelivery.model.Coupon;
import com.fooddelivery.model.Order;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.model.User;
import com.fooddelivery.service.CouponService;
import com.fooddelivery.service.OrderService;
import com.fooddelivery.service.RestaurantService;
import com.fooddelivery.service.SearchService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.TextField;


import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
/**
 * Controller for the menu browsing and cart screen.
 * Handles item selection, cart management, coupon application,
 * and order placement.
 */
public class MenuController implements Initializable {

    @FXML private Label              restaurantNameLabel;
    @FXML private TextField          menuSearchField;
    @FXML private ListView<MenuItem> menuListView;
    @FXML private ListView<CartItem> cartListView;
    @FXML private TextField          couponField;
    @FXML private Label              discountLabel;
    @FXML private Label              totalLabel;

    private final RestaurantService restaurantService = new RestaurantService();
    private final SearchService     searchService     = new SearchService();
    private final OrderService      orderService      = new OrderService();
    private final CouponService     couponService     = new CouponService();

    private User       currentUser;
    private Restaurant currentRestaurant;
    private final List<CartItem> cart = new ArrayList<>();

    private double appliedDiscount = 0;
    private String appliedCouponCode = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Menu item cells
        menuListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(MenuItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item.getName()
                        + "  —  ৳" + item.getPrice()
                        + "  [" + item.getCategory() + "]"
                        + "  Qty: " + item.getQuantityAvailable()
                        + (item.isAvailable() ? "" : "  (Unavailable)"));
            }
        });

        // Cart item cells
        cartListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(CartItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item.getMenuItemName()
                        + " x" + item.getQuantity()
                        + "  =  ৳" + String.format("%.2f", item.getSubtotal())
                        + (item.getSelectedAddOn() != null
                        ? "  +" + item.getSelectedAddOn() : ""));
            }
        });

        // Double-click a menu item to add it to cart
        menuListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) handleAddToCart();
        });
    }

    public void initData(User user, Restaurant restaurant) {
        this.currentUser       = user;
        this.currentRestaurant = restaurant;
        restaurantNameLabel.setText(restaurant.getName());
        loadMenu();
    }

    private void loadMenu() {
        List<MenuItem> items = restaurantService.getAvailableMenuItems(
                currentRestaurant.getId());
        menuListView.getItems().setAll(items);
    }

    @FXML
    private void handleMenuSearch() {
        String keyword = menuSearchField.getText().trim();
        List<MenuItem> results = searchService.searchMenuItems(
                currentRestaurant.getId(), keyword);
        menuListView.getItems().setAll(results);
    }

    @FXML
    private void handleAddToCart() {
        MenuItem selected = menuListView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        // Ask for quantity
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Add to Cart");
        dialog.setHeaderText("Adding: " + selected.getName());
        dialog.setContentText("Quantity:");
        String qtyInput = dialog.showAndWait().orElse("0");

        int qty;
        try {
            qty = Integer.parseInt(qtyInput.trim());
        } catch (NumberFormatException e) {
            showAlert("Invalid", "Please enter a valid number.");
            return;
        }

        if (qty <= 0 || qty > selected.getQuantityAvailable()) {
            showAlert("Invalid", "Quantity must be between 1 and "
                    + selected.getQuantityAvailable());
            return;
        }

        // Ask for add-on if available
        String chosenAddOn = null;
        if (selected.getAddOns() != null && !selected.getAddOns().isEmpty()) {
            ChoiceDialog<String> addOnDialog =
                    new ChoiceDialog<>("None", selected.getAddOns());
            addOnDialog.setTitle("Customise");
            addOnDialog.setHeaderText("Choose an add-on for " + selected.getName());
            String addOnChoice = addOnDialog.showAndWait().orElse("None");
            if (!addOnChoice.equals("None")) chosenAddOn = addOnChoice;
        }

        // Check if item already in cart — if so, increase quantity
        for (CartItem existing : cart) {
            if (existing.getMenuItemId().equals(selected.getId())) {
                existing.setQuantity(existing.getQuantity() + qty);
                refreshCart();
                return;
            }
        }

        // Add new cart item
        cart.add(new CartItem(selected.getId(), selected.getName(),
                selected.getPrice(), qty, chosenAddOn));
        refreshCart();
    }

    @FXML
    private void handleApplyCoupon() {
        String code = couponField.getText().trim();
        if (code.isEmpty()) return;

        double subtotal = cart.stream().mapToDouble(CartItem::getSubtotal).sum();

        try {
            Coupon coupon = couponService.validateCoupon(code, subtotal);
            appliedDiscount    = couponService.calculateDiscount(coupon, subtotal);
            appliedCouponCode  = code;
            discountLabel.setText("Coupon applied! Saving ৳"
                    + String.format("%.2f", appliedDiscount));
            refreshCart();
        } catch (IllegalArgumentException e) {
            discountLabel.setText(e.getMessage());
            discountLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");
        }
    }

    @FXML
    private void handlePlaceOrder() {
        if (cart.isEmpty()) {
            showAlert("Empty Cart", "Please add items to your cart first.");
            return;
        }

        try {
            Order order = orderService.placeOrder(
                    currentUser.getId(),
                    currentRestaurant.getId(),
                    currentRestaurant.getName(),
                    new ArrayList<>(cart),
                    appliedCouponCode,
                    currentUser.getAddress()
            );

            showAlert("Order Placed!",
                    "Your order has been placed.\nOrder ID: " + order.getId()
                            + "\nTotal: ৳" + String.format("%.2f", order.getTotalAmount()));

            // Go back to home screen
            CustomerHomeController controller =
                    MainApp.switchSceneAndGetController("customer_home.fxml");
            if (controller != null) controller.initData(currentUser);

        } catch (IllegalArgumentException e) {
            showAlert("Order Failed", e.getMessage());
        }
    }

    private void refreshCart() {
        cartListView.getItems().setAll(cart);
        double subtotal = cart.stream().mapToDouble(CartItem::getSubtotal).sum();
        double total    = subtotal - appliedDiscount
                + currentRestaurant.getDeliveryFee();
        totalLabel.setText("Total: ৳" + String.format("%.2f", total)
                + "  (Delivery: ৳" + currentRestaurant.getDeliveryFee() + ")");
    }

    @FXML
    private void handleBack() {
        CustomerHomeController controller =
                MainApp.switchSceneAndGetController("customer_home.fxml");
        if (controller != null) controller.initData(currentUser);
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setContentText(msg);
        a.showAndWait();
    }
}