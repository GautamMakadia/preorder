package com.example.preorder.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.R;
import com.example.preorder.api.ApiClient;
import com.example.preorder.schema.cart.CartItemResponse;
import com.example.preorder.schema.cart.CartItemRemoveResponse;
import com.example.preorder.schema.cart.CartItemRequest;
import com.example.preorder.service.ApiService;
import com.example.preorder.utils.CartManager;
import com.example.preorder.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private Context context;
    private List<CartItemResponse> cartItems;
    private CartManager cartManager;

    public CartAdapter(Context context, List<CartItemResponse> cartItems) {
        this.context = context;
        this.cartItems = cartItems;
        this.cartManager = CartManager.getInstance();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItemResponse cartItem = cartItems.get(position);
        
        String itemName = cartItem.getItem() != null ? cartItem.getItem().getName() : "Unknown Item";
        String subItemName = cartItem.getSubItemType() != null ? cartItem.getSubItemType().getName() : "";
        String displayName = subItemName.isEmpty() ? itemName : itemName + " - " + subItemName;
        
        holder.itemName.setText(displayName);
        
        if (cartItem.getItem() != null && cartItem.getItem().getPrice() != null) {
            double price = cartItem.getItem().getPrice().doubleValue();
            holder.itemPrice.setText("₹" + String.format("%.0f", price) + " each");
            holder.totalPrice.setText("Total: ₹" + String.format("%.0f", price * cartItem.getQuantity()));
        }
        
        holder.quantityText.setText(String.valueOf(cartItem.getQuantity()));
        
        // Set up quantity controls
        holder.increaseButton.setOnClickListener(v -> {
            // Show loading state on button
            holder.increaseButton.setEnabled(false);
            holder.increaseButton.setText("...");
            
            // Create request to add one more of the same item
            CartItemRequest cartRequest = new CartItemRequest();
            cartRequest.setItemId(cartItem.getItem().getId());
            cartRequest.setSubItemTypeId(cartItem.getSubItemType() != null ? cartItem.getSubItemType().getId() : null);
            cartRequest.setQuantity(1);
            
            SessionManager sessionManager = new SessionManager(context);
            ApiService apiService = ApiClient.getClient(sessionManager).create(ApiService.class);
            
            android.util.Log.d("CartAdapter", "Making API call to increment cart item: " + cartItem.getItem().getId());
            
            Call<CartItemResponse> call = apiService.addToCart(cartRequest);
            call.enqueue(new Callback<CartItemResponse>() {
                @Override
                public void onResponse(Call<CartItemResponse> call, Response<CartItemResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        android.util.Log.d("CartAdapter", "Successfully incremented cart item");
                        cartManager.incrementItem(position);
                        notifyItemChanged(position);
                    } else {
                        android.util.Log.e("CartAdapter", "Failed to increment: " + response.code());
                    }
                    
                    // Re-enable button
                    holder.increaseButton.setEnabled(true);
                    holder.increaseButton.setText("+");
                }
                
                @Override
                public void onFailure(Call<CartItemResponse> call, Throwable t) {
                    android.util.Log.e("CartAdapter", "Increment API call failed", t);
                    holder.increaseButton.setEnabled(true);
                    holder.increaseButton.setText("+");
                }
            });
        });
        
        holder.decreaseButton.setOnClickListener(v -> {
            // Show loading state on button
            holder.decreaseButton.setEnabled(false);
            holder.decreaseButton.setText("...");
            
            // Always use DELETE endpoint since backend doesn't support quantity decrement
            if (cartItem.getId() != null) {
                removeCartItem(cartItem.getId(), position, holder);
            } else {
                // Fallback to local removal if no ID
                cartManager.removeItem(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, cartItems.size());
                holder.decreaseButton.setEnabled(true);
                holder.decreaseButton.setText("-");
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public void updateCartItems(List<CartItemResponse> newCartItems) {
        this.cartItems = newCartItems;
        notifyDataSetChanged();
    }

    private void removeCartItem(Long cartItemId, int position, CartViewHolder holder) {
        SessionManager sessionManager = new SessionManager(context);
        ApiService apiService = ApiClient.getClient(sessionManager).create(ApiService.class);
        
        android.util.Log.d("CartAdapter", "Making API call to remove from cart: " + cartItemId);
        
        Call<CartItemRemoveResponse> call = apiService.removeFromCart(cartItemId);
        call.enqueue(new Callback<CartItemRemoveResponse>() {
            @Override
            public void onResponse(Call<CartItemRemoveResponse> call, Response<CartItemRemoveResponse> response) {
                android.util.Log.d("CartAdapter", "Remove API Response received: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    CartItemRemoveResponse removeResponse = response.body();
                    android.util.Log.d("CartAdapter", "Remove response: " + removeResponse.getMessage() + ", remaining quantity: " + removeResponse.getQuantity());
                    
                    if (removeResponse.getQuantity() == 0) {
                        // Item completely removed
                        cartManager.removeItem(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, cartItems.size());
                    } else {
                        // Quantity decremented, update the item
                        CartItemResponse cartItem = cartItems.get(position);
                        cartItem.setQuantity(removeResponse.getQuantity());
                        cartManager.updateCartItem(cartItem);
                        notifyItemChanged(position);
                    }
                } else {
                    android.util.Log.e("CartAdapter", "Failed to remove from cart: " + response.code() + " - " + response.message());
                }
                
                // Always re-enable button
                holder.decreaseButton.setEnabled(true);
                holder.decreaseButton.setText("-");
            }
            
            @Override
            public void onFailure(Call<CartItemRemoveResponse> call, Throwable t) {
                android.util.Log.e("CartAdapter", "Remove API call failed", t);
                // Always re-enable button on failure
                holder.decreaseButton.setEnabled(true);
                holder.decreaseButton.setText("-");
            }
        });
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cartItemCard;
        TextView itemName;
        TextView itemPrice;
        TextView totalPrice;
        TextView quantityText;
        MaterialButton increaseButton;
        MaterialButton decreaseButton;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            cartItemCard = itemView.findViewById(R.id.cartItemCard);
            itemName = itemView.findViewById(R.id.itemName);
            itemPrice = itemView.findViewById(R.id.itemPrice);
            totalPrice = itemView.findViewById(R.id.totalPrice);
            quantityText = itemView.findViewById(R.id.quantityText);
            increaseButton = itemView.findViewById(R.id.increaseButton);
            decreaseButton = itemView.findViewById(R.id.decreaseButton);
        }
    }
}
