package com.example.courseprifs.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Cuisine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    protected String name;
    protected Double price;
    protected boolean spicy = false;
    protected boolean vegan = false;

    @ManyToMany(mappedBy = "cuisineList", cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH
    })
    private List<FoodOrder> orderList;

    @ManyToOne
    private Restaurant restaurant;
    @ElementCollection(targetClass = IngredientType.class)
    @CollectionTable(name = "cuisine_ingredients", joinColumns = @JoinColumn(name = "cuisine_id"))
    @Column(name = "ingredient")
    @Enumerated(EnumType.STRING)
    private List<IngredientType> ingredientsList = new ArrayList<>();

    public Cuisine(String name, Double price, boolean spicy, boolean vegan, Restaurant restaurant) {
        this.name = name;
        this.price = price;
        this.spicy = spicy;
        this.vegan = vegan;
        this.restaurant = restaurant;
    }
    @Override
    public String toString() {
        return name;
    }
}
