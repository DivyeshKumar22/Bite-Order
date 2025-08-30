package foodapp.foodapp.controllers.api;

import foodapp.foodapp.entity.FoodItem;
// import foodapp.foodapp.repository.FoodItemRepository;
import foodapp.foodapp.FoodItemService;
import foodapp.foodapp.Dto.AdminItemDTO;
import foodapp.foodapp.Dto.OrderRequestDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
// import org.springframework.ui.Model;
// import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.List;
// import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequestMapping("/api/food")
public class FoodItemController {
    @Autowired
    private FoodItemService foodItemService;

    @GetMapping("/search")
    @ResponseBody
    public List<FoodItem> searchFoodItemsApi(@RequestParam String query) {
        return foodItemService.searchFoodItems(query);
    }

    @GetMapping("/all")
    @ResponseBody
    public List<AdminItemDTO> getAllFoodItemsApi() {
        return foodItemService.fetchItemsFromAdmin(); // Live-fetch from Admin app
    }

    @PostMapping("/placeOrder")
public ResponseEntity<String> placeOrder(@RequestBody OrderRequestDTO orderRequest) {
    foodItemService.forwardOrderToAdmin(orderRequest);
    return ResponseEntity.ok("Order forwarded!");
}


}
