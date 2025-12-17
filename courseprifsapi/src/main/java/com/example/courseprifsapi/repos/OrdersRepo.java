package com.example.courseprifsapi.repos;

import com.example.courseprifsapi.model.FoodOrder;
import com.example.courseprifsapi.model.BasicUser;
import com.example.courseprifsapi.model.OrderStatus;
import com.example.courseprifsapi.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OrdersRepo extends JpaRepository<FoodOrder, Integer> {

    // Find orders by buyer (BasicUser)
    List<FoodOrder> findByBuyer(BasicUser buyer);

    // Find orders by buyer ID
    @Query("SELECT o FROM FoodOrder o WHERE o.buyer.id = :buyerId")
    List<FoodOrder> getFoodOrdersByBuyer_Id(@Param("buyerId") int buyerId);

    // Find orders by order status
    List<FoodOrder> findByOrderStatus(OrderStatus status);

    // Find orders by multiple order statuses
    List<FoodOrder> getFoodOrdersByOrderStatusIn(List<OrderStatus> statuses);

    // Find orders by restaurant
    List<FoodOrder> findByRestaurant(Restaurant restaurant);

    // Find orders by buyer and order status
    List<FoodOrder> findByBuyerAndOrderStatus(BasicUser buyer, OrderStatus status);

    // Find orders by restaurant and order status
    List<FoodOrder> findByRestaurantAndOrderStatus(Restaurant restaurant, OrderStatus status);

    // Find orders created on a specific date
    List<FoodOrder> findByDateCreated(LocalDate dateCreated);

    // Find orders created between dates
    List<FoodOrder> findByDateCreatedBetween(LocalDate startDate, LocalDate endDate);
}