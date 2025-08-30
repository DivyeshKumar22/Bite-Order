package adminfooddelivery.adminfooddelivery.controllers.api;

import adminfooddelivery.adminfooddelivery.Entity.Item;
import adminfooddelivery.adminfooddelivery.Entity.User;
import adminfooddelivery.adminfooddelivery.repository.itemrepository;
import adminfooddelivery.adminfooddelivery.repository.OwnerRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:8090")
public class itemcontroller {

    @Autowired
    private itemrepository itemRepo;

    @Autowired
    private OwnerRepository userRepo;

    // Category to image URL mapping
    private static final Map<String, String> CATEGORY_IMAGES = new HashMap<>();
    static {
        CATEGORY_IMAGES.put("Pizza",
                "https://i0.wp.com/olivesandlamb.com/wp-content/uploads/2024/05/Chicken-Parmesan-Pizza-10-4x5-1.jpg?resize=819%2C1024&ssl=1");
        CATEGORY_IMAGES.put("Burger",
                "https://thumbs.dreamstime.com/b/perfect-hamburger-classic-burger-american-cheeseburger-isolated-colorful-orange-background-giant-large-massive-thick-extra-59055576.jpg");
        CATEGORY_IMAGES.put("Pasta", "https://s.lightorangebean.com/media/20240914160809/Spicy-Penne-Pasta_-done.png");
        CATEGORY_IMAGES.put("Salad",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTzojxjclj_4ioTHYYPCj66BQH1Th2zJekLxw&s");
        CATEGORY_IMAGES.put("Dessert",
                "https://www.brit.co/media-library/3-ingredient-dessert-recipes.jpg?id=23305200&width=400&height=493");
        CATEGORY_IMAGES.put("Beverage",
                "https://imageio.forbes.com/specials-images/imageserve/662ef259a18d4fbf712a399c/Craft-Cocktail-Assortment-on-Well-Lit-Bar/960x0.jpg?height=471&width=711&fit=bounds");
        CATEGORY_IMAGES.put("Sushi",
                "https://i.shgcdn.com/170776f5-8678-4b7b-aba7-9157fd1b5aab/-/format/auto/-/preview/3000x3000/-/quality/lighter/");
        CATEGORY_IMAGES.put("Steak",
                "https://www.petergbouchier.com.au/cdn/shop/articles/Steak_and_rocket_on_plate.jpg?v=1724724050");
        CATEGORY_IMAGES.put("Sandwich",
                "https://images.arla.com/recordid/15F33607-F6D9-4952-B6AA210D3033BF14/club-sandwich1.jpg?format=jpg&width=1200&height=630&mode=crop");
        CATEGORY_IMAGES.put("Breakfast",
                "https://thumbs.dreamstime.com/b/south-indian-breakfast-idli-dosa-chutney-indian-breakfast-lentil-rice-pancake-also-known-as-dosa-dumplings-known-as-idli-158574513.jpg");
    }

    @CrossOrigin(origins = "http://localhost:8090")
    @PostMapping("/{userId}/items")
    public String addItem(@PathVariable Long userId, @RequestBody Item item) {
        Optional<User> userOptional = userRepo.findById(userId);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            item.setUser(user);
            item.setAdminId(userId);

            // Set image URL if not provided
            if (item.getImageUrl() == null || item.getImageUrl().isEmpty()) {
                if (item.getCategory() != null && CATEGORY_IMAGES.containsKey(item.getCategory())) {
                    item.setImageUrl(CATEGORY_IMAGES.get(item.getCategory()));
                } else {
                    // Fallback to a generic food image if category is unknown
                    item.setImageUrl(
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6d/Good_Food_Display_-_NCI_Visuals_Online.jpg/1200px-Good_Food_Display_-_NCI_Visuals_Online.jpg");
                }
            }

            itemRepo.save(item);
            return "Item added successfully under user ID: " + userId;
        } else {
            return "User not found. Item not added.";
        }
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<Item> getItemById(@PathVariable Long id) {
        return itemRepo.findById(id)
                .map(item -> {
                    // Ensure image URL is set
                    if (item.getImageUrl() == null || item.getImageUrl().isEmpty()) {
                        item.setImageUrl(getDefaultImageUrl(item.getCategory()));
                    }
                    return ResponseEntity.ok(item);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{userId}/items")
    public List<Item> getItemsByUser(@PathVariable Long userId) {
        List<User> allUsers = userRepo.findAll();
        List<Item> adminItemList = new ArrayList<>();

        for (User user : allUsers) {
            if (user.getId().equals(userId)) {
                List<Item> items = user.getItems();
                for (Item item : items) {
                    Item dto = new Item();
                    dto.setName(item.getName());
                    dto.setDescription(item.getDescription());
                    dto.setPrice(item.getPrice());
                    dto.setOriginalPrice(item.getOriginalPrice());
                    dto.setCategory(item.getCategory());
                    dto.setQuantity(item.getQuantity());

                    dto.setImageUrl(
                            item.getImageUrl() != null ? item.getImageUrl() : getDefaultImageUrl(item.getCategory()));

                    dto.setAdminId(userId);

                    adminItemList.add(dto);
                }
            }
        }
        return adminItemList;
    }

    @GetMapping("/items")
    public List<Item> getAllItems() {
        List<Item> items = itemRepo.findAll();
        // Ensure all items have image URLs
        items.forEach(item -> {
            if (item.getImageUrl() == null || item.getImageUrl().isEmpty()) {
                item.setImageUrl(getDefaultImageUrl(item.getCategory()));
            }
        });
        return items;
    }

    private String getDefaultImageUrl(String category) {
        return (category != null && CATEGORY_IMAGES.containsKey(category)) ? CATEGORY_IMAGES.get(category)
                : "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6d/Good_Food_Display_-_NCI_Visuals_Online.jpg/1200px-Good_Food_Display_-_NCI_Visuals_Online.jpg";
    }

    @GetMapping("/{userId}/item/count")
    public ResponseEntity<Map<String, Object>> getMethodName(@PathVariable Long userId) {
        List<User> allOrders = userRepo.findAll();
        long count = 0;
        for (User user : allOrders) {
            if (user.getId() == userId) {
                count = user.getItemsSize();
                break;
            }
        }
        // System.out.println(count+" yyyyyyyyyyyyyyyyyyyyyyyyyyy");
        Map<String, Object> response = new HashMap<>();
        response.put("itemCount", count);
        return ResponseEntity.ok(response);

    }

}