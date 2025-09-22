package com.example.preorder.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.R;
import com.example.preorder.adapters.OrderAdapter;
import com.example.preorder.api.ApiClient;
import com.example.preorder.schema.order.OrderResponse;
import com.example.preorder.service.ApiService;
import com.example.preorder.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrdersFragment extends Fragment {
    
    private static final String TAG = "OrdersFragment";
    
    private RecyclerView ordersRecyclerView;
    private ProgressBar progressBar;
    private TextView errorMessage;
    private TextView emptyOrdersText;
    
    private ApiService apiService;
    private OrderAdapter orderAdapter;
    private List<OrderResponse> orders;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "OrdersFragment created");
        
        // Initialize API service
        SessionManager sessionManager = new SessionManager(requireContext());
        apiService = ApiClient.getClient(sessionManager).create(ApiService.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        return inflater.inflate(R.layout.fragment_orders, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated called");
        
        initializeViews(view);
        setupRecyclerView();
        loadOrders();
    }

    private void initializeViews(View view) {
        ordersRecyclerView = view.findViewById(R.id.ordersRecyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        errorMessage = view.findViewById(R.id.errorMessage);
        emptyOrdersText = view.findViewById(R.id.emptyOrdersText);
        
        Log.d(TAG, "Views initialized");
    }

    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        ordersRecyclerView.setLayoutManager(layoutManager);
        
        orders = new ArrayList<>();
        orderAdapter = new OrderAdapter(getContext(), orders);
        ordersRecyclerView.setAdapter(orderAdapter);
        
        // Set click listener for order cards
        orderAdapter.setOnOrderClickListener(order -> {
            // Navigate to order detail fragment
            Bundle args = new Bundle();
            args.putLong("order_id", order.getId());
            
            try {
                androidx.navigation.Navigation.findNavController(requireView())
                    .navigate(R.id.action_orders_to_order_detail, args);
            } catch (Exception e) {
                Log.e(TAG, "Navigation to order detail failed", e);
            }
        });
        
        Log.d(TAG, "RecyclerView setup completed");
    }

    private void loadOrders() {
        Log.d(TAG, "Loading orders from API");
        showLoading(true);
        
        apiService.getOrders().enqueue(new Callback<List<OrderResponse>>() {
            @Override
            public void onResponse(Call<List<OrderResponse>> call, Response<List<OrderResponse>> response) {
                if (getContext() == null) return;
                
                Log.d(TAG, "API Response received. Success: " + response.isSuccessful());
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    orders.clear();
                    orders.addAll(response.body());
                    orderAdapter.notifyDataSetChanged();
                    
                    if (orders.isEmpty()) {
                        showEmptyState();
                    } else {
                        showOrdersList();
                    }
                    Log.d(TAG, "Loaded " + orders.size() + " orders");
                } else {
                    showError("Failed to load orders. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<List<OrderResponse>> call, Throwable t) {
                if (getContext() == null) return;
                
                Log.e(TAG, "API call failed", t);
                showLoading(false);
                showError("Network error. Please check your connection and try again.");
            }
        });
    }

    private void showLoading(boolean show) {
        Log.d(TAG, "showLoading(" + show + ")");
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (ordersRecyclerView != null) {
            ordersRecyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
        }
        if (errorMessage != null) {
            errorMessage.setVisibility(View.GONE);
        }
        if (emptyOrdersText != null) {
            emptyOrdersText.setVisibility(View.GONE);
        }
    }

    private void showError(String message) {
        Log.d(TAG, "showError: " + message);
        if (errorMessage != null) {
            errorMessage.setText(message);
            errorMessage.setVisibility(View.VISIBLE);
        }
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
        if (ordersRecyclerView != null) {
            ordersRecyclerView.setVisibility(View.GONE);
        }
        if (emptyOrdersText != null) {
            emptyOrdersText.setVisibility(View.GONE);
        }
    }

    private void showEmptyState() {
        Log.d(TAG, "showEmptyState");
        if (emptyOrdersText != null) {
            emptyOrdersText.setVisibility(View.VISIBLE);
        }
        if (ordersRecyclerView != null) {
            ordersRecyclerView.setVisibility(View.GONE);
        }
        if (errorMessage != null) {
            errorMessage.setVisibility(View.GONE);
        }
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
    }

    private void showOrdersList() {
        if (ordersRecyclerView != null) {
            ordersRecyclerView.setVisibility(View.VISIBLE);
        }
        if (emptyOrdersText != null) {
            emptyOrdersText.setVisibility(View.GONE);
        }
        if (errorMessage != null) {
            errorMessage.setVisibility(View.GONE);
        }
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh orders when fragment becomes visible
        loadOrders();
    }
}
