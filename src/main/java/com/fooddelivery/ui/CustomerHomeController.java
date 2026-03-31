package com.fooddelivery.ui;

import com.fooddelivery.model.Restaurant;
import com.fooddelivery.model.User;
import com.fooddelivery.service.RestaurantService;
import com.fooddelivery.service.SearchService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.util.Callback;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the customer's main screen.
 * Shows a searchable, sortable list of restaurants.
 */
public class CustomerHomeController implements Initializable {

    @FXML private Label              welcomeLabel;
    @FXML private TextField          searchField;
    @FXML private ComboBox<String>   sortComboBox;
    @FXML private ListView<Restaurant> restaurantListView;

    private final RestaurantService restaurantService = new RestaurantService();
    private final SearchService     searchService     = new SearchService();

    private User currentUser;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        sortComboBox.getItems().addAll("Default", "Name A-Z",
                "Cheapest Delivery", "Fastest Delivery");
        sortComboBox.setValue("Default");

        // Custom cell to display restaurant details nicely
        restaurantListView.setCellFactory(new Callback<>() {
            @Override
            public ListCell<Restaurant> call(ListView<Restaurant> param) {
                return new ListCell<>() {
                    @Override
                    protected void updateItem(Restaurant r, boolean empty) {
                        super.updateItem(r, empty);
                        if (empty || r == null) {
                            setText(null);
                        } else {
                            setText(r.getName()
                                    + "  |  " + r.getCuisineType()
                                    + "  |  " + r.getArea()
                                    + "  |  ৳" + r.getDeliveryFee() + " delivery"
                                    + "  |  ~" + r.getEstimatedDeliveryMinutes() + " min"
                                    + (r.isOpen() ? "  ✓ Open" : "  ✗ Closed"));
                        }
                    }
                };
            }
        });

        // Open menu when user double-clicks a restaurant
        restaurantListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                handleOpenRestaurant();
            }
        });

        loadRestaurants();
    }

    /**
     * Called by the previous screen (Login) to pass the logged-in user.
     */
    public void initData(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Hello, " + user.getName());
    }

    private void loadRestaurants() {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        restaurantListView.getItems().setAll(restaurants);
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        List<Restaurant> results = searchService.searchRestaurants(keyword);

        // Apply sort on top of search results
        String sortChoice = sortComboBox.getValue();
        if (!sortChoice.equals("Default")) {
            SearchService.SortOption option = switch (sortChoice) {
                case "Name A-Z"          -> SearchService.SortOption.NAME;
                case "Cheapest Delivery" -> SearchService.SortOption.DELIVERY_FEE;
                case "Fastest Delivery"  -> SearchService.SortOption.DELIVERY_TIME;
                default                  -> SearchService.SortOption.NAME;
            };
            results = searchService.sortRestaurants(results, option);
        }

        restaurantListView.getItems().setAll(results);
    }

    @FXML
    private void handleOpenRestaurant() {
        Restaurant selected = restaurantListView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (!selected.isOpen()) {
            showAlert("Closed", selected.getName() + " is currently closed.");
            return;
        }

        MenuController controller =
                MainApp.switchSceneAndGetController("menu.fxml");
        if (controller != null) {
            controller.initData(currentUser, selected);
        }
    }

    @FXML
    private void handleViewOrders() {
        OrderTrackerController controller =
                MainApp.switchSceneAndGetController("order_tracker.fxml");
        if (controller != null) controller.initData(currentUser);
    }

    @FXML
    private void handleLogout() {
        MainApp.switchScene("login.fxml");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}