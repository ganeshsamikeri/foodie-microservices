package com.foodie.restaurant.controller;

import com.foodie.restaurant.model.Food;
import com.foodie.restaurant.model.Restaurant;
import com.foodie.restaurant.service.RestaurantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // ✅ PUBLIC — get all active restaurants
    @GetMapping
    public List<Restaurant> getAllRestaurants() {
        return restaurantService.getAllActive();
    }

    // ✅ PUBLIC — get restaurant by id
    @GetMapping("/{id}")
    public Restaurant getRestaurant(@PathVariable Long id) {
        return restaurantService.getById(id);
    }

    // ✅ ADMIN — create restaurant
    @PostMapping
    public Restaurant createRestaurant(@RequestBody Restaurant restaurant,
                                       @RequestHeader("X-Auth-Role") String role) {
        if (!"ADMIN".equals(role)) throw new RuntimeException("Access denied");
        return restaurantService.save(restaurant);
    }

    // ✅ ADMIN — update restaurant
    @PutMapping("/{id}")
    public Restaurant updateRestaurant(@PathVariable Long id,
                                       @RequestBody Restaurant restaurant,
                                       @RequestHeader("X-Auth-Role") String role) {
        if (!"ADMIN".equals(role)) throw new RuntimeException("Access denied");
        restaurant.setId(id);
        return restaurantService.save(restaurant);
    }

    // ✅ ADMIN — soft delete restaurant
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRestaurant(@PathVariable Long id,
                                                   @RequestHeader("X-Auth-Role") String role) {
        if (!"ADMIN".equals(role)) throw new RuntimeException("Access denied");
        restaurantService.delete(id);
        return ResponseEntity.ok("Restaurant deactivated");
    }

    // ✅ PUBLIC — get menu for restaurant
    @GetMapping("/{id}/menu")
    public List<Food> getMenu(@PathVariable Long id) {
        return restaurantService.getMenu(id);
    }

    // ✅ ADMIN — add menu item
    @PostMapping("/{id}/menu/items")
    public Food addMenuItem(@PathVariable Long id,
                            @RequestBody Food food,
                            @RequestHeader("X-Auth-Role") String role) {
        if (!"ADMIN".equals(role)) throw new RuntimeException("Access denied");
        return restaurantService.addMenuItem(id, food);
    }

    // ✅ ADMIN — update menu item
    @PutMapping("/{id}/menu/items/{itemId}")
    public Food updateMenuItem(@PathVariable Long id,
                               @PathVariable Long itemId,
                               @RequestBody Food food,
                               @RequestHeader("X-Auth-Role") String role) {
        if (!"ADMIN".equals(role)) throw new RuntimeException("Access denied");
        return restaurantService.updateMenuItem(id, itemId, food);
    }

    // ✅ ADMIN — soft delete menu item
    @DeleteMapping("/{id}/menu/items/{itemId}")
    public ResponseEntity<String> deleteMenuItem(@PathVariable Long id,
                                                 @PathVariable Long itemId,
                                                 @RequestHeader("X-Auth-Role") String role) {
        if (!"ADMIN".equals(role)) throw new RuntimeException("Access denied");
        restaurantService.deleteMenuItem(itemId);
        return ResponseEntity.ok("Menu item removed");
    }
}
