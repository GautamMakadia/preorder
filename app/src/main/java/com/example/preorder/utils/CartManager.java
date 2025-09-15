package com.example.preorder.utils;

import com.example.preorder.schema.cart.CartItemResponse;
import com.example.preorder.schema.item.ItemResponse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartManager {
    private static CartManager instance;
    
    // Canteen-specific cart storage
    private static Map<String, List<CartItemResponse>> canteenCarts = new HashMap<>();
    private static List<CartUpdateListener> listeners = new ArrayList<>();
    private static String currentCanteenId = null;
    
    public interface CartUpdateListener {
        void onCartUpdated(int itemCount);
    }
    
    // Private constructor for singleton pattern
    private CartManager() {
    }
    
    // Singleton getInstance method
    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    // Add cart item from API response
    public void addCartItem(CartItemResponse cartItem) {
        if (currentCanteenId == null) return;
        
        List<CartItemResponse> cartItems = getOrCreateCanteenCart(currentCanteenId);
        
        // Check if item with same ID already exists
        for (CartItemResponse existingItem : cartItems) {
            if (existingItem.getId() != null && existingItem.getId().equals(cartItem.getId())) {
                // Update existing item quantity
                existingItem.setQuantity(cartItem.getQuantity());
                notifyListeners();
                return;
            }
        }
        
        // Add new item
        cartItems.add(cartItem);
        notifyListeners();
    }
    
    // Sync cart with server data - only update if different
    public void syncWithServerCart(List<CartItemResponse> serverCartItems) {
        if (currentCanteenId == null) return;
        
        List<CartItemResponse> currentCartItems = getOrCreateCanteenCart(currentCanteenId);
        
        // Calculate hash of current and server data
        long currentHash = calculateCartHash(currentCartItems);
        long serverHash = calculateCartHash(serverCartItems);
        
        // Only update if data has changed
        if (currentHash != serverHash) {
            android.util.Log.d("CartManager", "Cart data changed, syncing with server");
            currentCartItems.clear();
            currentCartItems.addAll(serverCartItems);
            notifyListeners();
        } else {
            android.util.Log.d("CartManager", "Cart data unchanged, skipping sync");
        }
    }
    
    private long calculateCartHash(List<CartItemResponse> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) return 0;
        
        long hash = 1;
        for (CartItemResponse item : cartItems) {
            hash = 31 * hash + (item.getId() != null ? item.getId().hashCode() : 0);
            hash = 31 * hash + item.getQuantity();
            if (item.getItem() != null) {
                hash = 31 * hash + (item.getItem().getId() != null ? item.getItem().getId().hashCode() : 0);
                hash = 31 * hash + (item.getItem().getName() != null ? item.getItem().getName().hashCode() : 0);
                hash = 31 * hash + (item.getItem().getPrice() != null ? item.getItem().getPrice().hashCode() : 0);
            }
            if (item.getSubItemType() != null) {
                hash = 31 * hash + (item.getSubItemType().getId() != null ? item.getSubItemType().getId().hashCode() : 0);
            }
        }
        return hash;
    }

    public void addCartUpdateListener(CartUpdateListener listener) {
        listeners.add(listener);
    }
    
    public void removeCartUpdateListener(CartUpdateListener listener) {
        listeners.remove(listener);
    }
    
    private void notifyListeners() {
        int itemCount = getTotalItemCount();
        for (CartUpdateListener listener : listeners) {
            listener.onCartUpdated(itemCount);
        }
    }
    
    public List<CartItemResponse> getCartItems() {
        if (currentCanteenId == null) return new ArrayList<>();
        return new ArrayList<>(getOrCreateCanteenCart(currentCanteenId));
    }
    
    public int getTotalItemCount() {
        if (currentCanteenId == null) return 0;
        
        List<CartItemResponse> cartItems = getOrCreateCanteenCart(currentCanteenId);
        int count = 0;
        for (CartItemResponse item : cartItems) {
            count += item.getQuantity();
        }
        return count;
    }
    
    public double getTotalPrice() {
        if (currentCanteenId == null) return 0;
        
        List<CartItemResponse> cartItems = getOrCreateCanteenCart(currentCanteenId);
        double total = 0;
        for (CartItemResponse item : cartItems) {
            if (item.getItem() != null && item.getItem().getPrice() != null) {
                total += item.getItem().getPrice().doubleValue() * item.getQuantity();
            }
        }
        return total;
    }
    
    public void incrementItem(int position) {
        if (currentCanteenId == null) return;
        
        List<CartItemResponse> cartItems = getOrCreateCanteenCart(currentCanteenId);
        if (position >= 0 && position < cartItems.size()) {
            CartItemResponse item = cartItems.get(position);
            item.setQuantity(item.getQuantity() + 1);
            notifyListeners();
        }
    }
    
    public void decrementItem(int position) {
        if (currentCanteenId == null) return;
        
        List<CartItemResponse> cartItems = getOrCreateCanteenCart(currentCanteenId);
        if (position >= 0 && position < cartItems.size()) {
            CartItemResponse item = cartItems.get(position);
            item.setQuantity(item.getQuantity() - 1);
            if (item.getQuantity() <= 0) {
                cartItems.remove(position);
            }
            notifyListeners();
        }
    }
    
    public void removeItem(int position) {
        if (currentCanteenId == null) return;
        
        List<CartItemResponse> cartItems = getOrCreateCanteenCart(currentCanteenId);
        if (position >= 0 && position < cartItems.size()) {
            cartItems.remove(position);
            notifyListeners();
        }
    }

    // Clear current canteen's cart
    public void clearCart() {
        if (currentCanteenId == null) return;
        
        List<CartItemResponse> cartItems = getOrCreateCanteenCart(currentCanteenId);
        cartItems.clear();
        notifyListeners();
    }
    
    // Set current canteen for cart operations
    public void setCurrentCanteen(String canteenId) {
        CartManager.currentCanteenId = canteenId;
        notifyListeners();
    }
    
    // Update existing cart item
    public void updateCartItem(CartItemResponse updatedItem) {
        if (currentCanteenId == null) return;
        
        List<CartItemResponse> cartItems = getOrCreateCanteenCart(currentCanteenId);
        for (int i = 0; i < cartItems.size(); i++) {
            CartItemResponse item = cartItems.get(i);
            if (item.getId() != null && item.getId().equals(updatedItem.getId())) {
                cartItems.set(i, updatedItem);
                notifyListeners();
                return;
            }
        }
    }
    
    public String getCurrentCanteenId() {
        return currentCanteenId;
    }
    
    // Get or create cart for specific canteen
    private List<CartItemResponse> getOrCreateCanteenCart(String canteenId) {
        if (!canteenCarts.containsKey(canteenId)) {
            canteenCarts.put(canteenId, new ArrayList<>());
        }
        return canteenCarts.get(canteenId);
    }
    
    // Clear all canteen carts
    public void clearAllCarts() {
        canteenCarts.clear();
        currentCanteenId = null;
        notifyListeners();
    }
}
