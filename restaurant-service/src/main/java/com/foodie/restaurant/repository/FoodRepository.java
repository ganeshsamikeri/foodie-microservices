package com.foodie.restaurant.repository;

import com.foodie.restaurant.model.Food;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {
    List<Food> findByRestaurantId(Long restaurantId);
    List<Food> findByRestaurantIdAndAvailableTrue(Long restaurantId);
}
