package com.example.preorder.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.R;
import com.example.preorder.adapters.OrderDetailAdapter;
import com.example.preorder.api.ApiClient;
import com.example.preorder.schema.order.OrderResponse;
import com.example.preorder.service.ApiService;
import com.example.preorder.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderDetailFragment extends Fragment {
    
    private static final String TAG = "OrderDetailFragment";
    private static final String ARG_ORDER_ID = "order_id";
    
    private TextView orderIdText;
    private TextView orderStatusText;
    private TextView canteenNameText;
    private TextView orderDateText;
    private TextView totalItemsText;
    private TextView totalAmountText;
    private RecyclerView orderItemsRecyclerView;
    
    private OrderDetailAdapter orderDetailAdapter;
    private SessionManager sessionManager;
    
    public static OrderDetailFragment newInstance(Long orderId) {
        OrderDetailFragment fragment = new OrderDetailFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_ORDER_ID, orderId);
        fragment.setArguments(args);
        return fragment;
    }
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_detail, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initializeViews(view);
        setupRecyclerView();
        
        sessionManager = new SessionManager(requireContext());
        
        Long orderId = null;
        if (getArguments() != null) {
            orderId = getArguments().getLong(ARG_ORDER_ID);
        }
        
        if (orderId != null && orderId > 0) {
            fetchOrderDetails(orderId);
        } else {
            Log.e(TAG, "No order ID provided");
            Toast.makeText(getContext(), "Invalid order ID", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void initializeViews(View view) {
        orderIdText = view.findViewById(R.id.orderIdText);
        orderStatusText = view.findViewById(R.id.orderStatusText);
        canteenNameText = view.findViewById(R.id.canteenNameText);
        orderDateText = view.findViewById(R.id.orderDateText);
        totalItemsText = view.findViewById(R.id.totalItemsText);
        totalAmountText = view.findViewById(R.id.totalAmountText);
        orderItemsRecyclerView = view.findViewById(R.id.orderItemsRecyclerView);
    }
    
    private void setupRecyclerView() {
        orderDetailAdapter = new OrderDetailAdapter();
        orderItemsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        orderItemsRecyclerView.setAdapter(orderDetailAdapter);
    }
    
    private void fetchOrderDetails(Long orderId) {
        ApiService apiService = ApiClient.getClient(sessionManager).create(ApiService.class);
        
        // For now, we'll use the existing getOrders() endpoint and filter by ID
        // In a real app, you'd have a getOrderById(orderId) endpoint
        Call<java.util.List<OrderResponse>> call = apiService.getOrders();
        
        call.enqueue(new Callback<java.util.List<OrderResponse>>() {
            @Override
            public void onResponse(Call<java.util.List<OrderResponse>> call, Response<java.util.List<OrderResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    java.util.List<OrderResponse> orders = response.body();
                    
                    // Find the order with matching ID
                    OrderResponse targetOrder = null;
                    for (OrderResponse order : orders) {
                        if (order.getId().equals(orderId)) {
                            targetOrder = order;
                            break;
                        }
                    }
                    
                    if (targetOrder != null) {
                        displayOrderDetails(targetOrder);
                    } else {
                        Log.e(TAG, "Order not found with ID: " + orderId);
                        Toast.makeText(getContext(), "Order not found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e(TAG, "Failed to fetch order details: " + response.code());
                    Toast.makeText(getContext(), "Failed to load order details", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<java.util.List<OrderResponse>> call, Throwable t) {
                Log.e(TAG, "Error fetching order details", t);
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void displayOrderDetails(OrderResponse order) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                // Set order header info
                orderIdText.setText("Order #" + order.getId());
                orderStatusText.setText(order.getStatus());
                canteenNameText.setText(order.getCanteen() != null && order.getCanteen().getName() != null ? order.getCanteen().getName() : "Unknown Canteen");
                
                // Format and set order date
                orderDateText.setText("Today");
                
                // Set order summary
                totalItemsText.setText(String.valueOf(order.getItemCount()));
                totalAmountText.setText("₹" + order.getTotal());
                
                // Set order items in RecyclerView
                if (order.getOrderItems() != null) {
                    orderDetailAdapter.setOrderItems(order.getOrderItems());
                }
                
                // Set status color
                setStatusColor(order.getStatus());
            });
        }
    }
    
    private void setStatusColor(String status) {
        int color;
        switch (status.toUpperCase()) {
            case "PENDING":
                color = getResources().getColor(android.R.color.holo_orange_dark, null);
                break;
            case "CONFIRMED":
                color = getResources().getColor(android.R.color.holo_blue_dark, null);
                break;
            case "PREPARING":
                color = getResources().getColor(android.R.color.holo_purple, null);
                break;
            case "READY":
                color = getResources().getColor(android.R.color.holo_green_dark, null);
                break;
            case "COMPLETED":
                color = getResources().getColor(android.R.color.holo_green_light, null);
                break;
            case "CANCELLED":
                color = getResources().getColor(android.R.color.holo_red_dark, null);
                break;
            default:
                color = getResources().getColor(android.R.color.darker_gray, null);
                break;
        }
        orderStatusText.setTextColor(color);
    }
}
