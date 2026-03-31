// RestaurantDashboardController.java — top of file
package com.fooddelivery.ui;

import com.fooddelivery.model.MenuItem;      // ← our MenuItem
import com.fooddelivery.model.Order;
import com.fooddelivery.model.Restaurant;
import com.fooddelivery.model.User;
import com.fooddelivery.service.OrderService;
import com.fooddelivery.service.RestaurantService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextInputDialog;
import javafx.util.Callback;
import javafx.scene.control.Label;

import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
/**
 * Controller for the restaurant owner's dashboard.
 * Uses a TabPane — one tab per area of responsibility.
 */
public class RestaurantDashboardController implements Initializable {

    // My Restaurants tab
    @FXML private Label                  ownerLabel;
    @FXML private ListView<Restaurant>   restaurantListView;

    // Menu Management tab
    @FXML private ComboBox<Restaurant>   restaurantComboBox;
    @FXML private ListView<MenuItem>     menuListView;

    // Incoming Orders tab
    @FXML private ComboBox<Restaurant>   orderRestaurantComboBox;
    @FXML private ListView<Order>        ordersListView;

    private final RestaurantService restaurantService = new RestaurantService();
    private final OrderService      orderService      = new OrderService();

    private User currentUser;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Custom cell rendering for all list views
        setupRestaurantListCell(restaurantListView);
        setupMenuListCell(menuListView);
        setupOrderListCell(ordersListView);

