package com.example.preorder.service;

import com.example.preorder.schema.cart.CartItemRequest;
import com.example.preorder.schema.cart.CartItemResponse;
import com.example.preorder.schema.cart.CartItemRemoveResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface CartService {
    
    @GET("cart")
    Call<List<CartItemResponse>> getCartItems(@Query("canteenId") Long canteenId);
    
    @POST("cart/add")
    Call<CartItemResponse> addToCart(@Body CartItemRequest cartItemRequest);
    
    @PUT("cart/update/{cartItemId}")
    Call<CartItemResponse> updateCartItem(@Path("cartItemId") Long cartItemId, @Body CartItemRequest cartItemRequest);
    
    @DELETE("cart/remove/{cartItemId}")
    Call<CartItemRemoveResponse> removeFromCart(@Path("cartItemId") Long cartItemId);
    
    @DELETE("cart/clear")
    Call<Void> clearCart(@Query("canteenId") Long canteenId);
}
