package com.example.preorder.models;

import java.util.Date;
import java.util.List;

public class OrderHistory {
    private Long id;
    private Long userId;
    private Long canteenId;
    private String canteenName;
    private List<OrderItem> items;
    private double totalAmount;
    private String status;
    private Date orderDate;

    // Constructors
    public OrderHistory() {}

    public OrderHistory(Long id, Long userId, Long canteenId, String canteenName, 
                       List<OrderItem> items, double totalAmount, String status, Date orderDate) {
        this.id = id;
        this.userId = userId;
        this.canteenId = canteenId;
        this.canteenName = canteenName;
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = status;
        this.orderDate = orderDate;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getCanteenId() { return canteenId; }
    public void setCanteenId(Long canteenId) { this.canteenId = canteenId; }

    public String getCanteenName() { return canteenName; }
    public void setCanteenName(String canteenName) { this.canteenName = canteenName; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }

    public static class OrderItem {
        private String itemName;
        private int quantity;
        private double price;

        public OrderItem() {}

        public OrderItem(String itemName, int quantity, double price) {
            this.itemName = itemName;
            this.quantity = quantity;
            this.price = price;
        }

        public String getItemName() { return itemName; }
        public void setItemName(String itemName) { this.itemName = itemName; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
    }
}
