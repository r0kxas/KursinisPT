package com.example.courseprifsapi.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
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
    private BasicUser buyer;
    
    @ManyToOne
    private Driver driver;  // Vairuotojas, kuris pristatys užsakymą
    
    @JsonIgnore
    @ManyToMany
    private List<Cuisine> cuisineList;
    
    @JsonIgnore
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "chat_id")
    private Chat chat;
    
    @ManyToOne
    private Restaurant restaurant;
    
    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;
    
    private LocalDate dateCreated;
    private LocalTime dateUpdated;
}
