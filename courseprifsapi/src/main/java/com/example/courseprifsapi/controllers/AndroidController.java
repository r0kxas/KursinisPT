package com.example.courseprifsapi.controllers;

import com.example.courseprifsapi.model.*;
import com.example.courseprifsapi.model.dto.CuisineDTO;
import com.example.courseprifsapi.model.dto.OrderDTO;
import com.example.courseprifsapi.model.dto.UserDTO;
import com.example.courseprifsapi.repos.*;
import com.example.courseprifsapi.utils.LocalDateAdapter;
import com.example.courseprifsapi.utils.LocalDateTimeAdapter;
import com.example.courseprifsapi.utils.LocalTimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.courseprifsapi.model.dto.RestaurantDTO;
import java.util.stream.Collectors;
import java.util.ArrayList;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Properties;

@RestController
@CrossOrigin
public class AndroidController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BasicUserRepository basicUserRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private CuisineRepo cuisineRepo;


    @Autowired
    private OrdersRepo ordersRepo;

    @Autowired
    private ChatRepo chatRepo;

    @Autowired
    private ReviewRepo reviewRepo;

    // Helper method to create Gson with all time adapters
    private Gson createGsonWithAdapters() {
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter());
        builder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
        builder.registerTypeAdapter(LocalTime.class, new LocalTimeAdapter());
        return builder.create();
    }

    // ========== USER AUTHENTICATION ==========

    @PostMapping("/validateUser")
    public @ResponseBody String validateUser(@RequestBody String info) {
        Gson gson = new Gson();
        Properties props = gson.fromJson(info, Properties.class);

        String login = props.getProperty("login");
        String password = props.getProperty("password");

        // Get user by login only
        User user = userRepository.findByLogin(login);

        if (user != null) {
            // ✅ CHECK HASHED PASSWORD!
            if (org.mindrot.jbcrypt.BCrypt.checkpw(password, user.getPassword())) {
                // Convert to DTO
                String address = null;
                if (user instanceof BasicUser) {
                    address = ((BasicUser) user).getAddress();
                } else if (user instanceof Restaurant) {
                    address = ((Restaurant) user).getAddress();
                } else if (user instanceof Driver) {
                    address = ((Driver) user).getAddress();
                }

                UserDTO userDTO = new UserDTO(
                        user.getId(),
                        user.getLogin(),
                        user.getName(),
                        user.getSurname(),
                        user.getPhoneNumber(),
                        address,
                        user.getClass().getSimpleName(),
                        user.getDateCreated()
                );

                return createGsonWithAdapters().toJson(userDTO);
            }
        }
        return "";
    }

    // ========== USER REGISTRATION ==========

    @PostMapping("/insertBasic")
    public @ResponseBody String insertBasicUser(@RequestBody String info) {
        System.out.println("=== RECEIVED REGISTRATION REQUEST ===");
        System.out.println("Data: " + info);

        Gson gson = createGsonWithAdapters();

        try {
            BasicUser client = gson.fromJson(info, BasicUser.class);

            System.out.println("Parsed user: " + client.getLogin());

            // ✅ HASH PASSWORD!
            String hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw(
                    client.getPassword(),
                    org.mindrot.jbcrypt.BCrypt.gensalt()
            );
            client.setPassword(hashedPassword);

            // Set defaults
            client.setAdmin(false);
            client.setDateCreated(LocalDateTime.now());
            client.setDateUpdated(LocalDateTime.now());

            System.out.println("Saving to database...");

            // Save to database
            BasicUser saved = basicUserRepository.save(client);

            System.out.println("SAVED! User ID: " + saved.getId());

            JsonObject response = new JsonObject();
            response.addProperty("id", saved.getId());
            response.addProperty("login", saved.getLogin());
            response.addProperty("message", "User registered successfully");

            return response.toString();

        } catch (Exception e) {
            System.out.println("ERROR during registration:");
            e.printStackTrace();

            JsonObject error = new JsonObject();
            error.addProperty("error", e.getMessage());
            return error.toString();
        }
    }

    // ========== RESTAURANTS ==========



    @GetMapping("/allRestaurants")
    public String getAllRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findAll();

        // Convert to DTO to avoid circular references
        List<RestaurantDTO> dtos = restaurants.stream()
                .map(r -> new RestaurantDTO(
                        r.getId(),
                        r.getName(),
                        r.getAddress(),
                        r.getPhoneNumber()
                ))
                .collect(Collectors.toList());

        Gson gson = createGsonWithAdapters();
        return gson.toJson(dtos);
    }

    @GetMapping("/getMenuRestaurant/{id}")
    public @ResponseBody String getMenuForRestaurant(@PathVariable int id) {
        List<CuisineDTO> menu = cuisineRepo.getMenuDTOByRestaurantId(id); // ✅ DTO!
        return createGsonWithAdapters().toJson(menu);
    }

    @GetMapping("/restaurant/{id}/menu")
    public String getRestaurantMenu(@PathVariable int id) {
        List<CuisineDTO> menu = cuisineRepo.getMenuDTOByRestaurantId(id); // ✅ DTOs!
        Gson gson = new Gson();
        return gson.toJson(menu);
    }

    // ========== ORDERS ==========

    @PostMapping("/createOrder")
    public @ResponseBody String createOrder(@RequestBody String info) {
        System.out.println("=== CREATE ORDER REQUEST ===");
        System.out.println("Data: " + info);

        Gson gson = createGsonWithAdapters();

        try {
            JsonObject jsonObject = gson.fromJson(info, JsonObject.class);

            int userId = jsonObject.get("userId").getAsInt();
            int restaurantId = jsonObject.get("restaurantId").getAsInt();

            System.out.println("Looking for user ID: " + userId);
            BasicUser buyer = basicUserRepository.findById(userId).orElse(null);
            System.out.println("Found buyer: " + (buyer != null ? buyer.getLogin() : "NULL"));

            System.out.println("Looking for restaurant ID: " + restaurantId);
            Restaurant restaurant = restaurantRepository.findById(restaurantId).orElse(null);
            System.out.println("Found restaurant: " + (restaurant != null ? restaurant.getName() : "NULL"));

            if (buyer == null || restaurant == null) {
                JsonObject error = new JsonObject();
                error.addProperty("error", "User or Restaurant not found");
                System.out.println("ERROR: buyer=" + (buyer != null) + ", restaurant=" + (restaurant != null));
                return error.toString();
            }

            // Parse items array
            List<Cuisine> cuisineList = new ArrayList<>();
            double totalPrice = 0.0;

            if (jsonObject.has("items")) {
                var itemsArray = jsonObject.getAsJsonArray("items");

                for (int i = 0; i < itemsArray.size(); i++) {
                    JsonObject item = itemsArray.get(i).getAsJsonObject();
                    int cuisineId = item.get("cuisineId").getAsInt();
                    int quantity = item.get("quantity").getAsInt();

                    Cuisine cuisine = cuisineRepo.findById(cuisineId).orElse(null);
                    if (cuisine != null) {
                        cuisineList.add(cuisine);
                        totalPrice += cuisine.getPrice() * quantity;
                    }
                }
            }

            // Generate order name
            String orderName = "Order #" + System.currentTimeMillis();

            FoodOrder order = new FoodOrder();
            order.setName(orderName);
            order.setPrice(totalPrice);
            order.setBuyer(buyer);
            order.setRestaurant(restaurant);
            order.setOrderStatus(OrderStatus.PENDING);
            order.setDateCreated(LocalDate.now());
            order.setCuisineList(cuisineList);

            FoodOrder saved = ordersRepo.save(order);

            System.out.println("Order created with ID: " + saved.getId());

            JsonObject response = new JsonObject();
            response.addProperty("id", saved.getId());
            response.addProperty("message", "Order created successfully");

            return response.toString();

        } catch (Exception e) {
            System.out.println("ERROR creating order:");
            e.printStackTrace();

            JsonObject error = new JsonObject();
            error.addProperty("error", e.getMessage());
            return error.toString();
        }
    }

    @GetMapping("/getOrderByUser/{userId}")
    public @ResponseBody String getOrdersByUser(@PathVariable int userId) {
        BasicUser user = basicUserRepository.findById(userId).orElse(null);
        if (user != null) {
            List<FoodOrder> orders = ordersRepo.findByBuyer(user);

            // ✅ Convert to DTOs
            List<OrderDTO> orderDTOs = orders.stream()
                    .map(order -> new OrderDTO(
                            order.getId(),
                            order.getName(),
                            order.getPrice(),
                            order.getOrderStatus(),
                            order.getDateCreated(),
                            order.getRestaurant() != null ? order.getRestaurant().getName() : "N/A",
                            order.getCuisineList() != null ?
                                    order.getCuisineList().stream()
                                            .map(c -> c.getName())
                                            .collect(Collectors.toList())
                                    : new ArrayList<>()
                    ))
                    .collect(Collectors.toList());

            return createGsonWithAdapters().toJson(orderDTOs);
        }
        return "[]";
    }

    // ========== CHAT / MESSAGES ==========

    @GetMapping("/getMessagesForOrder/{orderId}")
    public @ResponseBody String getMessagesForOrder(@PathVariable int orderId) {
        FoodOrder order = ordersRepo.findById(orderId).orElse(null);
        if (order != null && order.getChat() != null) {
            List<Review> messages = reviewRepo.findByChat(order.getChat());
            return createGsonWithAdapters().toJson(messages);
        }
        return "[]";
    }

    @PostMapping("/sendMessage")
    public @ResponseBody String sendMessage(@RequestBody String info) {
        System.out.println("=== SEND MESSAGE REQUEST ===");
        System.out.println("Data: " + info);

        Gson gson = createGsonWithAdapters();

        try {
            JsonObject jsonObject = gson.fromJson(info, JsonObject.class);

            int userId = jsonObject.get("userId").getAsInt();
            int orderId = jsonObject.get("orderId").getAsInt();
            String messageText = jsonObject.get("messageText").getAsString();

            User user = userRepository.findById(userId).orElse(null);
            FoodOrder order = ordersRepo.findById(orderId).orElse(null);

            if (user == null || order == null) {
                JsonObject error = new JsonObject();
                error.addProperty("error", "User or Order not found");
                return error.toString();
            }

            // Get or create chat
            Chat chat = order.getChat();
            if (chat == null) {
                chat = new Chat("Chat for order " + order.getName(), order);
                chatRepo.save(chat);
                order.setChat(chat);
                ordersRepo.save(order);
            }

            // Create and save message
            Review message = new Review(messageText, user, chat);
            reviewRepo.save(message);

            System.out.println("Message saved with ID: " + message.getId());

            JsonObject response = new JsonObject();
            response.addProperty("id", message.getId());
            response.addProperty("message", "Message sent successfully");

            return response.toString();

        } catch (Exception e) {
            System.out.println("ERROR sending message:");
            e.printStackTrace();

            JsonObject error = new JsonObject();
            error.addProperty("error", e.getMessage());
            return error.toString();
        }
    }
}