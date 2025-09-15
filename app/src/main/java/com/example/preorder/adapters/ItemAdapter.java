package com.example.preorder.adapters;

import android.content.Context;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.preorder.R;
import com.example.preorder.api.ApiClient;
import com.example.preorder.schema.cart.CartItemRequest;
import com.example.preorder.schema.cart.CartItemResponse;
import com.example.preorder.schema.item.ItemResponse;
import com.example.preorder.schema.item.SubItemTypeResponse;
import com.example.preorder.service.ApiService;
import com.example.preorder.utils.CartManager;
import com.example.preorder.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {
    private Context context;
    private List<ItemResponse> menuItems;
    private CartManager cartManager;

    public ItemAdapter(Context context, List<ItemResponse> menuItems) {
        this.context = context;
        this.menuItems = menuItems;
        this.cartManager = CartManager.getInstance();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_menu_card_linear, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        ItemResponse menuItem = menuItems.get(position);
        
        holder.itemName.setText(menuItem.getName());
        holder.basePrice.setText("₹" + menuItem.getPrice());
        
        // Load image using Glide (fallback to Material Design placeholder if URL is empty)
        if (menuItem.getImageUrl() != null && !menuItem.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(menuItem.getImageUrl())
                    .placeholder(R.drawable.ic_food_placeholder)
                    .error(R.drawable.ic_food_placeholder)
                    .into(holder.itemImage);
        } else {
            // Use Material Design placeholder for all items
            holder.itemImage.setImageResource(R.drawable.ic_food_placeholder);
        }

        // Clear previous subItemType buttons
        holder.subItemTypesContainer.removeAllViews();
        
        // Set availability
        if (!menuItem.getIsAvailable()) {
            holder.unavailableOverlay.setVisibility(View.VISIBLE);
            holder.unavailableText.setVisibility(View.VISIBLE);
            holder.subItemTypesContainer.setVisibility(View.GONE);
        } else {
            holder.unavailableOverlay.setVisibility(View.GONE);
            holder.unavailableText.setVisibility(View.GONE);
            holder.subItemTypesContainer.setVisibility(View.VISIBLE);
            
            // Always add main item button first (regular price)
            addSubItemTypeButton(holder, menuItem, null, menuItem.getPrice());
            
            // Then add subItemType buttons if they exist
            if (menuItem.getSubItemTypes() != null && !menuItem.getSubItemTypes().isEmpty()) {
                for (SubItemTypeResponse subItemType : menuItem.getSubItemTypes()) {
                    int totalPrice = menuItem.getPrice() + subItemType.getExtraPrice();
                    addSubItemTypeButton(holder, menuItem, subItemType, totalPrice);
                }
            }
        }
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    private int getDefaultImageForItem(String itemName) {
        String name = itemName.toLowerCase();
        if (name.contains("dosa") || name.contains("idli") || name.contains("vada")) return R.drawable.southindia;
        if (name.contains("noodles") || name.contains("fried rice") || name.contains("manchurian")) return R.drawable.chinese;
        if (name.contains("maggi") || name.contains("noodle")) return R.drawable.maggi;
        if (name.contains("tea") || name.contains("coffee")) return R.drawable.coffee;
        if (name.contains("cold") || name.contains("juice") || name.contains("soda")) return R.drawable.soft_drink;
        if (name.contains("chips") || name.contains("fries")) return R.drawable.frenchfire;
        if (name.contains("dessert") || name.contains("sweet")) return R.drawable.deasert;
        if (name.contains("sandwich")) return R.drawable.fastfood;
        if (name.contains("pizza")) return R.drawable.fastfood;
        if (name.contains("pasta")) return R.drawable.fastfood;
        if (name.contains("frankie")) return R.drawable.fastfood;
        if (name.contains("cocoa")) return R.drawable.coffee;
        return R.drawable.fastfood; // Default fallback
    }

    public void updateMenuItems(List<ItemResponse> newMenuItems) {
        this.menuItems = newMenuItems;
        notifyDataSetChanged();
    }

    private void addSubItemTypeButton(ItemViewHolder holder, ItemResponse menuItem, SubItemTypeResponse subItemType, int totalPrice) {
        MaterialButton button = new MaterialButton(context, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        
        String displayName;
        String buttonText;
        if (subItemType != null) {
            displayName = subItemType.getName();
            buttonText = displayName + " - ₹" + totalPrice;
        } else {
            displayName = "Regular";
            buttonText = displayName + " - ₹" + totalPrice;
        }
        
        button.setText(buttonText);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 8);
        button.setLayoutParams(params);
        
        button.setOnClickListener(v -> {
            // Optimistic UI update - disable button immediately
            button.setEnabled(false);
            button.setText("Adding...");
            
            // Create CartItemRequest for API call
            CartItemRequest cartRequest = new CartItemRequest();
            cartRequest.setItemId(menuItem.getId());
            cartRequest.setSubItemTypeId(subItemType != null ? subItemType.getId() : null);
            cartRequest.setQuantity(1);
            
            // Make API call to add to cart
            SessionManager sessionManager = new SessionManager(context);
            ApiService apiService = ApiClient.getClient(sessionManager).create(ApiService.class);
            
            android.util.Log.d("ItemAdapter", "Making API call to add to cart: " + cartRequest.getItemId() + ", subItemType: " + cartRequest.getSubItemTypeId());
            
            Call<CartItemResponse> call = apiService.addToCart(cartRequest);
            call.enqueue(new Callback<CartItemResponse>() {
                @Override
                public void onResponse(Call<CartItemResponse> call, Response<CartItemResponse> response) {
                    android.util.Log.d("ItemAdapter", "API Response received: " + response.code());
                    if (response.isSuccessful() && response.body() != null) {
                        // Use the actual response from server
                        CartItemResponse cartItem = response.body();
                        cartManager.addCartItem(cartItem);
                        android.util.Log.d("ItemAdapter", "Added to cart via API: " + displayName + " - ₹" + totalPrice);
                        Toast.makeText(context, displayName + " added to cart!", Toast.LENGTH_SHORT).show();
                    } else {
                        android.util.Log.e("ItemAdapter", "Failed to add to cart: " + response.code() + " - " + response.message());
                        Toast.makeText(context, "Failed to add to cart", Toast.LENGTH_SHORT).show();
                    }
                    
                    // Re-enable button
                    button.setEnabled(true);
                    button.setText(displayName + " - ₹" + totalPrice);
                }
                
                @Override
                public void onFailure(Call<CartItemResponse> call, Throwable t) {
                    android.util.Log.e("ItemAdapter", "API call failed", t);
                    android.util.Log.e("ItemAdapter", "Error adding to cart", t);
                    Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show();
                    
                    // Re-enable button
                    button.setEnabled(true);
                    button.setText(displayName + " - ₹" + totalPrice);
                }
            });
        });
        
        holder.subItemTypesContainer.addView(button);
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView itemCard;
        TextView itemName;
        TextView basePrice;
        ImageView itemImage;
        LinearLayout subItemTypesContainer;
        View unavailableOverlay;
        TextView unavailableText;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            itemCard = itemView.findViewById(R.id.itemCard);
            itemName = itemView.findViewById(R.id.itemName);
            basePrice = itemView.findViewById(R.id.basePrice);
            itemImage = itemView.findViewById(R.id.itemImage);
            subItemTypesContainer = itemView.findViewById(R.id.subItemTypesContainer);
            unavailableOverlay = itemView.findViewById(R.id.unavailableOverlay);
            unavailableText = itemView.findViewById(R.id.unavailableText);
        }
    }
}
