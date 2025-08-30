package foodapp.foodapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import foodapp.foodapp.entity.FoodItem;


import java.util.Optional;

import java.util.List;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    List<FoodItem> findByNameContainingIgnoreCase(String name);
    Optional<FoodItem> findById(int foodItemId);  // This is the method you're referring to
}
