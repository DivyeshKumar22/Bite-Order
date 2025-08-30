package foodapp.foodapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import foodapp.foodapp.entity.CartItem;

import java.util.List;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    // Custom query method to find a cart item by userMobileNumber and foodItemId
    CartItem findByUserMobileNumberAndFoodItemId(String userMobileNumber, Long foodItemId);

    // Custom query method to find all cart items for a specific user
    List<CartItem> findByUserMobileNumber(String userMobileNumber);
}
