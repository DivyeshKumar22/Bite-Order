package adminfooddelivery.adminfooddelivery.DTO;

public class OrderItemDTO {
    private Long foodItemId;
    private String name;
    private Integer quantity;
    private Double price;

    // Getter and Setter for foodItemId
    public Long getFoodItemId() {
        return foodItemId;
    }
    public void setFoodItemId(Long foodItemId) {
        this.foodItemId = foodItemId;
    }

    // Getter and Setter for name
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    // Getter and Setter for quantity
    public Integer getQuantity() {
        return quantity;
    }
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    // Getter and Setter for price
    public Double getPrice() {
        return price;
    }
    public void setPrice(Double price) {
        this.price = price;
    }
}
