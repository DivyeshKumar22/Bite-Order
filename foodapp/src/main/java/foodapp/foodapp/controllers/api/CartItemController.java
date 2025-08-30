package foodapp.foodapp.controllers.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import foodapp.foodapp.CartItemService;
import foodapp.foodapp.entity.CartItem;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CartItemController {

    @Autowired
    private CartItemService cartService;

    // Add food item to cart
    @PostMapping("/cart/add")
    public ResponseEntity<Object> addToCart(
            @RequestParam String userMobileNumber,
            @RequestParam Long foodItemId,
            @RequestParam String foodName,
            @RequestParam int quantity,
            @RequestParam(required = false) String adminId // Change to String
    ) {
        // Convert adminId to Long manually
        Long adminIdLong = null;
        if (adminId != null && !adminId.trim().isEmpty() && !adminId.equalsIgnoreCase("null")) {
            try {
                adminIdLong = Long.parseLong(adminId);
            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest().body(new HashMap<String, String>() {
                    {
                        put("error", "Invalid adminId format.");
                    }
                });
            }
        }
        cartService.addFoodToCart(userMobileNumber, foodItemId, quantity, adminIdLong);


        return ResponseEntity.ok().body(new HashMap<String, String>() {
            {
                put("message", "Item added to cart.");
            }
        });
    }

    // Get user's cart items
    @GetMapping("/cart")
    public ResponseEntity<List<CartItem>> getCart(@RequestParam String userMobileNumber) {
        List<CartItem> cartItems = cartService.getCartByUser(userMobileNumber);

        // Return empty array if the cart is empty
        if (cartItems.isEmpty()) {
            return ResponseEntity.ok().body(List.of());
        }
        return ResponseEntity.ok(cartItems);
    }

    @DeleteMapping("/cart/{foodItemId}")
    public ResponseEntity<Object> removeCartItem(
            @PathVariable Long foodItemId) {
        cartService.removeCartItem(foodItemId);

        // Return a success message after removal
        HashMap<String, String> response = new HashMap<>();
        response.put("message", "Item removed from cart.");
        return ResponseEntity.ok().body(response);
    }

    @PutMapping("/cart/updateQuantity")
    public ResponseEntity<Object> updateQuantity(
            @RequestParam Long foodItemId,
            @RequestParam String userMobileNumber,
            @RequestParam Integer quantity) {
        cartService.updateCartItemQuantity(userMobileNumber, foodItemId, quantity);

        // Prepare success response
        HashMap<String, String> response = new HashMap<>();
        response.put("message", "Quantity updated successfully.");
        return ResponseEntity.ok(response);

    }

    @DeleteMapping("/cart")
    public ResponseEntity<Object> removeAllItemsFromCart(@RequestParam String userMobileNumber) {
        cartService.removeAllCartItems(userMobileNumber);
        return ResponseEntity.ok().body(new HashMap<String, String>() {
            {
                put("message", "All items removed from cart.");
            }
        });
    }

}
