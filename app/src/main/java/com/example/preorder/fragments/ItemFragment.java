package com.example.preorder.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.R;
import com.example.preorder.adapters.ItemAdapter;
import com.example.preorder.api.ApiClient;
import com.example.preorder.schema.item.ItemResponse;
import com.example.preorder.service.ApiService;
import com.example.preorder.utils.CartManager;
import com.example.preorder.utils.SessionManager;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ItemFragment extends Fragment {

    private static final String TAG = "ItemFragment";
    
    private RecyclerView menuItemsRecyclerView;
    private ItemAdapter menuItemAdapter;
    private CircularProgressIndicator progressBar;
    private TextView errorMessage;
    private TextView welcomeText;
    private MaterialCardView errorCard;
    private CartManager cartManager;
    private ApiService apiService;
    
    private int canteenId;
    private String canteenName;
    private int categoryId;
    private String categoryName;
    private List<ItemResponse> menuItems;
    private long lastDataHash = 0; // For optimistic updates

    public static ItemFragment newInstance(int canteenId, String canteenName, int categoryId, String categoryName) {
        ItemFragment fragment = new ItemFragment();
        Bundle args = new Bundle();
        args.putInt("canteenId", canteenId);
        args.putString("canteenName", canteenName);
        args.putInt("categoryId", categoryId);
        args.putString("categoryName", categoryName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "ItemFragment created");
        
        if (getArguments() != null) {
            canteenId = getArguments().getInt("canteenId", 0);
            canteenName = getArguments().getString("canteenName", "");
            categoryId = getArguments().getInt("categoryId", 0);
            categoryName = getArguments().getString("categoryName", "");
        }
        
        cartManager = CartManager.getInstance();
        menuItems = new ArrayList<>();
        
        // Initialize API service
        SessionManager sessionManager = new SessionManager(requireContext());
        apiService = ApiClient.getClient(sessionManager).create(ApiService.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_item, container, false);
        
        initializeViews(view);
        setupRecyclerView();
        loadMenuItems();
        
        return view;
    }

    private void initializeViews(View view) {
        menuItemsRecyclerView = view.findViewById(R.id.menuItemsRecyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        errorMessage = view.findViewById(R.id.errorMessage);
        errorCard = view.findViewById(R.id.errorCard);
        welcomeText = view.findViewById(R.id.welcomeText);
        
        // Set category name in welcome text
        if (categoryName != null) {
            welcomeText.setText(categoryName);
        }
        
        Log.d(TAG, "Views initialized");
    }

    private void setupRecyclerView() {
        // Setup RecyclerView with LinearLayoutManager for single column
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        menuItemsRecyclerView.setLayoutManager(linearLayoutManager);
        
        menuItemAdapter = new ItemAdapter(getContext(), menuItems);
        menuItemsRecyclerView.setAdapter(menuItemAdapter);
        
        Log.d(TAG, "RecyclerView setup with LinearLayoutManager");
    }

    private void loadMenuItems() {
        Log.d(TAG, "Loading menu items for canteen ID: " + canteenId);
        showLoading(true);
        
        apiService.getCanteenItems(canteenId).enqueue(new Callback<List<ItemResponse>>() {
            @Override
            public void onResponse(Call<List<ItemResponse>> call, Response<List<ItemResponse>> response) {
                if (getContext() == null) return; // Fragment not attached
                
                Log.d(TAG, "API Response received. Success: " + response.isSuccessful() + ", Code: " + response.code());
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    List<ItemResponse> newItems = response.body();
                    long newDataHash = calculateDataHash(newItems);
                    
                    // Only update UI if data has actually changed
                    if (newDataHash != lastDataHash) {
                        Log.d(TAG, "Data changed, updating UI with " + newItems.size() + " items");
                        menuItems.clear();
                        menuItems.addAll(newItems);
                        menuItemAdapter.updateMenuItems(menuItems);
                        lastDataHash = newDataHash;
                        
                        if (menuItems.isEmpty()) {
                            showError("No menu items available for this canteen.");
                        }
                    } else {
                        Log.d(TAG, "Data unchanged, skipping UI update");
                    }
                } else {
                    showError("Failed to load menu items. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<List<ItemResponse>> call, Throwable t) {
                if (getContext() == null) return; // Fragment not attached
                
                Log.e(TAG, "API call failed", t);
                showLoading(false);
                showError("Network error. Please check your connection and try again.");
            }
        });
    }
    
    private long calculateDataHash(List<ItemResponse> items) {
        if (items == null || items.isEmpty()) return 0;
        
        long hash = 1;
        for (ItemResponse item : items) {
            hash = 31 * hash + (item.getId() != null ? item.getId().hashCode() : 0);
            hash = 31 * hash + (item.getName() != null ? item.getName().hashCode() : 0);
            hash = 31 * hash + (item.getPrice() != null ? item.getPrice().hashCode() : 0);
            hash = 31 * hash + (item.getImageUrl() != null ? item.getImageUrl().hashCode() : 0);
            hash = 31 * hash + (item.getIsAvailable() != null ? item.getIsAvailable().hashCode() : 0);
            // Include sub-item types in hash calculation
            if (item.getSubItemTypes() != null) {
                for (var subType : item.getSubItemTypes()) {
                    hash = 31 * hash + (subType.getId() != null ? subType.getId().hashCode() : 0);
                    hash = 31 * hash + (subType.getName() != null ? subType.getName().hashCode() : 0);
                    hash = 31 * hash + subType.getExtraPrice();
                }
            }
        }
        return hash;
    }

    private void showLoading(boolean show) {
        Log.d(TAG, "showLoading(" + show + ")");
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (menuItemsRecyclerView != null) {
            menuItemsRecyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
        }
        if (errorCard != null) {
            errorCard.setVisibility(View.GONE);
        }
    }

    private void showError(String message) {
        Log.d(TAG, "showError: " + message);
        if (errorMessage != null) {
            errorMessage.setText(message);
        }
        if (errorCard != null) {
            errorCard.setVisibility(View.VISIBLE);
        }
        if (menuItemsRecyclerView != null) {
            menuItemsRecyclerView.setVisibility(View.GONE);
        }
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
    }

    public void refreshMenuItems() {
        if (menuItems.isEmpty()) {
            loadMenuItems();
        }
    }
}
