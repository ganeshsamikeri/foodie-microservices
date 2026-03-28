package com.foodie.restaurant.service;

import com.foodie.restaurant.model.Food;
import com.foodie.restaurant.model.Restaurant;
import com.foodie.restaurant.repository.FoodRepository;
import com.foodie.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final FoodRepository foodRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
                             FoodRepository foodRepository) {
        this.restaurantRepository = restaurantRepository;
        this.foodRepository = foodRepository;
    }

    public List<Restaurant> getAllActive() {
        return restaurantRepository.findByActiveTrue();
    }

    public Restaurant getById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found: " + id));
    }

    public Restaurant save(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }

    public void delete(Long id) {
        Restaurant r = getById(id);
        r.setActive(false);
        restaurantRepository.save(r);
    }

    public List<Food> getMenu(Long restaurantId) {
        return foodRepository.findByRestaurantIdAndAvailableTrue(restaurantId);
    }

    public Food addMenuItem(Long restaurantId, Food food) {
        Restaurant restaurant = getById(restaurantId);
        food.setRestaurant(restaurant);
        return foodRepository.save(food);
    }

    public Food updateMenuItem(Long restaurantId, Long itemId, Food updated) {
        Food food = foodRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Food item not found: " + itemId));
        food.setName(updated.getName());
        food.setPrice(updated.getPrice());
        food.setDescription(updated.getDescription());
        food.setCategory(updated.getCategory());
        food.setImage(updated.getImage());
        food.setAvailable(updated.isAvailable());
        return foodRepository.save(food);
    }

    public void deleteMenuItem(Long itemId) {
        Food food = foodRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Food item not found: " + itemId));
        food.setAvailable(false);
        foodRepository.save(food);
    }
}
