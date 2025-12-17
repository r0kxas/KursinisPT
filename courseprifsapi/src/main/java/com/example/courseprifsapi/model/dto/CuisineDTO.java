package com.example.courseprifsapi.model.dto;

import com.example.courseprifsapi.model.IngredientType;
import java.util.List;
import java.util.ArrayList;


public class CuisineDTO {
    private int id;
    private String name;
    private Double price;
    private boolean spicy;
    private boolean vegan;
    private List<IngredientType> ingredientsList;

    public CuisineDTO(int id, String name, Double price, boolean spicy, boolean vegan) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.spicy = spicy;
        this.vegan = vegan;
        this.ingredientsList = new ArrayList<>(); // Empty list
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public boolean isSpicy() { return spicy; }
    public void setSpicy(boolean spicy) { this.spicy = spicy; }

    public boolean isVegan() { return vegan; }
    public void setVegan(boolean vegan) { this.vegan = vegan; }

    public List<IngredientType> getIngredientsList() { return ingredientsList; }
    public void setIngredientsList(List<IngredientType> ingredientsList) { this.ingredientsList = ingredientsList; }
}