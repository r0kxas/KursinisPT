package com.example.courseprifsapi.controllers;

import com.example.courseprifsapi.model.*;
import com.example.courseprifsapi.repos.*;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Properties;

@RestController
public class RestaurantController {
    
    @Autowired
    private RestaurantRepository restaurantRepository;
    
    @Autowired
    private CuisineRepo cuisineRepo;

    // ==================== GET (Read) ====================
    
    @GetMapping(value = "/restaurant/{id}")
    public @ResponseBody Restaurant getRestaurantById(@PathVariable int id) {
        return restaurantRepository.findById(id).orElse(null);
    }
    
    @GetMapping(value = "/allCuisines")
    public @ResponseBody Iterable<Cuisine> getAllCuisines() {
        return cuisineRepo.findAll();
    }
    
    @GetMapping(value = "/cuisine/{id}")
    public @ResponseBody Cuisine getCuisineById(@PathVariable int id) {
        return cuisineRepo.findById(id).orElse(null);
    }

    // ==================== POST (Create) ====================
    
    @PostMapping(value = "/createCuisine")
    public @ResponseBody Cuisine createCuisine(@RequestBody String info) {
        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);
        
        Cuisine cuisine = new Cuisine();
        cuisine.setName(properties.getProperty("name"));
        cuisine.setPrice(Double.valueOf(properties.getProperty("price")));
        cuisine.setSpicy(Boolean.parseBoolean(properties.getProperty("spicy")));
        cuisine.setVegan(Boolean.parseBoolean(properties.getProperty("vegan")));
        
        int restaurantId = Integer.parseInt(properties.getProperty("restaurantId"));
        cuisine.setRestaurant(restaurantRepository.getReferenceById(restaurantId));
        
        cuisineRepo.save(cuisine);
        return cuisine;
    }

    // ==================== PUT (Update) ====================
    
    @PutMapping(value = "/updateCuisine/{id}")
    public @ResponseBody Cuisine updateCuisine(@PathVariable int id, @RequestBody String info) {
        Cuisine cuisine = cuisineRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cuisine not found with id: " + id));
        
        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);
        
        if (properties.getProperty("name") != null) {
            cuisine.setName(properties.getProperty("name"));
        }
        if (properties.getProperty("price") != null) {
            cuisine.setPrice(Double.valueOf(properties.getProperty("price")));
        }
        if (properties.getProperty("spicy") != null) {
            cuisine.setSpicy(Boolean.parseBoolean(properties.getProperty("spicy")));
        }
        if (properties.getProperty("vegan") != null) {
            cuisine.setVegan(Boolean.parseBoolean(properties.getProperty("vegan")));
        }
        
        cuisineRepo.save(cuisine);
        return cuisine;
    }

    // ==================== DELETE ====================
    
    @DeleteMapping(value = "/deleteCuisine/{id}")
    public @ResponseBody String deleteCuisine(@PathVariable int id) {
        cuisineRepo.deleteById(id);
        return "Cuisine deleted successfully";
    }
}
