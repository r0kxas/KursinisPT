package com.example.courseprifsapi.controllers;

import com.example.courseprifsapi.model.*;
import com.example.courseprifsapi.repos.*;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Properties;

@RestController
@RequestMapping("/client")
public class ClientController {

    @Autowired
    private BasicUserRepository basicUserRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrdersRepo ordersRepo;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private CuisineRepo cuisineRepo;

    @Autowired
    private ChatRepo chatRepo;

    @Autowired
    private ReviewRepo reviewRepo;

    // ==================== CREATE ====================

    /**
     * Registruoti naują klientą
     * POST /client/register
     */
    @PostMapping("/register")
    public @ResponseBody String registerClient(@RequestBody String info) {
        Gson gson = new Gson();
        Properties props = gson.fromJson(info, Properties.class);

        BasicUser client = new BasicUser();
        client.setLogin(props.getProperty("login"));
        client.setPassword(props.getProperty("password"));
        client.setName(props.getProperty("name"));
        client.setSurname(props.getProperty("surname"));
        client.setPhoneNumber(props.getProperty("phoneNumber"));
        client.setAddress(props.getProperty("address"));
        client.setAdmin(false);  // 👈 PRIDĖK ČIA!

        basicUserRepository.save(client);

        JsonObject response = new JsonObject();
        response.addProperty("id", client.getId());
        response.addProperty("login", client.getLogin());
        response.addProperty("name", client.getName());
        response.addProperty("userType", "BasicUser");
        response.addProperty("message", "Client registered successfully");

        return gson.toJson(response);
    }

    /**
     * Klientas sukuria užsakymą
     * POST /client/createOrder
     */
    @PostMapping("/createOrder")
    public @ResponseBody String createOrder(@RequestBody String info) {
        Gson gson = new Gson();
        Properties props = gson.fromJson(info, Properties.class);

        FoodOrder order = new FoodOrder();
        order.setName(props.getProperty("name"));
        order.setPrice(Double.valueOf(props.getProperty("price")));
        order.setOrderStatus(OrderStatus.PENDING);
        order.setDateCreated(LocalDate.now());

        int clientId = Integer.parseInt(props.getProperty("clientId"));
        order.setBuyer(basicUserRepository.getReferenceById(clientId));

        int restaurantId = Integer.parseInt(props.getProperty("restaurantId"));
        order.setRestaurant(restaurantRepository.getReferenceById(restaurantId));

        ordersRepo.save(order);

        JsonObject response = new JsonObject();
        response.addProperty("orderId", order.getId());
        response.addProperty("message", "Order created successfully");
        response.addProperty("status", "PENDING");

        return gson.toJson(response);
    }

    // ==================== READ ====================

    /**
     * Gauti visus klientus
     * GET /client/all
     */
    @GetMapping("/all")
    public @ResponseBody Iterable<BasicUser> getAllClients() {
        return basicUserRepository.findAll();
    }

    /**
     * Gauti klientą pagal ID
     * GET /client/{id}
     */
    @GetMapping("/{id}")
    public @ResponseBody BasicUser getClientById(@PathVariable int id) {
        return basicUserRepository.findById(id).orElse(null);
    }

    /**
     * Kliento prisijungimas
     * POST /client/login
     */
    @PostMapping("/login")
    public @ResponseBody String loginClient(@RequestBody String info) {
        Gson gson = new Gson();
        Properties props = gson.fromJson(info, Properties.class);

        User user = userRepository.getUserByLoginAndPassword(
                props.getProperty("login"),
                props.getProperty("password")
        );

        if (user != null && user instanceof BasicUser && !(user instanceof Driver)) {
            BasicUser client = (BasicUser) user;
            JsonObject response = new JsonObject();
            response.addProperty("id", client.getId());
            response.addProperty("userType", "BasicUser");
            response.addProperty("login", client.getLogin());
            response.addProperty("name", client.getName());
            response.addProperty("surname", client.getSurname());
            response.addProperty("phoneNumber", client.getPhoneNumber());
            response.addProperty("address", client.getAddress());
            return gson.toJson(response);
        }
        return null;
    }

    /**
     * Gauti kliento užsakymus
     * GET /client/myOrders/{clientId}
     */
    @GetMapping("/myOrders/{clientId}")
    public @ResponseBody Iterable<FoodOrder> getClientOrders(@PathVariable int clientId) {
        return ordersRepo.getFoodOrdersByBuyer_Id(clientId);
    }

