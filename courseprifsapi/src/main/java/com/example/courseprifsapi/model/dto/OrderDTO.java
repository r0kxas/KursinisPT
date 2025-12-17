package com.example.courseprifsapi.model.dto;

import com.example.courseprifsapi.model.OrderStatus;
import java.time.LocalDate;
import java.util.List;

public class OrderDTO {
    private int id;
    private String name;
    private Double price;
    private OrderStatus orderStatus;
    private LocalDate dateCreated;
    private String restaurantName;
    private List<String> cuisineNames;

    public OrderDTO(int id, String name, Double price, OrderStatus orderStatus,
                    LocalDate dateCreated, String restaurantName, List<String> cuisineNames) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.orderStatus = orderStatus;
        this.dateCreated = dateCreated;
        this.restaurantName = restaurantName;
        this.cuisineNames = cuisineNames;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public OrderStatus getOrderStatus() { return orderStatus; }
    public void setOrderStatus(OrderStatus orderStatus) { this.orderStatus = orderStatus; }

    public LocalDate getDateCreated() { return dateCreated; }
    public void setDateCreated(LocalDate dateCreated) { this.dateCreated = dateCreated; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public List<String> getCuisineNames() { return cuisineNames; }
    public void setCuisineNames(List<String> cuisineNames) { this.cuisineNames = cuisineNames; }
}