package com.example.preorder.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.R;
import com.example.preorder.adapters.CartAdapter;
import com.example.preorder.schema.cart.CartItemResponse;
import com.example.preorder.utils.CartManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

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
    }
    
    @Override
    public void onCartUpdated(int itemCount) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                loadCartItems();
            });
        }
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (cartManager != null) {
            cartManager.removeCartUpdateListener(this);
        }
    }
}
