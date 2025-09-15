package com.example.preorder.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.navigation.Navigation;
import com.google.android.material.card.MaterialCardView;

import com.example.preorder.R;
import com.example.preorder.adapters.CategoryAdapter;
import com.example.preorder.api.ApiClient;
import com.example.preorder.models.Category;
import com.example.preorder.service.ApiService;
import com.example.preorder.schema.category.CategoryResponse;
import com.example.preorder.utils.SessionManager;
import com.example.preorder.utils.CartManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryFragment extends Fragment implements CategoryAdapter.OnCategoryClickListener {

    private static final String TAG = "CategoryFragment";
    
    private RecyclerView recyclerViewCategories;
    private CategoryAdapter categoryAdapter;
    private ProgressBar progressBar;
    private MaterialCardView errorCard;
    
    private int canteenId;
    private String canteenName;
    private List<Category> categories;
    private ApiService apiService;
    private SessionManager sessionManager;
    private long lastDataHash = 0; // For optimistic updates

    public interface OnCategorySelectedListener {
        void onCategorySelected(Category category);
    }

    public static CategoryFragment newInstance(int canteenId, String canteenName) {
        CategoryFragment fragment = new CategoryFragment();
        Bundle args = new Bundle();
        args.putInt("canteenId", canteenId);
        args.putString("canteenName", canteenName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "CategoryFragment created");
        
        if (getArguments() != null) {
            canteenId = getArguments().getInt("canteenId", 0);
            canteenName = getArguments().getString("canteenName", "");
        }
        Log.d(TAG, "CategoryFragment created for canteenId: " + canteenId);
        
        // Set current canteen for cart operations
        CartManager.getInstance().setCurrentCanteen(String.valueOf(canteenId));
        
        categories = new ArrayList<>();
        
        // Initialize API service
        sessionManager = new SessionManager(getContext());
        apiService = ApiClient.getApiService(sessionManager);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        View view = inflater.inflate(R.layout.fragment_category, container, false);
        
        initializeViews(view);
        setupRecyclerView();
        loadCategories();
        
        return view;
    }

    private void initializeViews(View view) {
        recyclerViewCategories = view.findViewById(R.id.recyclerViewCategories);
        progressBar = view.findViewById(R.id.progressBar);
        errorCard = view.findViewById(R.id.errorCard);
        
        // Initialize header views
        TextView canteenNameText = view.findViewById(R.id.canteenNameText);
        if (canteenNameText != null && canteenName != null) {
            canteenNameText.setText(canteenName);
        }
        
        Log.d(TAG, "Views initialized");
    }

    private void setupRecyclerView() {
        Log.d(TAG, "Setting up RecyclerView");
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        recyclerViewCategories.setLayoutManager(linearLayoutManager);
        
        categoryAdapter = new CategoryAdapter(getContext(), categories, this);
        recyclerViewCategories.setAdapter(categoryAdapter);
        Log.d(TAG, "CategoryAdapter set to RecyclerView");
    }

    private void loadCategories() {
        Log.d(TAG, "Loading categories for canteenId: " + canteenId);
        showLoading(true);
        
        apiService.getCategories((long) canteenId).enqueue(new Callback<List<CategoryResponse>>() {
            @Override
            public void onResponse(Call<List<CategoryResponse>> call, Response<List<CategoryResponse>> response) {
                if (getContext() == null) return;
                
                Log.d(TAG, "API Response received. Success: " + response.isSuccessful());
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    List<Category> newCategories = new ArrayList<>();
                    for (CategoryResponse categoryResponse : response.body()) {
                        Category category = new Category();
                        category.setId(categoryResponse.getId().intValue());
                        category.setName(categoryResponse.getName());
                        category.setImageUrl(categoryResponse.getImageUrl());
                        newCategories.add(category);
                    }
                    
                    long newDataHash = calculateDataHash(newCategories);
                    
                    // Only update UI if data has actually changed
                    if (newDataHash != lastDataHash) {
                        Log.d(TAG, "Data changed, updating UI with " + newCategories.size() + " categories");
                        categoryAdapter.updateCategories(newCategories);
                        categories.clear();
                        categories.addAll(newCategories);
                        lastDataHash = newDataHash;
                        
                        if (newCategories.isEmpty()) {
                            showError("No categories available for this canteen.");
                        }
                    } else {
                        Log.d(TAG, "Data unchanged, skipping UI update");
                    }
                } else {
                    showError("Failed to load categories. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<List<CategoryResponse>> call, Throwable t) {
                if (getContext() == null) return;
                
                Log.e(TAG, "API call failed: " + t.getMessage());
                showLoading(false);
                showError("Network error. Please check your connection.");
            }
        });
    }

    private void showLoading(boolean show) {
        if (progressBar != null && recyclerViewCategories != null && errorCard != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
            recyclerViewCategories.setVisibility(show ? View.GONE : View.VISIBLE);
            errorCard.setVisibility(View.GONE);
        }
    }

    private void showError(String message) {
        if (errorCard != null && recyclerViewCategories != null && progressBar != null) {
            TextView errorText = errorCard.findViewById(R.id.errorMessage);
            if (errorText != null) {
                errorText.setText(message);
            }
            errorCard.setVisibility(View.VISIBLE);
            recyclerViewCategories.setVisibility(View.GONE);
            progressBar.setVisibility(View.GONE);
        }
    }

    @Override
    public void onCategoryClick(Category category) {
        Log.d(TAG, "Category selected: " + category.getName());
        
        Bundle args = new Bundle();
        args.putInt("canteenId", canteenId);
        args.putString("canteenName", canteenName);
        args.putInt("categoryId", category.getId());
        args.putString("categoryName", category.getName());
        
        Navigation.findNavController(requireView())
                .navigate(R.id.action_category_to_items, args);
    }

    public void setOnCategorySelectedListener(OnCategorySelectedListener listener) {
        // This method is kept for backward compatibility with CanteenActivity
    }

    public void refreshCategories() {
        if (categories != null && categories.isEmpty()) {
            loadCategories();
        }
    }
    
    private long calculateDataHash(List<Category> categories) {
        if (categories == null || categories.isEmpty()) return 0;
        
        long hash = 1;
        for (Category category : categories) {
            hash = 31 * hash + category.getId();
            hash = 31 * hash + (category.getName() != null ? category.getName().hashCode() : 0);
            hash = 31 * hash + (category.getImageUrl() != null ? category.getImageUrl().hashCode() : 0);
        }
        return hash;
    }
}
