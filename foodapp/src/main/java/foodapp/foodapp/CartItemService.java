package foodapp.foodapp;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import foodapp.foodapp.entity.CartItem;
import foodapp.foodapp.entity.FoodItem;
import foodapp.foodapp.repository.CartItemRepository;
import foodapp.foodapp.repository.FoodItemRepository;

@Service
public class CartItemService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private FoodItemRepository foodItemRepository;

    // Method to add food to the cart for a specific user
    // public void addFoodToCart(String userMobileNumber, Long foodItemId, String
    // foodName, int quantity,Long adminId) {
    // // Fetch the food item from the food item repository
    // FoodItem foodItem = foodItemRepository.findById(foodItemId)
    // .orElseThrow(() -> new RuntimeException("Food item not found"));

    // // Check if the food item already exists in the user's cart
    // CartItem cartItem =
    // cartItemRepository.findByUserMobileNumberAndFoodItemId(userMobileNumber,
    // foodItemId);
    // if (cartItem != null) {
    // // If the item is already in the cart, update the quantity
    // cartItem.setQuantity(cartItem.getQuantity() + quantity);
    // cartItemRepository.save(cartItem);
    // } else {
    // // Otherwise, create a new cart entry
    // CartItem newCartItem = new CartItem();
    // newCartItem.setUserMobileNumber(userMobileNumber);
    // newCartItem.setFoodItemId(foodItemId);
    // newCartItem.setQuantity(quantity);
    // newCartItem.setPrice(foodItem.getPrice());
    // newCartItem.setName(foodName); // Assuming FoodItem has a price
    // newCartItem.setAdminId(adminId);
    // cartItemRepository.save(newCartItem);
    // }
    // }
    @Autowired
    private RestTemplate restTemplate;
    private static final String OWNER_API = "http://localhost:8070/api/users/items/{id}";


    public void addFoodToCart(String userMobileNumber, Long foodItemId, int quantity, Long adminId) {
        // ✅ Fetch food item from owner app instead of local DB
        FoodItem foodItem = restTemplate.getForObject(OWNER_API, FoodItem.class, foodItemId);
        if (foodItem == null) {
            throw new RuntimeException("Food item not found in owner service");
        }

        CartItem cartItem = cartItemRepository.findByUserMobileNumberAndFoodItemId(userMobileNumber, foodItemId);

        if (cartItem != null) {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            cartItemRepository.save(cartItem);
        } else {
            CartItem newCartItem = new CartItem();
            newCartItem.setUserMobileNumber(userMobileNumber);
            newCartItem.setFoodItemId(foodItemId);
            newCartItem.setQuantity(quantity);
            newCartItem.setPrice(foodItem.getPrice());
            newCartItem.setName(foodItem.getName());
            newCartItem.setAdminId(adminId);
            cartItemRepository.save(newCartItem);
        }
    }

    public void updateCartItemQuantity(String userMobileNumber, Long foodItemId, int newQuantity) {
        CartItem cartItem = cartItemRepository.findByUserMobileNumberAndFoodItemId(userMobileNumber, foodItemId);
        if (cartItem != null && newQuantity > 0) {
            cartItem.setQuantity(newQuantity);
            cartItemRepository.save(cartItem);
        }
    }

    public void removeCartItem(Long itemId) {
        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        cartItemRepository.delete(cartItem);
    }

    public void removeAllCartItems(String userMobileNumber) {
        List<CartItem> cartItems = cartItemRepository.findByUserMobileNumber(userMobileNumber);
        cartItemRepository.deleteAll(cartItems);
    }

    // Method to get the cart for a user
    public List<CartItem> getCartByUser(String userMobileNumber) {
        return cartItemRepository.findByUserMobileNumber(userMobileNumber);
    }
}
