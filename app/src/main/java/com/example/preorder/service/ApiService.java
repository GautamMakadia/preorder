package com.example.preorder.service;

import com.example.preorder.models.MenuItem;
import com.example.preorder.models.OrderHistory;
import com.example.preorder.schema.canteen.CanteenResponse;
import com.example.preorder.schema.cart.CartItemRequest;
import com.example.preorder.schema.cart.CartItemResponse;
import com.example.preorder.schema.cart.CartItemRemoveResponse;
import com.example.preorder.schema.category.CategoryResponse;
import com.example.preorder.schema.customer.CustomerResponse;
import com.example.preorder.schema.item.ItemResponse;
import com.example.preorder.schema.order.OrderRequest;
import com.example.preorder.schema.order.OrderResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {

    
    // Get all canteens (new schema)
    @GET("canteen")
    Call<List<CanteenResponse>> getCanteens();
    
    // Get categories for a specific canteen (new schema)
    @GET("canteen/{canteenId}/category")
    Call<List<CategoryResponse>> getCategories(@Path("canteenId") Long canteenId);
    
    // Get menu items for a specific category
    @GET("category/{categoryId}/items")
    Call<List<MenuItem>> getMenuItems(@Path("categoryId") int categoryId);
    
    // Get items for a specific canteen
    @GET("canteen/{canteenId}/items")
    Call<List<ItemResponse>> getCanteenItems(@Path("canteenId") int canteenId);
    
    // Get order history for user
    @GET("order/history")
    Call<List<OrderHistory>> getOrderHistory();
    
    // Get customer profile
    @GET("customer/me")
    Call<CustomerResponse> getCustomerProfile();
    
    // Get cart items
    @GET("cart")
    Call<List<CartItemResponse>> getCart();
    
    // Get cart items by canteen
    @GET("cart/canteen/{canteenId}")
    Call<List<CartItemResponse>> getCartByCanteen(@Path("canteenId") Long canteenId);
    
    // Add item to cart
    @POST("cart/add")
    Call<CartItemResponse> addToCart(@Body CartItemRequest cartItemRequest);
    
    // Remove item from cart
    @DELETE("cart/{id}")
    Call<CartItemRemoveResponse> removeFromCart(@Path("id") Long cartItemId);
    
    // Create order
    @POST("order")
    Call<OrderResponse> createOrder(@Body OrderRequest orderRequest);
    
    // Get user orders
    @GET("order/customer/today")
    Call<List<OrderResponse>> getOrders();
}
