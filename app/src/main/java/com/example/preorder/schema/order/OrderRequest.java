package com.example.preorder.schema.order;

import java.util.HashSet;
import java.util.Set;

public class OrderRequest {
    private Long canteenId;
    private Long customerId;
    private int itemCount;
    private String status;
    private Set<Long> cartItemIds = new HashSet<>();

    public Long getCanteenId() {
        return canteenId;
    }

    public void setCanteenId(Long canteenId) {
        this.canteenId = canteenId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Set<Long> getCartItemIds() {
        return cartItemIds;
    }

    public void setCartItemIds(Set<Long> cartItemIds) {
        this.cartItemIds = cartItemIds;
    }
}
