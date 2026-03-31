package com.fooddelivery.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import com.fooddelivery.api.WebServicePublisher;


/**
 * JavaFX application entry point.
 * Launches the login screen first.
 * Also provides a static helper to switch between screens from any controller.
 */
public class MainApp extends Application {

    // The single window (Stage) shared across all screens
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        WebServicePublisher.start();
        primaryStage = stage;
        primaryStage.setTitle("FoodExpress");
        primaryStage.setResizable(false);

        // Always start at the login screen
        switchScene("login.fxml");
        primaryStage.show();
    }


    /**
     * Switches the current screen to a new FXML file.
     * Called from any controller to navigate between screens.
     *
     * @param fxmlFile the filename inside src/main/resources/fxml/
     */
    public static void switchScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("/fxml/" + fxmlFile)
            );
            Parent root = loader.load();
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
        } catch (IOException e) {
            System.err.println("Failed to load screen: " + fxmlFile);
            e.printStackTrace();
        }
    }

    /**
     * Switches screen and passes a controller for data sharing between screens.
     * Used when you need to pass the logged-in user to the next screen.
     */
    public static <T> T switchSceneAndGetController(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("/fxml/" + fxmlFile)
            );
            Parent root = loader.load();
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            return loader.getController();
        } catch (IOException e) {
            System.err.println("Failed to load screen: " + fxmlFile);
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void stop() {
        WebServicePublisher.stop();    // ← ADD THIS NEW METHOD
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}