    /**
     * Gauti visus restoranus (klientui parodyti)
     * GET /client/restaurants
     */
    @GetMapping("/restaurants")
    public @ResponseBody Iterable<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    /**
     * Gauti restorano meniu
     * GET /client/menu/{restaurantId}
     */
    @GetMapping("/menu/{restaurantId}")
    public @ResponseBody Iterable<Cuisine> getRestaurantMenu(@PathVariable int restaurantId) {
        return cuisineRepo.getCuisineByRestaurantId(restaurantId);
    }

    /**
     * Gauti užsakymo informaciją
     * GET /client/order/{orderId}
     */
    @GetMapping("/order/{orderId}")
    public @ResponseBody FoodOrder getOrderDetails(@PathVariable int orderId) {
        return ordersRepo.findById(orderId).orElse(null);
    }

    /**
     * Gauti užsakymo chat žinutes
     * GET /client/orderMessages/{orderId}
     */
    @GetMapping("/orderMessages/{orderId}")
    public @ResponseBody Iterable<Review> getOrderMessages(@PathVariable int orderId) {
        Chat chat = chatRepo.getChatByFoodOrder_Id(orderId);
        if (chat == null) {
            return List.of();
        }
        return reviewRepo.getReviewsByChat_Id(chat.getId());
    }

    // ==================== UPDATE ====================

    /**
     * Atnaujinti kliento duomenis
     * PUT /client/update/{id}
     */
    @PutMapping("/update/{id}")
    public @ResponseBody BasicUser updateClient(@PathVariable int id, @RequestBody String info) {
        BasicUser client = basicUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found with id: " + id));

        Gson gson = new Gson();
        Properties props = gson.fromJson(info, Properties.class);

        if (props.getProperty("name") != null) {
            client.setName(props.getProperty("name"));
        }
        if (props.getProperty("surname") != null) {
            client.setSurname(props.getProperty("surname"));
        }
        if (props.getProperty("phoneNumber") != null) {
            client.setPhoneNumber(props.getProperty("phoneNumber"));
        }
        if (props.getProperty("address") != null) {
            client.setAddress(props.getProperty("address"));
        }
        if (props.getProperty("password") != null) {
            client.setPassword(props.getProperty("password"));
        }

        basicUserRepository.save(client);
        return client;
    }

    /**
     * Klientas siunčia žinutę prie užsakymo
     * POST /client/sendMessage
     */
    @PostMapping("/sendMessage")
    public @ResponseBody String sendMessage(@RequestBody String info) {
        Gson gson = new Gson();
        Properties props = gson.fromJson(info, Properties.class);

        int orderId = Integer.parseInt(props.getProperty("orderId"));
        int clientId = Integer.parseInt(props.getProperty("clientId"));
        String messageText = props.getProperty("messageText");

        FoodOrder order = ordersRepo.getReferenceById(orderId);

        // Sukurti chat jei nėra
        if (order.getChat() == null) {
            Chat chat = new Chat("Chat for order " + orderId, order);
            order.setChat(chat);
            chatRepo.save(chat);
            ordersRepo.save(order);
        }

        BasicUser client = basicUserRepository.getReferenceById(clientId);
        Review message = new Review(messageText, client, order.getChat());
        reviewRepo.save(message);

        JsonObject response = new JsonObject();
        response.addProperty("message", "Message sent successfully");

        return gson.toJson(response);
    }

    // ==================== DELETE ====================

    /**
     * Ištrinti klientą
     * DELETE /client/delete/{id}
     */
    @DeleteMapping("/delete/{id}")
    public @ResponseBody String deleteClient(@PathVariable int id) {
        if (basicUserRepository.existsById(id)) {
            basicUserRepository.deleteById(id);
            return "{\"message\": \"Client deleted successfully\"}";
        }
        return "{\"error\": \"Client not found\"}";
    }

    /**
     * Klientas atšaukia užsakymą (jei dar PENDING)
     * DELETE /client/cancelOrder/{orderId}
     */
    @DeleteMapping("/cancelOrder/{orderId}")
    public @ResponseBody String cancelOrder(@PathVariable int orderId) {
        FoodOrder order = ordersRepo.findById(orderId).orElse(null);

        if (order == null) {
            return "{\"error\": \"Order not found\"}";
        }

        if (order.getOrderStatus() == OrderStatus.PENDING) {
            ordersRepo.deleteById(orderId);
            return "{\"message\": \"Order cancelled successfully\"}";
        }

        return "{\"error\": \"Cannot cancel order - already being processed\"}";
    }
}