        // Combo box rendering
        Callback<ListView<Restaurant>, ListCell<Restaurant>> factory = p -> new ListCell<>() {
            @Override protected void updateItem(Restaurant r, boolean empty) {
                super.updateItem(r, empty);
                setText(empty || r == null ? null : r.getName());
            }
        };
        restaurantComboBox.setCellFactory(factory);
        restaurantComboBox.setButtonCell(factory.call(null));
        orderRestaurantComboBox.setCellFactory(factory);
        orderRestaurantComboBox.setButtonCell(factory.call(null));
    }

    public void initData(User user) {
        this.currentUser = user;
        ownerLabel.setText("Welcome, " + user.getName());
        loadMyRestaurants();
    }

    private void loadMyRestaurants() {
        List<Restaurant> myRestaurants =
                restaurantService.getRestaurantsByOwner(currentUser.getId());

        restaurantListView.getItems().setAll(myRestaurants);
        restaurantComboBox.getItems().setAll(myRestaurants);
        orderRestaurantComboBox.getItems().setAll(myRestaurants);

        if (!myRestaurants.isEmpty()) {
            restaurantComboBox.setValue(myRestaurants.get(0));
            orderRestaurantComboBox.setValue(myRestaurants.get(0));
            loadMenuForRestaurant(myRestaurants.get(0));
            loadOrdersForRestaurant(myRestaurants.get(0));
        }
    }

    // ── Restaurant tab ────────────────────────────────────────────────────────

    @FXML
    private void handleRegisterRestaurant() {
        // Collect details via dialogs
        String name    = prompt("Restaurant Name", "e.g. Burger Palace");
        if (name == null) return;
        String area    = prompt("Delivery Area", "e.g. Dhanmondi");
        if (area == null) return;
        String cuisine = prompt("Cuisine Type", "e.g. Fast Food");
        if (cuisine == null) return;
        String phone   = prompt("Phone", "01XXXXXXXXX");
        if (phone == null) return;
        String fee     = prompt("Delivery Fee (৳)", "50");
        if (fee == null) return;
        String mins    = prompt("Estimated Delivery (minutes)", "30");
        if (mins == null) return;
        String open    = prompt("Opening Time", "09:00");
        if (open == null) return;
        String close   = prompt("Closing Time", "23:00");
        if (close == null) return;
        String minOrder = prompt("Minimum Order (৳)", "150");
        if (minOrder == null) return;

        try {
            restaurantService.registerRestaurant(
                    currentUser.getId(), name, area, cuisine, phone,
                    Double.parseDouble(fee), Integer.parseInt(mins),
                    open, close, Double.parseDouble(minOrder)
            );
            showAlert("Success", "Restaurant registered successfully!");
            loadMyRestaurants();
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    @FXML
    private void handleToggleOpen() {
        Restaurant selected = restaurantListView.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Select", "Please select a restaurant."); return; }

        Restaurant updated = restaurantService.toggleOpenStatus(selected.getId());
        showAlert("Updated", updated.getName()
                + " is now " + (updated.isOpen() ? "OPEN" : "CLOSED"));
        loadMyRestaurants();
    }

    // ── Menu tab ──────────────────────────────────────────────────────────────

    @FXML
    private void handleRestaurantSelected() {
        Restaurant r = restaurantComboBox.getValue();
        if (r != null) loadMenuForRestaurant(r);
    }

    private void loadMenuForRestaurant(Restaurant r) {
        menuListView.getItems().setAll(
                restaurantService.getMenuForRestaurant(r.getId()));
    }

    @FXML
    private void handleAddMenuItem() {
        Restaurant r = restaurantComboBox.getValue();
        if (r == null) { showAlert("Select", "Please select a restaurant first."); return; }

        String name  = prompt("Item Name", "e.g. Chicken Burger");
        if (name == null) return;
        String desc  = prompt("Description", "e.g. Crispy fried chicken");
        if (desc == null) return;
        String price = prompt("Price (৳)", "150");
        if (price == null) return;
        String qty   = prompt("Quantity Available", "20");
        if (qty == null) return;
        String cat   = prompt("Category", "e.g. Burgers");
        if (cat == null) return;
        String addOnsInput = prompt("Add-ons (comma separated)", "Extra cheese,No onion");

        List<String> addOns = new ArrayList<>();
        if (addOnsInput != null && !addOnsInput.trim().isEmpty()) {
            addOns = Arrays.asList(addOnsInput.split(","));
        }

        try {
            restaurantService.addMenuItem(
                    r.getId(), name, desc,
                    Double.parseDouble(price),
                    Integer.parseInt(qty),
                    cat, addOns
            );
            showAlert("Success", "Menu item added!");
            loadMenuForRestaurant(r);
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    @FXML
    private void handleToggleAvailability() {
        MenuItem selected = menuListView.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Select", "Please select a menu item."); return; }

        MenuItem updated = restaurantService.toggleItemAvailability(selected.getId());
        showAlert("Updated", updated.getName()
                + " is now " + (updated.isAvailable() ? "AVAILABLE" : "UNAVAILABLE"));
        loadMenuForRestaurant(restaurantComboBox.getValue());
    }

    @FXML
    private void handleDeleteMenuItem() {
        MenuItem selected = menuListView.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Select", "Please select a menu item."); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete '" + selected.getName() + "'?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                restaurantService.deleteMenuItem(selected.getId());
                loadMenuForRestaurant(restaurantComboBox.getValue());
            }
        });
    }

    // ── Orders tab ────────────────────────────────────────────────────────────

    @FXML
    private void handleOrderRestaurantSelected() {
        Restaurant r = orderRestaurantComboBox.getValue();
        if (r != null) loadOrdersForRestaurant(r);
    }

    private void loadOrdersForRestaurant(Restaurant r) {
        ordersListView.getItems().setAll(
                orderService.getActiveOrdersByRestaurant(r.getId()));
    }

    @FXML
    private void handleAdvanceStatus() {
        Order selected = ordersListView.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Select", "Please select an order."); return; }

        try {
            Order updated = orderService.advanceOrderStatus(selected.getId());
            showAlert("Updated", "Order advanced to: " + updated.getStatus());
            loadOrdersForRestaurant(orderRestaurantComboBox.getValue());
        } catch (IllegalArgumentException e) {
            showAlert("Error", e.getMessage());
        }
    }

    @FXML
    private void handleRefreshOrders() {
        Restaurant r = orderRestaurantComboBox.getValue();
        if (r != null) loadOrdersForRestaurant(r);
    }

    @FXML
    private void handleLogout() {
        MainApp.switchScene("login.fxml");
    }

    // ── Cell factories ────────────────────────────────────────────────────────

    private void setupRestaurantListCell(ListView<Restaurant> lv) {
        lv.setCellFactory(p -> new ListCell<>() {
            @Override protected void updateItem(Restaurant r, boolean empty) {
                super.updateItem(r, empty);
                if (empty || r == null) { setText(null); return; }
                setText(r.getName() + "  |  " + r.getArea()
                        + "  |  " + r.getCuisineType()
                        + "  |  " + (r.isOpen() ? "✓ OPEN" : "✗ CLOSED"));
            }
        });
    }

    private void setupMenuListCell(ListView<MenuItem> lv) {
        lv.setCellFactory(p -> new ListCell<>() {
            @Override protected void updateItem(MenuItem m, boolean empty) {
                super.updateItem(m, empty);
                if (empty || m == null) { setText(null); return; }
                setText(m.getName() + "  —  ৳" + m.getPrice()
                        + "  [" + m.getCategory() + "]"
                        + "  Qty: " + m.getQuantityAvailable()
                        + "  " + (m.isAvailable() ? "✓ Available" : "✗ Unavailable"));
            }
        });
    }

    private void setupOrderListCell(ListView<Order> lv) {
        lv.setCellFactory(p -> new ListCell<>() {
            @Override protected void updateItem(Order o, boolean empty) {
                super.updateItem(o, empty);
                if (empty || o == null) { setText(null); return; }
                setText("Order #" + o.getId().substring(0, 8)
                        + "  —  ৳" + String.format("%.2f", o.getTotalAmount())
                        + "  —  " + o.getStatus()
                        + "  —  " + o.getPlacedAt());
            }
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String prompt(String title, String defaultValue) {
        TextInputDialog d = new TextInputDialog(defaultValue);
        d.setTitle(title);
        d.setHeaderText(null);
        d.setContentText(title + ":");
        return d.showAndWait().orElse(null);
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setContentText(msg);
        a.showAndWait();
    }
}