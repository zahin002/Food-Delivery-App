// RestaurantWebService.java — fix the top imports
package com.fooddelivery.api;

import com.fooddelivery.model.Restaurant;
import com.fooddelivery.service.RestaurantService;
import com.fooddelivery.service.SearchService;
import jakarta.jws.WebMethod;    // ← jakarta not javax
import jakarta.jws.WebParam;     // ← jakarta not javax
import jakarta.jws.WebService;   // ← jakarta not javax

import java.util.List;
import java.util.stream.Collectors;
/**
 * JAX-WS Web Service that exposes restaurant data via SOAP/WSDL.
 *
 * Access the WSDL at: http://localhost:8888/restaurant?wsdl
 *
 * @WebService   — marks this class as a JAX-WS web service endpoint
 * @WebMethod    — marks each method as a callable web service operation
 * @WebParam     — names the parameter in the generated WSDL
 */
@WebService(
        serviceName    = "RestaurantWebService",
        portName       = "RestaurantPort",
        targetNamespace = "http://api.fooddelivery.com/"
)
public class RestaurantWebService {

    private final RestaurantService restaurantService = new RestaurantService();
    private final SearchService     searchService     = new SearchService();

    // ── Operation 1: Get restaurants by delivery area ─────────────────────────

    /**
     * Returns all restaurants available in a given delivery area.
     *
     * Example URL call (SOAP client):
     *   Operation: getRestaurantsByArea
     *   Parameter: area = "Dhanmondi"
     */
    @WebMethod(operationName = "getRestaurantsByArea")
    public List<RestaurantInfo> getRestaurantsByArea(
            @WebParam(name = "area") String area) {

        return restaurantService.getAllRestaurants().stream()
                .filter(r -> r.getArea().equalsIgnoreCase(area))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // ── Operation 2: Get all currently open restaurants ───────────────────────

    /**
     * Returns all restaurants that are currently open.
     * No parameters required.
     */
    @WebMethod(operationName = "getAllOpenRestaurants")
    public List<RestaurantInfo> getAllOpenRestaurants() {

        return restaurantService.getAllRestaurants().stream()
                .filter(Restaurant::isOpen)
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // ── Operation 3: Search restaurants by keyword ────────────────────────────

    /**
     * Searches restaurants by name, cuisine type, or area keyword.
     *
     * Example: keyword = "Italian" returns all Italian restaurants.
     */
    @WebMethod(operationName = "searchRestaurants")
    public List<RestaurantInfo> searchRestaurants(
            @WebParam(name = "keyword") String keyword) {

        return searchService.searchRestaurants(keyword).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // ── Operation 4: Get a single restaurant by name ──────────────────────────

    /**
     * Returns details of one restaurant matching the given name.
     * Returns null if not found.
     */
    @WebMethod(operationName = "getRestaurantByName")
    public RestaurantInfo getRestaurantByName(
            @WebParam(name = "name") String name) {

        return restaurantService.getAllRestaurants().stream()
                .filter(r -> r.getName().equalsIgnoreCase(name))
                .map(this::toDto)
                .findFirst()
                .orElse(null);
    }

    // ── Operation 5: Get menu items for a restaurant by name ──────────────────

    /**
     * Returns the available menu items for a restaurant identified by name.
     *
     * Example: restaurantName = "Burger Palace"
     * Returns: list of menu item names and prices
     */
    @WebMethod(operationName = "getMenuByRestaurantName")
    public List<String> getMenuByRestaurantName(
            @WebParam(name = "restaurantName") String restaurantName) {

        return restaurantService.getAllRestaurants().stream()
                .filter(r -> r.getName().equalsIgnoreCase(restaurantName))
                .findFirst()
                .map(r -> restaurantService.getAvailableMenuItems(r.getId())
                        .stream()
                        .map(item -> item.getName()
                                + " — ৳" + item.getPrice()
                                + " [" + item.getCategory() + "]")
                        .collect(Collectors.toList()))
                .orElse(List.of("Restaurant not found."));
    }

    // ── Operation 6: Get delivery info for an area ────────────────────────────

    /**
     * Returns a summary of delivery options available for a given area.
     * Useful for a delivery-time estimation feature.
     */
    @WebMethod(operationName = "getDeliveryInfoByArea")
    public List<String> getDeliveryInfoByArea(
            @WebParam(name = "area") String area) {

        return restaurantService.getAllRestaurants().stream()
                .filter(r -> r.getArea().equalsIgnoreCase(area) && r.isOpen())
                .map(r -> r.getName()
                        + " | Delivery fee: ৳" + r.getDeliveryFee()
                        + " | Est. time: ~" + r.getEstimatedDeliveryMinutes() + " min"
                        + " | Min order: ৳" + r.getMinimumOrderAmount())
                .collect(Collectors.toList());
    }

    // ── Private helper: Restaurant model → DTO conversion ────────────────────

    /**
     * Converts an internal Restaurant model to the RestaurantInfo DTO.
     * This is the mapping layer between internal model and API response.
     */
    private RestaurantInfo toDto(Restaurant r) {
        return new RestaurantInfo(
                r.getName(),
                r.getArea(),
                r.getCuisineType(),
                r.getPhone(),
                r.getDeliveryFee(),
                r.getEstimatedDeliveryMinutes(),
                r.isOpen(),
                r.getOpeningTime(),
                r.getClosingTime(),
                r.getMinimumOrderAmount()
        );
    }
}