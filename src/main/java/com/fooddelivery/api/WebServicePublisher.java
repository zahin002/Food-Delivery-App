package com.fooddelivery.api;

import jakarta.xml.ws.Endpoint;

/**
 * Publishes the JAX-WS web service endpoint on application startup.
 * Runs on a separate daemon thread so it doesn't block the JavaFX UI.
 *
 * After calling start(), the service is accessible at:
 *   http://localhost:8888/restaurant
 *   http://localhost:8888/restaurant?wsdl
 */
public class WebServicePublisher {

    private static final String URL = "http://localhost:8888/restaurant";
    private static Endpoint endpoint;

    public static void start() {
        Thread serviceThread = new Thread(() -> {
            try {
                endpoint = Endpoint.publish(URL, new RestaurantWebService());
                System.out.println("==============================================");
                System.out.println(" Web Service running at: " + URL);
                System.out.println(" WSDL available at:      " + URL + "?wsdl");
                System.out.println("==============================================");
            } catch (Exception e) {
                System.err.println("Failed to start web service: " + e.getMessage());
            }
        });

        serviceThread.setDaemon(true);
        serviceThread.setName("WebService-Thread");
        serviceThread.start();
    }

    public static void stop() {
        if (endpoint != null && endpoint.isPublished()) {
            endpoint.stop();
            System.out.println("Web service stopped.");
        }
    }
}