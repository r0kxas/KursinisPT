package com.example.courseprifsapi.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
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
    
    @JsonIgnore
    @ManyToMany(mappedBy = "cuisineList", cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    private List<FoodOrder> orderList;
    
    @ManyToOne
    private Restaurant restaurant;
    
    @ElementCollection(targetClass = IngredientType.class)
    @CollectionTable(name = "cuisine_ingredients", joinColumns = @JoinColumn(name = "cuisine_id"))
    @Column(name = "ingredient")
    @Enumerated(EnumType.STRING)
    private List<IngredientType> ingredientsList = new ArrayList<>();
}
