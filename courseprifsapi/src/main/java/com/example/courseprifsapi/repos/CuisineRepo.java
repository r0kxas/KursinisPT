package com.example.courseprifsapi.repos;

import com.example.courseprifsapi.model.Cuisine;
import com.example.courseprifsapi.model.Restaurant;
import com.example.courseprifsapi.model.dto.CuisineDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CuisineRepo extends JpaRepository<Cuisine, Integer> {
    // For old code
    List<Cuisine> findByRestaurant(Restaurant restaurant);

    // For ClientController - returns full Cuisine entities
    @Query("SELECT c FROM Cuisine c WHERE c.restaurant.id = :restaurantId")
    List<Cuisine> getCuisineByRestaurantId(@Param("restaurantId") int restaurantId);

    // For AndroidController - returns DTO (no circular refs)
    @Query("SELECT new com.example.courseprifsapi.model.dto.CuisineDTO(c.id, c.name, c.price, c.spicy, c.vegan) FROM Cuisine c WHERE c.restaurant.id = :restaurantId")
    List<CuisineDTO> getMenuDTOByRestaurantId(@Param("restaurantId") int restaurantId);
}