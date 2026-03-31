package com.fooddelivery.ui;

import com.fooddelivery.model.Order;
import com.fooddelivery.model.User;
import com.fooddelivery.service.OrderService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class OrderTrackerController {

    @FXML private ListView<Order> ordersListView;

    private final OrderService orderService = new OrderService();
    private User currentUser;

    public void initData(User user) {
        this.currentUser = user;

        List<Order> orders = orderService.getOrdersByUser(user.getId());

        // Show most recent orders first
        java.util.Collections.reverse(orders);

        ordersListView.getItems().setAll(orders);

        ordersListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Order order, boolean empty) {
                super.updateItem(order, empty);
                if (empty || order == null) { setText(null); return; }
                setText(order.getRestaurantName()
                        + "  —  ৳" + String.format("%.2f", order.getTotalAmount())
                        + "  —  " + order.getStatus()
                        + "  —  " + order.getPlacedAt());
            }
        });
    }

    @FXML
    private void handleBack() {
        CustomerHomeController controller =
                MainApp.switchSceneAndGetController("customer_home.fxml");
        if (controller != null) controller.initData(currentUser);
    }
}