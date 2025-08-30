package adminfooddelivery.adminfooddelivery.controllers.api;

import adminfooddelivery.adminfooddelivery.Entity.Orders;
import adminfooddelivery.adminfooddelivery.Entity.User;
import adminfooddelivery.adminfooddelivery.repository.OwnerRepository;
import adminfooddelivery.adminfooddelivery.repository.Orderrepository;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class usercontroller {

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private Orderrepository orderrepository;

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody User user) {
        List<User> allUsers = ownerRepository.findAll();

        for (User u : allUsers) {
            if (u.getUsername().equalsIgnoreCase(user.getUsername())) {
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body("Username already exists. Please choose another.");
            }
        }

        ownerRepository.save(user);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Welcome Boss");
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody User userLogin) {
        Optional<User> foundUser = ownerRepository.findByUsername(userLogin.getUsername());

        if (foundUser.isPresent() && foundUser.get().getPassword().equals(userLogin.getPassword())) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Welcome Boss🫡");
            response.put("userId", foundUser.get().getId());
            response.put("username", foundUser.get().getUsername());
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "You are not the Boss😡");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    @PutMapping("/edituser/{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        Optional<User> foundUser = ownerRepository.findById(id);

        if (foundUser.isPresent()) {
            User existingUser = foundUser.get();

            existingUser.setName(updatedUser.getName());
            existingUser.setUsername(updatedUser.getUsername());
            existingUser.setMobile_no(updatedUser.getMobile_no());
            existingUser.setAddress(updatedUser.getAddress());
            existingUser.setDob(updatedUser.getDob());
            existingUser.setPincode(updatedUser.getPincode());
            existingUser.setHotelName(updatedUser.getHotelName());
            existingUser.setHotelAddress(updatedUser.getHotelAddress());
            existingUser.setHotelPincode(updatedUser.getHotelPincode());

            ownerRepository.save(existingUser);

            return ResponseEntity.ok("User updated successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found with ID: " + id);
        }
    }

    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return ownerRepository.findById(id).orElse(null);
    }

    @GetMapping("/{id}/orders/count")
    public ResponseEntity<Map<String, Object>> getOrderCount(@PathVariable Long id) {
        List<Orders> allOrders = orderrepository.findAll();
        long count = 0;

        for (Orders order : allOrders) {
            if (order.getOwnerId().equals(id)) {
                count++;
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("orderCount", count);

        return ResponseEntity.ok(response);
    }

}
