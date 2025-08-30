package foodapp.foodapp;

// import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import foodapp.foodapp.Dto.AdminItemDTO;
import foodapp.foodapp.Dto.OrderRequestDTO;
import foodapp.foodapp.entity.FoodItem;
import foodapp.foodapp.repository.FoodItemRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class FoodItemService {

    @Autowired
    private FoodItemRepository foodItemRepository;

    @Autowired
    private RestTemplate restTemplate;

    // Get all food items
    public List<FoodItem> getAllFoodItems() {
        return foodItemRepository.findAll();
    }

    private static final String USER_API_ITEMS_URL = "http://localhost:8070/api/items";

    public List<FoodItem> searchFoodItems(String searchTerm) {
        List<FoodItem> matchedItems = new ArrayList<>();
        String lowerSearch = searchTerm.toLowerCase();

        try {
            // Fetch all items from user-side endpoint
            ResponseEntity<FoodItem[]> response = restTemplate.getForEntity(
                    USER_API_ITEMS_URL, FoodItem[].class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                for (FoodItem item : response.getBody()) {
                    if ((item.getName() != null && item.getName().toLowerCase().contains(lowerSearch)) ||
                            (item.getDescription() != null
                                    && item.getDescription().toLowerCase().contains(lowerSearch))) {

                        FoodItem food = new FoodItem();
                        food.setId(item.getId());
                        food.setName(item.getName());
                        food.setDescription(item.getDescription());
                        food.setPrice(item.getPrice());
                        food.setOriginalPrice(item.getOriginalPrice());
                        food.setCategory(item.getCategory());
                        food.setQuantity(item.getQuantity());
                        food.setImageUrl(item.getImageUrl());
                        food.setAdminId(item.getAdminId()); // assuming this is set in the user-side `/items` response

                        matchedItems.add(food);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch items: " + e.getMessage());
        }

        return matchedItems;
    }

    private static final String ADMIN_API_URL = "http://localhost:8070/api/users/items"; // Admin App API
    public List<AdminItemDTO> fetchItemsFromAdmin() {
        ResponseEntity<AdminItemDTO[]> response = restTemplate.getForEntity(ADMIN_API_URL, AdminItemDTO[].class);

        AdminItemDTO[] itemsArray = response.getBody();

        return Arrays.asList(itemsArray != null ? itemsArray : new AdminItemDTO[0]);
    }

    private static final String ADMIN_API_URL2 = "http://localhost:8070/api/orders/recived/{ownerId}/{userId}";

    public void forwardOrderToAdmin(OrderRequestDTO orderRequest) {
        try {
            String adminId = orderRequest.getAdminId();
            String userId = orderRequest.getUserPhone();
            // Send full orderRequest as body
            String response = restTemplate.postForObject(
                    ADMIN_API_URL2,
                    orderRequest, // JSON body with items
                    String.class,
                    adminId, // {ownerId}
                    userId // {userId}
            );

            System.out.println("✅ Order forwarded successfully: " + response);

        } catch (Exception e) {
            System.out.println("❌ Failed to forward order: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to forward order to admin", e);
        }
    }

    // Fetch from DB
    public List<FoodItem> getAllItems() {
        return foodItemRepository.findAll();
    }
}
