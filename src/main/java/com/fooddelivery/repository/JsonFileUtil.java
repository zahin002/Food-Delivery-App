package com.fooddelivery.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class that handles all JSON file read/write operations using Gson.
 * All repository classes delegate to this class for persistence.
 *
 * Generic design: works with ANY model class — User, Order, Restaurant, etc.
 */
public class JsonFileUtil {

    // Gson with pretty printing so the JSON files are human-readable
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    /**
     * Reads a JSON file and returns a List of objects of the given type.
     *
     * @param filePath  path to the JSON file (e.g. "data/users.json")
     * @param typeToken Gson TypeToken describing List<YourClass>
     * @param <T>       the model type
     * @return list of objects, or empty list if file is missing/empty
     */
    public static <T> List<T> readList(String filePath, Type typeToken) {
        try {
            // Ensure the data/ directory exists
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                return new ArrayList<>();   // Return empty list, not null
            }

            String json = Files.readString(path);

            // Handle empty file gracefully
            if (json == null || json.trim().isEmpty() || json.trim().equals("[]")) {
                return new ArrayList<>();
            }

            List<T> result = gson.fromJson(json, typeToken);
            return result != null ? result : new ArrayList<>();

        } catch (IOException e) {
            System.err.println("Error reading file: " + filePath + " — " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Writes a list of objects to a JSON file, overwriting any existing content.
     *
     * @param filePath path to the JSON file
     * @param data     the list to serialize and save
     * @param <T>      the model type
     */
    public static <T> void writeList(String filePath, List<T> data) {
        try {
            // Create the data/ directory if it doesn't exist
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent());

            String json = gson.toJson(data);
            Files.writeString(path, json);

        } catch (IOException e) {
            System.err.println("Error writing file: " + filePath + " — " + e.getMessage());
        }
    }
}