package foodapp.foodapp.controllers.api;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import foodapp.foodapp.Response;
import foodapp.foodapp.entity.User;
import foodapp.foodapp.repository.CustomerRepository;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:8070")
public class UserController {

    @Autowired
    private CustomerRepository userRepository;

    @Autowired
    private RestTemplate restTemplate;

    // Login API
    @GetMapping(path = "/login")
    public Response login(@RequestParam String username, @RequestParam String password) {
        Iterable<User> iterator = userRepository.findAll();

        for (User user : iterator) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                Response response = new Response();
                response.message = user.getMobileNumber();
                response.status = 200;
                return response;
            }
        }
        Response response = new Response();
        response.message = "Username or Password is incorrect";
        response.status = 400;
        return response;
    }

    // Get User by Phone Number
    @GetMapping("/get-user")
    public User getUser(@RequestParam String phoneno) {
        return userRepository.findByMobileNumber(phoneno);
    }

    // Sign Up API
    @PostMapping("/signup")
    public ResponseEntity<Response> signupUser(@RequestBody User user) {
        // Check if user already exists with the same email (case-insensitive)
        User existingUser = userRepository.findByEmailIgnoreCase(user.getEmail());
        if (existingUser != null) {
            // Return a custom error message and status code
            Response response = new Response();
            response.status = 400;
            response.message = "Email already exists, please log in.";
            return ResponseEntity.badRequest().body(response); // Respond with error (400)
        }

        try {
            // Save the new user if email doesn't exist
            userRepository.save(user);
            Response response = new Response();
            response.status = 200;
            response.message = "User registered successfully!";
            return ResponseEntity.ok(response); // Respond with success (200)
        } catch (Exception e) {
            // Log the error and send a response
            Response response = new Response();
            response.status = 500;
            response.message = "Error saving user: " + e.getMessage();
            return ResponseEntity.status(500).body(response); // Respond with internal server error (500)
        }
    }

    // Change Password API (Forgot password functionality)
    @GetMapping("/change-password")
    public Response changePassword(@RequestParam String email, @RequestParam String password) {
        User user = userRepository.findByEmailIgnoreCase(email);
        if (user != null) {
            user.setPassword(password);
            userRepository.save(user);
            Response response = new Response();
            response.message = "Password changed successfully!";
            response.status = 200;
            return response;
        } else {
            Response response = new Response();
            response.message = "User not found!";
            response.status = 400;
            return response;
        }
    }

    // Verify Current Password API
    @GetMapping("/verify-current-password")
    public ResponseEntity<Response> verifyCurrentPassword(@RequestParam String email,
            @RequestParam String currentPassword) {
        User user = userRepository.findByEmailIgnoreCase(email);
        Response response = new Response();

        if (user != null && user.getPassword().equals(currentPassword)) {
            // Current password is correct
            response.message("Current password verified");
            response.status(200);
            return ResponseEntity.ok(response);
        } else {
            // Current password is incorrect
            response.message("Incorrect current password");
            response.status(400);
            return ResponseEntity.status(400).body(response);
        }
    }

    // Update Password API after verifying current password
    @GetMapping("/update-password")
    public ResponseEntity<Response> updatePassword(@RequestParam String email, @RequestParam String currentPassword,
            @RequestParam String newPassword) {
        User user = userRepository.findByEmailIgnoreCase(email);
        Response response = new Response();

        if (user != null && user.getPassword().equals(currentPassword)) {
            if (newPassword != null && !newPassword.isEmpty()) {
                user.setPassword(newPassword);
                userRepository.save(user);
                response.message("Password updated successfully");
                response.status(200);
                return ResponseEntity.ok(response);
            } else {
                response.message("New password cannot be empty");
                response.status(400);
                return ResponseEntity.status(400).body(response);
            }
        } else {
            response.message("Incorrect current password");
            response.status(400);
            return ResponseEntity.status(400).body(response);
        }
    }

    @PostMapping("/update-profile")
    public ResponseEntity<Response> updateProfile(@RequestBody User updateRequest) {
        Optional<User> userOpt = Optional
                .ofNullable(userRepository.findByMobileNumber(updateRequest.getMobileNumber()));
        Response response = new Response();

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Update user's profile details
            user.setFirstName(updateRequest.getFirstName());
            user.setLastName(updateRequest.getLastName()); // Ensure last name is updated
            user.setEmail(updateRequest.getEmail());
            user.setMobileNumber(updateRequest.getMobileNumber());
            user.setAddress(updateRequest.getAddress());

            // Save updated user details
            userRepository.save(user);

            response.status = 200;
            response.message = "Profile updated successfully";
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } else {
            response.status = 400;
            response.message = "User not found";
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    // Get User by Phone Number API (again, just as an alternative endpoint)

    @GetMapping("/get-user-by-phoneno")
    public User getUserByphoneno(@RequestParam String mobileNumber) {
        return userRepository.findByMobileNumber(mobileNumber);
    }

    @GetMapping("/orders/customer/{customerId}")
    public ResponseEntity<?> getCustomerOrders(@PathVariable Long customerId) {
        try {
            String adminServiceUrl = "http://localhost:8070/api/orders/customer/" + customerId;
            // System.out.println("👉 Forwarding request to: " + adminServiceUrl);

            ResponseEntity<Object> response = restTemplate.getForEntity(adminServiceUrl, Object.class);
            // System.out.println("👉 Response from admin: " + response.getBody());

            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching orders: " + e.getMessage());
        }
    }

}
