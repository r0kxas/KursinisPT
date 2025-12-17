package com.example.courseprifsapi.controllers;

import com.example.courseprifsapi.model.Driver;
import com.example.courseprifsapi.model.OrderStatus;
import com.example.courseprifsapi.model.FoodOrder;
import com.example.courseprifsapi.repos.DriverRepository;
import com.example.courseprifsapi.repos.OrdersRepo;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/driver")
@CrossOrigin
public class DriverController {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private OrdersRepo ordersRepo;

    // ========== AUTHENTICATION ==========

    @PostMapping("/login")
    public Driver login(@RequestBody Driver driver) {
        List<Driver> drivers = driverRepository.findAll();
        for (Driver d : drivers) {
            if (d.getLogin().equals(driver.getLogin()) &&
                    d.getPassword().equals(driver.getPassword())) {
                return d;
            }
        }
        return null;
    }

    // ========== CRUD OPERATIONS ==========

    @PostMapping("/register")
    public Driver registerDriver(@RequestBody Driver driver) {
        return driverRepository.save(driver);
    }

    @GetMapping("/all")
    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    @GetMapping("/{id}")
    public Driver getDriverById(@PathVariable int id) {
        return driverRepository.findById(id).orElse(null);
    }

    @PutMapping("/update/{id}")
    public Driver updateDriver(@PathVariable int id, @RequestBody Driver driver) {
        driver.setId(id);
        return driverRepository.save(driver);
    }

    @DeleteMapping("/delete/{id}")
    public String deleteDriver(@PathVariable int id) {
        driverRepository.deleteById(id);
        return "Driver deleted";
    }

    // ========== DELIVERY OPERATIONS ==========

    @GetMapping("/availableOrders")
    public List<FoodOrder> getAvailableOrders() {
        // Orders ready for pickup (SEEN_BY_STAFF status)
        return ordersRepo.getFoodOrdersByOrderStatusIn(
                Arrays.asList(OrderStatus.SEEN_BY_STAFF, OrderStatus.PENDING)
        );
    }

    @GetMapping("/myDeliveries/{driverId}")
    public List<FoodOrder> getMyDeliveries(@PathVariable int driverId) {
        // TODO: Add driver field to FoodOrder model
        // For now, return orders in delivery status
        return ordersRepo.findByOrderStatus(OrderStatus.IN_DELIVERY);
    }

    @PostMapping("/pickupOrder")
    public FoodOrder pickupOrder(@RequestBody String info) {
        Gson gson = new Gson();
        // Expected JSON: {"orderId": 123, "driverId": 456}
        var json = gson.fromJson(info, java.util.Map.class);
        int orderId = ((Double) json.get("orderId")).intValue();

        Optional<FoodOrder> orderOpt = ordersRepo.findById(orderId);
        if (orderOpt.isPresent()) {
            FoodOrder order = orderOpt.get();
            order.setOrderStatus(OrderStatus.IN_DELIVERY);
            // TODO: Set driver when field is added to FoodOrder
            return ordersRepo.save(order);
        }
        return null;
    }

    @PostMapping("/completeDelivery")
    public FoodOrder completeDelivery(@RequestBody String info) {
        Gson gson = new Gson();
        var json = gson.fromJson(info, java.util.Map.class);
        int orderId = ((Double) json.get("orderId")).intValue();

        Optional<FoodOrder> orderOpt = ordersRepo.findById(orderId);
        if (orderOpt.isPresent()) {
            FoodOrder order = orderOpt.get();
            order.setOrderStatus(OrderStatus.DELIVERED);
            return ordersRepo.save(order);
        }
        return null;
    }
}