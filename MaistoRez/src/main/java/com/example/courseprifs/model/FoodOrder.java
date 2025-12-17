package com.example.courseprifs.model;

import com.example.courseprifs.model.OrderStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class FoodOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private Double price;
    @ManyToOne
    private com.example.courseprifs.model.BasicUser buyer;
    @ManyToMany
    private List<com.example.courseprifs.model.Cuisine> cuisineList;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "chat_id")
    private com.example.courseprifs.model.Chat chat;

    @ManyToOne
    private com.example.courseprifs.model.Restaurant restaurant;
    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;
    private LocalDate dateCreated;
    private LocalTime dateUpdated;

    public FoodOrder(String name, Double price, com.example.courseprifs.model.BasicUser buyer, com.example.courseprifs.model.Restaurant restaurant) {
        this.name = name;
        this.price = price;
        this.buyer = buyer;
        this.restaurant = restaurant;
    }

    public FoodOrder(String name, Double price, com.example.courseprifs.model.BasicUser buyer, List<com.example.courseprifs.model.Cuisine> cuisineList, com.example.courseprifs.model.Restaurant restaurant) {
        this.name = name;
        this.price = price;
        this.buyer = buyer;
        this.cuisineList = cuisineList;
        this.restaurant = restaurant;
        this.orderStatus = OrderStatus.PENDING;
    }


    @Override
    public String toString() {
        return name + "  " + price + " €";
    }
}
