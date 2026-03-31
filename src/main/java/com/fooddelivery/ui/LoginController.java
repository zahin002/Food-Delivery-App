package com.fooddelivery.ui;

import com.fooddelivery.model.User;
import com.fooddelivery.service.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller for the login screen.
 * Handles login and navigation to registration.
 */
public class LoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    private final UserService userService = new UserService();

    @FXML
    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText();

        try {
            // Delegate to service — no business logic here
            User user = userService.login(email, password);

            // Route to the right screen based on role
            if (user.isOwner()) {
                RestaurantDashboardController controller =
                        MainApp.switchSceneAndGetController("restaurant_dashboard.fxml");
                if (controller != null) controller.initData(user);
            } else {
                CustomerHomeController controller =
                        MainApp.switchSceneAndGetController("customer_home.fxml");
                if (controller != null) controller.initData(user);
            }

        } catch (IllegalArgumentException e) {
            // Show error message in the label rather than crashing
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleGoToRegister() {
        MainApp.switchScene("register.fxml");
    }
}