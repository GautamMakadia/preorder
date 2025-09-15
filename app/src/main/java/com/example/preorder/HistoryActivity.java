package com.example.preorder;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.adapters.OrderHistoryAdapter;
import com.example.preorder.api.ApiClient;
import com.example.preorder.models.OrderHistory;
import com.example.preorder.service.ApiService;
import com.example.preorder.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryActivity extends AppCompatActivity {

    private static final String TAG = "HistoryActivity";
    
    private RecyclerView recyclerViewHistory;
    private OrderHistoryAdapter orderHistoryAdapter;
    private List<OrderHistory> orderHistoryList;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Initialize session manager
        sessionManager = new SessionManager(this);
        
        // Initialize API service with session manager for X-USER-ID header
        apiService = ApiClient.getApiService(sessionManager);

        // Initialize views
        initViews();
        
        // Set click listeners
        setClickListeners();
        
        // Load order history
        loadOrderHistory();
    }

    private void initViews() {
        recyclerViewHistory = findViewById(R.id.recyclerViewHistory);
        
        // Initialize order history list and adapter
        orderHistoryList = new ArrayList<>();
        orderHistoryAdapter = new OrderHistoryAdapter(this, orderHistoryList);
        
        // Set up RecyclerView
        recyclerViewHistory.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewHistory.setAdapter(orderHistoryAdapter);
    }

    private void setClickListeners() {
        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
        });
    }
    
    private void loadOrderHistory() {
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Please log in to view order history", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Call<List<OrderHistory>> call = apiService.getOrderHistory();
        call.enqueue(new Callback<List<OrderHistory>>() {
            @Override
            public void onResponse(Call<List<OrderHistory>> call, Response<List<OrderHistory>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    orderHistoryList.clear();
                    orderHistoryList.addAll(response.body());
                    orderHistoryAdapter.notifyDataSetChanged();
                    
                    if (orderHistoryList.isEmpty()) {
                        Toast.makeText(HistoryActivity.this, "No order history found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e(TAG, "Failed to load order history: " + response.code());
                    Toast.makeText(HistoryActivity.this, "Failed to load order history", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<OrderHistory>> call, Throwable t) {
                Log.e(TAG, "Error loading order history", t);
                Toast.makeText(HistoryActivity.this, "Error loading order history: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
} 