// RestaurantInfo.java — fix the top imports
package com.fooddelivery.api;

import jakarta.xml.bind.annotation.XmlElement;      // ← jakarta not javax
import jakarta.xml.bind.annotation.XmlRootElement;  // ← jakarta not javax
/**
 * Data Transfer Object (DTO) for the web service layer.
 *
 * This is a simplified version of Restaurant used only for
 * API responses. It contains only the fields an external
 * client would need — no internal IDs or sensitive data.
 *
 * @XmlRootElement tells JAX-WS how to serialize this to XML.
 */
@XmlRootElement
public class RestaurantInfo {

    private String name;
    private String area;
    private String cuisineType;
    private String phone;
    private double deliveryFee;
    private int    estimatedDeliveryMinutes;
    private boolean isOpen;
    private String openingTime;
    private String closingTime;
    private double minimumOrderAmount;

    // Required no-arg constructor for JAXB (XML serialization)
    public RestaurantInfo() {}

    public RestaurantInfo(String name, String area, String cuisineType,
                          String phone, double deliveryFee,
                          int estimatedDeliveryMinutes, boolean isOpen,
                          String openingTime, String closingTime,
                          double minimumOrderAmount) {
        this.name                     = name;
        this.area                     = area;
        this.cuisineType              = cuisineType;
        this.phone                    = phone;
        this.deliveryFee              = deliveryFee;
        this.estimatedDeliveryMinutes = estimatedDeliveryMinutes;
        this.isOpen                   = isOpen;
        this.openingTime              = openingTime;
        this.closingTime              = closingTime;
        this.minimumOrderAmount       = minimumOrderAmount;
    }

    // Getters and setters required by JAXB
    @XmlElement public String  getName()                     { return name; }
    @XmlElement public String  getArea()                     { return area; }
    @XmlElement public String  getCuisineType()              { return cuisineType; }
    @XmlElement public String  getPhone()                    { return phone; }
    @XmlElement public double  getDeliveryFee()              { return deliveryFee; }
    @XmlElement public int     getEstimatedDeliveryMinutes() { return estimatedDeliveryMinutes; }
    @XmlElement public boolean isOpen()                      { return isOpen; }
    @XmlElement public String  getOpeningTime()              { return openingTime; }
    @XmlElement public String  getClosingTime()              { return closingTime; }
    @XmlElement public double  getMinimumOrderAmount()       { return minimumOrderAmount; }

    public void setName(String name)                                   { this.name = name; }
    public void setArea(String area)                                   { this.area = area; }
    public void setCuisineType(String cuisineType)                     { this.cuisineType = cuisineType; }
    public void setPhone(String phone)                                 { this.phone = phone; }
    public void setDeliveryFee(double deliveryFee)                     { this.deliveryFee = deliveryFee; }
    public void setEstimatedDeliveryMinutes(int estimatedDeliveryMinutes) { this.estimatedDeliveryMinutes = estimatedDeliveryMinutes; }
    public void setOpen(boolean open)                                  { this.isOpen = open; }
    public void setOpeningTime(String openingTime)                     { this.openingTime = openingTime; }
    public void setClosingTime(String closingTime)                     { this.closingTime = closingTime; }
    public void setMinimumOrderAmount(double minimumOrderAmount)       { this.minimumOrderAmount = minimumOrderAmount; }
}