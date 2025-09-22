package com.example.preorder.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.R;
import com.example.preorder.adapters.CartAdapter;
import com.example.preorder.api.ApiClient;
import com.example.preorder.schema.cart.CartItemResponse;
import com.example.preorder.schema.order.OrderRequest;
import com.example.preorder.schema.order.OrderResponse;
import com.example.preorder.service.ApiService;
import com.example.preorder.utils.CartManager;
import com.example.preorder.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartFragment extends Fragment implements CartManager.CartUpdateListener {

    private static final String TAG = "CartFragment";

    private RecyclerView recyclerViewCart;
    private LinearLayout emptyCartContainer;
    private TextView emptyCartText;
    private TextView totalPriceText;
    private MaterialButton checkoutButton;
    private ProgressBar loadingProgress;
    private CartAdapter cartAdapter;
    private List<CartItemResponse> cartItems;
    private CartManager cartManager;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "CartFragment created");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);
        
        initializeViews(view);
        setupRecyclerView();
        setupCartManager();
        loadCartItems();
        
        return view;
    }
    
    private void initializeViews(View view) {
        recyclerViewCart = view.findViewById(R.id.cartRecyclerView);
        emptyCartContainer = view.findViewById(R.id.emptyCartContainer);
        emptyCartText = view.findViewById(R.id.emptyCartText);
        totalPriceText = view.findViewById(R.id.totalPriceText);
        checkoutButton = view.findViewById(R.id.checkoutButton);
        loadingProgress = view.findViewById(R.id.loadingProgress);
    }
    
    private void setupRecyclerView() {
        recyclerViewCart.setLayoutManager(new LinearLayoutManager(getContext()));
        cartItems = new ArrayList<>();
        cartAdapter = new CartAdapter(getContext(), cartItems);
        recyclerViewCart.setAdapter(cartAdapter);
    }
    
    private void setupCartManager() {
        cartManager = CartManager.getInstance();
        cartManager.addCartUpdateListener(this);
    }
    
    private void loadCartItems() {
        // Load cart items directly without loading screen
        cartItems.clear();
        cartItems.addAll(cartManager.getCartItems());
        cartAdapter.updateCartItems(cartItems);
        updateUI();
    }
    
    private void showLoading(boolean show) {
        if (loadingProgress != null) {
            loadingProgress.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (recyclerViewCart != null) {
            recyclerViewCart.setVisibility(show ? View.GONE : View.VISIBLE);
        }
        if (emptyCartContainer != null) {
            emptyCartContainer.setVisibility(View.GONE);
        }
    }
    
    private void updateUI() {
        if (cartItems.isEmpty()) {
            showEmptyCart();
        } else {
            showCartItems();
        }
    }
    
    private void showEmptyCart() {
        emptyCartContainer.setVisibility(View.VISIBLE);
        recyclerViewCart.setVisibility(View.GONE);
        totalPriceText.setText("Total: ₹0");
        checkoutButton.setEnabled(false);
    }
    
    private void showCartItems() {
        emptyCartContainer.setVisibility(View.GONE);
        recyclerViewCart.setVisibility(View.VISIBLE);
        totalPriceText.setText("Total: ₹" + String.format("%.0f", cartManager.getTotalPrice()));
        checkoutButton.setEnabled(true);
        
        // Set checkout button click listener
        checkoutButton.setOnClickListener(v -> showCheckoutConfirmation());
    }
    
    @Override
    public void onCartUpdated(int itemCount) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                loadCartItems();
            });
        }
    }
    
    private void showCheckoutConfirmation() {
        if (cartItems.isEmpty()) {
            Toast.makeText(getContext(), "Your cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }
        
        double totalPrice = cartManager.getTotalPrice();
        int itemCount = cartManager.getTotalItemCount();
        
        new AlertDialog.Builder(getContext())
            .setTitle("Confirm Order")
            .setMessage(String.format(
                "You are about to place an order with %d items for ₹%.0f.\n\n" +
                "⚠️ Warning: Once the order is placed, it cannot be changed or cancelled.\n\n" +
                "Do you want to proceed?",
                itemCount, totalPrice
            ))
            .setPositiveButton("Place Order", (dialog, which) -> proceedToCheckout())
            .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
            .setCancelable(false)
            .show();
    }
    
    private void proceedToCheckout() {
        checkoutButton.setEnabled(false);
        checkoutButton.setText("Placing Order...");
        
        // Fetch fresh cart items from server to construct order request
        SessionManager sessionManager = new SessionManager(getContext());
        ApiService apiService = ApiClient.getClient(sessionManager).create(ApiService.class);
        
        String canteenIdStr = cartManager.getCurrentCanteenId();
        if (canteenIdStr == null) {
            Toast.makeText(getContext(), "Error: No canteen selected", Toast.LENGTH_SHORT).show();
            resetCheckoutButton();
            return;
        }
        
        Long canteenId = Long.parseLong(canteenIdStr);
        
        // Fetch cart items from server
        Call<List<CartItemResponse>> call = apiService.getCartByCanteen(canteenId);
        call.enqueue(new Callback<List<CartItemResponse>>() {
            @Override
            public void onResponse(Call<List<CartItemResponse>> call, Response<List<CartItemResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<CartItemResponse> serverCartItems = response.body();
                    createOrderFromCartItems(serverCartItems, canteenId, sessionManager);
                } else {
                    Log.e(TAG, "Failed to fetch cart items: " + response.code());
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Failed to fetch cart items", Toast.LENGTH_SHORT).show();
                            resetCheckoutButton();
                        });
                    }
                }
            }
            
            @Override
            public void onFailure(Call<List<CartItemResponse>> call, Throwable t) {
                Log.e(TAG, "Cart fetch failed", t);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        resetCheckoutButton();
                    });
                }
            }
        });
    }
    
    private void createOrderFromCartItems(List<CartItemResponse> serverCartItems, Long canteenId, SessionManager sessionManager) {
        // Construct OrderRequest
        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setCanteenId(canteenId);
        
        // Calculate total item count and collect cart item IDs
        int totalItemCount = 0;
        Set<Long> cartItemIds = new HashSet<>();
        
        for (CartItemResponse cartItem : serverCartItems) {
            if (cartItem.getId() != null) {
                cartItemIds.add(cartItem.getId());
                totalItemCount += cartItem.getQuantity();
            }
        }
        
        orderRequest.setItemCount(totalItemCount);
        orderRequest.setCartItemIds(cartItemIds);
        orderRequest.setStatus("CREATED");
        
        Log.d(TAG, "Creating order with " + totalItemCount + " items from " + cartItemIds.size() + " cart entries");
        
        // Create order via API
        ApiService apiService = ApiClient.getClient(sessionManager).create(ApiService.class);
        Call<OrderResponse> orderCall = apiService.createOrder(orderRequest);
        
        orderCall.enqueue(new Callback<OrderResponse>() {
            @Override
            public void onResponse(Call<OrderResponse> call, Response<OrderResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    OrderResponse order = response.body();
                    Log.d(TAG, "Order created successfully: " + order.getId());
                    
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Order placed successfully!", Toast.LENGTH_LONG).show();
                            cartManager.clearCart();
                            
                            // Navigate to orders fragment
                            try {
                                Navigation.findNavController(requireView()).navigate(R.id.ordersFragment);
                            } catch (Exception e) {
                                Log.e(TAG, "Navigation failed", e);
                            }
                        });
                    }
                } else {
                    Log.e(TAG, "Order creation failed: " + response.code() + " - " + response.message());
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Failed to place order: " + response.message(), Toast.LENGTH_LONG).show();
                            resetCheckoutButton();
                        });
                    }
                }
            }
            
            @Override
            public void onFailure(Call<OrderResponse> call, Throwable t) {
                Log.e(TAG, "Order creation failed", t);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        resetCheckoutButton();
                    });
                }
            }
        });
    }
    
    private void resetCheckoutButton() {
        checkoutButton.setEnabled(true);
        checkoutButton.setText("Checkout");
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (cartManager != null) {
            cartManager.removeCartUpdateListener(this);
        }
    }
}
