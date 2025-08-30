package adminfooddelivery.adminfooddelivery.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Orders {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String userName;
    private String totalAmount;

    private LocalDateTime orderTime;

    private Long customerId;

    private Long ownerId;

    private String userPhone;

    private String userAddress;

    private String status = "pending";

    @Lob
    private String items;

    public Orders() {
        this.orderTime = LocalDateTime.now();
        this.status="pending";
    }

    public Orders(Long customerId, Long ownerId, String totalAmount, String userPhone, String userAddress,
            String userName) {
        this.customerId = customerId;
        this.ownerId = ownerId;
        this.totalAmount = totalAmount;
        this.userPhone = userPhone;
        this.userAddress = userAddress;
        this.orderTime = LocalDateTime.now();
        this.userName = userName;
        this.status="pending";
    }

    // Getters and Setters

    public String getItems() {
        return items;
    }
    
    public void setItems(String items) {
        this.items = items;
    }

    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Long getId() {
        return id;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    public String getUserAddress() {
        return userAddress;
    }

    public void setUserAddress(String userAddress) {
        this.userAddress = userAddress;
    }
}
