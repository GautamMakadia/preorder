package com.example.preorder.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.preorder.R;
// import com.example.preorder.activity.LoginActivity;
import com.example.preorder.schema.customer.CustomerResponse;
import com.example.preorder.service.ApiService;
import com.example.preorder.api.ApiClient;
import com.example.preorder.utils.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {
    
    private static final String TAG = "ProfileFragment";
    
    private TextView fullNameText;
    private TextView usernameText;
    private TextView emailText;
    private TextView phoneText;
    private CardView orderHistoryCard;
    private CardView settingsCard;
    private Button logoutButton;
    
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "ProfileFragment created");
        sessionManager = new SessionManager(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated called");
        
        initializeViews(view);
        setupClickListeners();
        loadUserData();
    }

    private void initializeViews(View view) {
        fullNameText = view.findViewById(R.id.fullNameText);
        usernameText = view.findViewById(R.id.usernameText);
        emailText = view.findViewById(R.id.emailText);
        phoneText = view.findViewById(R.id.phoneText);
        orderHistoryCard = view.findViewById(R.id.orderHistoryCard);
        settingsCard = view.findViewById(R.id.settingsCard);
        logoutButton = view.findViewById(R.id.logoutButton);
        
        // Initialize API service
        apiService = ApiClient.getApiService(sessionManager);
        
        Log.d(TAG, "Views initialized");
    }

    private void setupClickListeners() {
        orderHistoryCard.setOnClickListener(v -> {
            Log.d(TAG, "Order history clicked");
            // TODO: Navigate to order history or show detailed orders
            // This could open a detailed orders activity or fragment
        });

        settingsCard.setOnClickListener(v -> {
            Log.d(TAG, "Settings clicked");
            // TODO: Navigate to settings
            // This could open a settings activity or fragment
        });

        logoutButton.setOnClickListener(v -> {
            Log.d(TAG, "Logout button clicked");
            logout();
        });
    }

    private void loadUserData() {
        // Show loading state
        fullNameText.setText("Loading...");
        usernameText.setText("@loading...");
        emailText.setText("Loading email...");
        phoneText.setText("Loading phone...");
        
        // Fetch customer profile from API
        Call<CustomerResponse> call = apiService.getCustomerProfile();
        call.enqueue(new Callback<CustomerResponse>() {
            @Override
            public void onResponse(Call<CustomerResponse> call, Response<CustomerResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CustomerResponse customer = response.body();
                    updateUI(customer);
                    Log.d(TAG, "Customer profile loaded: " + customer.toString());
                } else {
                    Log.e(TAG, "Failed to load customer profile: " + response.code());
                    showError("Failed to load profile data");
                    loadFallbackData();
                }
            }

            @Override
            public void onFailure(Call<CustomerResponse> call, Throwable t) {
                Log.e(TAG, "Error loading customer profile", t);
                showError("Network error: " + t.getMessage());
                loadFallbackData();
            }
        });
    }
    
    private void updateUI(CustomerResponse customer) {
        // Update UI with customer data
        fullNameText.setText(customer.getName() != null ? customer.getName() : "N/A");
        
        // Get username from UserDTO if available
        String username = "unknown";
        if (customer.getUser() != null && customer.getUser().getEmail() != null) {
            String email = customer.getUser().getEmail();
            username = email.split("@")[0]; // Use email prefix as username
        }
        usernameText.setText("@" + username);
        
        // Get email from UserDTO
        String email = "No email provided";
        if (customer.getUser() != null && customer.getUser().getEmail() != null) {
            email = customer.getUser().getEmail();
        }
        emailText.setText(email);
        
        // Format phone number
        String phone = "No phone provided";
        if (customer.getPhone() != null) {
            phone = "+91 " + customer.getPhone();
        }
        phoneText.setText(phone);
    }
    
    private void loadFallbackData() {
        // Load basic data from SessionManager as fallback
        fullNameText.setText("User");
        usernameText.setText("@user");
        emailText.setText("user@example.com");
        phoneText.setText("No phone available");
    }
    
    private void showError(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    private void logout() {
        Log.d(TAG, "Logging out user");
        
        // Clear session data
        sessionManager.logout();
        
        // TODO: Navigate back to login activity when LoginActivity is available
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh user data when fragment becomes visible
        loadUserData();
    }
}
