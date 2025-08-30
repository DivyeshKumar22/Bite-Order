package adminfooddelivery.adminfooddelivery.controllers.api;

import adminfooddelivery.adminfooddelivery.DTO.OrderRequest;
import adminfooddelivery.adminfooddelivery.Entity.Orders;
import adminfooddelivery.adminfooddelivery.repository.Orderrepository;
import adminfooddelivery.adminfooddelivery.repository.OwnerRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
public class ordercontroller {

    @Autowired
    private Orderrepository orderrepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @PostMapping("/recived/{ownerId}/{customerId}")
    public ResponseEntity<String> receiveOrder(@PathVariable final Long ownerId,
            @PathVariable final Long customerId,
            @RequestBody final OrderRequest orderRequest) {

        try {
            System.out.println("🔔 Order received for Admin: " + ownerId + ", from User: " + customerId);

            boolean ownerExists = ownerRepository.findAll().stream()
                    .anyMatch(user -> user.getId().equals(ownerId));
            if (!ownerExists) {
                return ResponseEntity.badRequest().body("❌ Boss not found");
            }

            Orders order = new Orders(
                    customerId,
                    ownerId,
                    orderRequest.getTotalAmount(),
                    orderRequest.getUserPhone(),
                    orderRequest.getUserAddress(),
                    orderRequest.getUserName());

            // Set status if provided in the request
            if (orderRequest.getStatus() != null) {
                order.setStatus(orderRequest.getStatus());
            }

            if (orderRequest.getItems() != null) {
                order.setItems(new ObjectMapper().writeValueAsString(orderRequest.getItems())); // store as JSON
            }

            orderrepository.save(order);

            return ResponseEntity.ok("✅ Order saved successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("❌ Internal error");
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<Orders>> getOrdersByOwnerId(@PathVariable Long userId) {
        List<Orders> allOrders = orderrepository.findAll();
        List<Orders> filteredOrders = new ArrayList<>();

        System.out.println("🔍 Total orders in database: " + allOrders.size());

        for (Orders order : allOrders) {
            System.out.println("📦 Checking order: ID=" + order.getId() +
                    ", OwnerID=" + order.getOwnerId() +
                    ", CustomerID=" + order.getCustomerId() +
                    ", Status=" + order.getStatus()+
                    ",item"+order.getItems());

            if (order.getOwnerId() != null && order.getOwnerId().equals(userId)) {
                filteredOrders.add(order);
                System.out.println("✅ Added order to filtered list: ID=" + order.getId() +
                        ", Customer=" + order.getUserName() +
                        ", Amount=" + order.getTotalAmount());
            }
        }

        System.out.println("🎯 Final filtered orders count for user " + userId + ": " + filteredOrders.size());
        return ResponseEntity.ok(filteredOrders);
    }

    // Get orders by customer ID
    // @GetMapping("/customer/{customerId}")
    // public ResponseEntity<List<Orders>> getOrdersByCustomerId(@PathVariable Long
    // customerId) {
    // List<Orders> allOrders = orderrepository.findAll();
    // List<Orders> filteredOrders = new ArrayList<>();

    // for (Orders order : allOrders) {
    // if (order.getCustomerId() != null &&
    // order.getCustomerId().equals(customerId)) {
    // filteredOrders.add(order);
    // }
    // }

    // return ResponseEntity.ok(filteredOrders);
    // }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Orders>> getOrdersByCustomerId(@PathVariable Long customerId) {
        System.out.println("👉 Fetching orders for customerId=" + customerId);

        List<Orders> allOrders = orderrepository.findAll();
        List<Orders> filteredOrders = new ArrayList<>();

        for (Orders order : allOrders) {
            System.out.println("   Checking order=" + order.getId() + " with customerId=" + order.getCustomerId());
            if (order.getCustomerId() != null && order.getCustomerId().equals(customerId)) {
                filteredOrders.add(order);
            }
        }

        System.out.println("👉 Returning " + filteredOrders.size() + " orders");
        return ResponseEntity.ok(filteredOrders);
    }

    // Get order by ID
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Orders> getOrderById(@PathVariable Long orderId) {
        Optional<Orders> orderOptional = orderrepository.findById(orderId);

        if (orderOptional.isPresent()) {
            return ResponseEntity.ok(orderOptional.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    // Update order status
    @PutMapping("/{orderId}/status")
    public ResponseEntity<String> updateOrderStatus(@PathVariable Long orderId, @RequestBody String status) {
        try {
            Optional<Orders> orderOptional = orderrepository.findById(orderId);
            if (!orderOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("❌ Order not found");
            }

            Orders order = orderOptional.get();
            order.setStatus(status);
            orderrepository.save(order);

            return ResponseEntity.ok("✅ Order status updated successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("❌ Error updating order status");
        }
    }

    // Update entire order
    @PutMapping("/{orderId}")
    public ResponseEntity<String> updateOrder(@PathVariable Long orderId, @RequestBody OrderRequest orderRequest) {
        try {
            Optional<Orders> orderOptional = orderrepository.findById(orderId);
            if (!orderOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("❌ Order not found");
            }

            Orders order = orderOptional.get();

            // Update fields if they are provided in the request
            if (orderRequest.getTotalAmount() != null) {
                order.setTotalAmount(orderRequest.getTotalAmount());
            }
            if (orderRequest.getUserPhone() != null) {
                order.setUserPhone(orderRequest.getUserPhone());
            }
            if (orderRequest.getUserAddress() != null) {
                order.setUserAddress(orderRequest.getUserAddress());
            }
            if (orderRequest.getUserName() != null) {
                order.setUserName(orderRequest.getUserName());
            }
            if (orderRequest.getStatus() != null) {
                order.setStatus(orderRequest.getStatus());
            }

            orderrepository.save(order);

            return ResponseEntity.ok("✅ Order updated successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("❌ Error updating order");
        }
    }

    // Get all orders (for admin purposes)
    @GetMapping("/all")
    public ResponseEntity<List<Orders>> getAllOrders() {
        List<Orders> allOrders = orderrepository.findAll();
        return ResponseEntity.ok(allOrders);
    }

    // Get orders by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Orders>> getOrdersByStatus(@PathVariable String status) {
        List<Orders> allOrders = orderrepository.findAll();
        List<Orders> filteredOrders = new ArrayList<>();

        for (Orders order : allOrders) {
            if (status.equalsIgnoreCase(order.getStatus())) {
                filteredOrders.add(order);
            }
        }

        return ResponseEntity.ok(filteredOrders);
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<String> deleteOrder(@PathVariable Long orderId) {
        try {
            if (!orderrepository.existsById(orderId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("❌ Order not found");
            }
            orderrepository.deleteById(orderId);
            return ResponseEntity.ok("✅ Order deleted successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("❌ Error deleting order");
        }
    }
}