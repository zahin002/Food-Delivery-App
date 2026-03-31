package com.fooddelivery.ui;

import com.fooddelivery.model.UserRole;
import com.fooddelivery.service.UserService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

public class RegisterController implements Initializable {

    @FXML private TextField  nameField;
    @FXML private TextField  emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField  phoneField;
    @FXML private TextField  addressField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Label      errorLabel;

    private final UserService userService = new UserService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Populate role dropdown with human-readable options
        roleComboBox.getItems().addAll("Customer", "Restaurant Owner");
        roleComboBox.setValue("Customer");
    }

    @FXML
    private void handleRegister() {
        try {
            // Map dropdown selection to enum
            UserRole role = roleComboBox.getValue().equals("Restaurant Owner")
                    ? UserRole.RESTAURANT_OWNER
                    : UserRole.CUSTOMER;

            userService.register(
                    nameField.getText().trim(),
                    emailField.getText().trim(),
                    passwordField.getText(),
                    phoneField.getText().trim(),
                    addressField.getText().trim(),
                    role
            );

            // Show success and go back to login
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setContentText("Account created! Please log in.");
            alert.showAndWait();

            MainApp.switchScene("login.fxml");

        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        MainApp.switchScene("login.fxml");
    }
}