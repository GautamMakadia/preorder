package com.example.preorder.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import com.google.android.material.card.MaterialCardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.preorder.R;
import com.example.preorder.models.Category;
import android.util.Log;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {
    private static final String TAG = "CategoryAdapter";
    private Context context;
    private List<Category> categories;
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    public CategoryAdapter(Context context, List<Category> categories, OnCategoryClickListener listener) {
        this.context = context;
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d(TAG, "onCreateViewHolder called for viewType: " + viewType);
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_card, parent, false);
        Log.d(TAG, "View inflated successfully");
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Log.d(TAG, "onBindViewHolder called for position: " + position);
        Category category = categories.get(position);
        
        holder.categoryName.setText(category.getName());
        Log.d(TAG, "Setting category name: " + category.getName());
        
        // Handle imageUrl - check for "false" string or empty/null values
        String imageUrl = category.getImageUrl();
        boolean hasValidImageUrl = imageUrl != null && 
                                   !imageUrl.isEmpty() && 
                                   !imageUrl.equalsIgnoreCase("false") &&
                                   !imageUrl.equalsIgnoreCase("null");
        
        if (hasValidImageUrl) {
            Log.d(TAG, "Loading image from URL: " + imageUrl);
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.fastfood)
                    .error(R.drawable.fastfood)
                    .into(holder.categoryImage);
        } else {
            // Use default image based on category name
            int defaultImage = getDefaultImageForCategory(category.getName());
            Log.d(TAG, "Using default image for category: " + category.getName());
            holder.categoryImage.setImageResource(defaultImage);
        }

        holder.categoryCard.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategoryClick(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        Log.d(TAG, "getItemCount called, returning: " + categories.size());
        return categories.size();
    }

    private int getDefaultImageForCategory(String categoryName) {
        String name = categoryName.toLowerCase();
        if (name.contains("chinese")) return R.drawable.chinese;
        if (name.contains("maggi")) return R.drawable.maggi;
        if (name.contains("soft") || name.contains("drink")) return R.drawable.soft_drink;
        if (name.contains("chips") || name.contains("fries")) return R.drawable.frenchfire;
        if (name.contains("coffee") || name.contains("cocoa")) return R.drawable.coffee;
        if (name.contains("dessert")) return R.drawable.deasert;
        if (name.contains("south") || name.contains("indian")) return R.drawable.southindia;
        return R.drawable.fastfood; // Default fallback
    }

    public void updateCategories(List<Category> newCategories) {
        Log.d(TAG, "updateCategories called with " + newCategories.size() + " categories");
        this.categories.clear();
        this.categories.addAll(newCategories);
        Log.d(TAG, "Adapter now has " + this.categories.size() + " categories");
        notifyDataSetChanged();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView categoryCard;
        ImageView categoryImage;
        TextView categoryName;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryCard = itemView.findViewById(R.id.categoryCard);
            categoryImage = itemView.findViewById(R.id.categoryImage);
            categoryName = itemView.findViewById(R.id.categoryName);
        }
    }
}
