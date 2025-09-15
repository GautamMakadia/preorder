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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.preorder.R;
import com.example.preorder.adapters.CanteenAdapter;
import com.example.preorder.api.ApiClient;
import com.example.preorder.schema.canteen.CanteenResponse;
import com.example.preorder.schema.cart.CartItemResponse;
import com.example.preorder.service.ApiService;
import com.example.preorder.utils.CartManager;
import com.example.preorder.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CanteenFragment extends Fragment implements CanteenAdapter.OnCanteenClickListener {
    
    private static final String TAG = "CanteenFragment";
    
    private RecyclerView recyclerViewCanteens;
    private CanteenAdapter canteenAdapter;
    private ProgressBar progressBar;
    private TextView errorMessage;
    
    private ApiService apiService;
    private List<CanteenResponse> canteens = new ArrayList<>();
    private long lastDataHash = 0; // For optimistic updates

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "CanteenFragment created");
        
        // Initialize API service
        SessionManager sessionManager = new SessionManager(requireContext());
        apiService = ApiClient.getClient(sessionManager).create(ApiService.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        return inflater.inflate(R.layout.fragment_canteen, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated called");
        
        initializeViews(view);
        setupRecyclerView();
        loadCanteens();
    }

    private void initializeViews(View view) {
        recyclerViewCanteens = view.findViewById(R.id.recyclerViewCanteens);
        progressBar = view.findViewById(R.id.progressBar);
        errorMessage = view.findViewById(R.id.errorMessage);
        
        Log.d(TAG, "Views initialized - RecyclerView: " + (recyclerViewCanteens != null) + 
                   ", ProgressBar: " + (progressBar != null) + 
                   ", ErrorMessage: " + (errorMessage != null));
    }

    private void setupRecyclerView() {
        Log.d(TAG, "Setting up RecyclerView");
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerViewCanteens.setLayoutManager(layoutManager);
        
        canteenAdapter = new CanteenAdapter(getContext(), canteens);
        canteenAdapter.setOnCanteenClickListener(this);
        recyclerViewCanteens.setAdapter(canteenAdapter);
        Log.d(TAG, "CanteenAdapter set to RecyclerView");
    }

    private void loadCanteens() {
        Log.d(TAG, "Loading canteens from API");
        showLoading(true);
        
        apiService.getCanteens().enqueue(new Callback<List<CanteenResponse>>() {
            @Override
            public void onResponse(Call<List<CanteenResponse>> call, Response<List<CanteenResponse>> response) {
                if (getContext() == null) return;
                
                Log.d(TAG, "API Response received. Success: " + response.isSuccessful() + ", Code: " + response.code());
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    List<CanteenResponse> newCanteens = response.body();
                    long newDataHash = calculateDataHash(newCanteens);
                    
                    // Only update UI if data has actually changed
                    if (newDataHash != lastDataHash) {
                        Log.d(TAG, "Data changed, updating UI with " + newCanteens.size() + " canteens");
                        canteens.clear();
                        canteens.addAll(newCanteens);
                        canteenAdapter.notifyDataSetChanged();
                        lastDataHash = newDataHash;
                    } else {
                        Log.d(TAG, "Data unchanged, skipping UI update");
                    }
                } else {
                    showError("Failed to load canteens. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<List<CanteenResponse>> call, Throwable t) {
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
        if (recyclerViewCanteens != null) {
            recyclerViewCanteens.setVisibility(show ? View.GONE : View.VISIBLE);
        }
        if (errorMessage != null) {
            errorMessage.setVisibility(View.GONE);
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
        if (recyclerViewCanteens != null) {
            recyclerViewCanteens.setVisibility(View.GONE);
        }
    }

    @Override
    public void onCanteenClick(CanteenResponse canteen) {
        Log.d(TAG, "Canteen selected: " + canteen.getName() + " (ID: " + canteen.getId() + ")");
        
        // Set current canteen in CartManager and fetch canteen-specific cart
        CartManager cartManager = CartManager.getInstance();
        cartManager.setCurrentCanteen(String.valueOf(canteen.getId()));
        
        // Fetch cart items for this canteen
        fetchCanteenCart(canteen.getId());
        
        // Navigate to CategoryFragment with arguments
        Bundle args = new Bundle();
        args.putInt("canteenId", canteen.getId().intValue());
        args.putString("canteenName", canteen.getName());
        
        Navigation.findNavController(requireView())
                .navigate(R.id.action_canteen_to_category, args);
    }
    
    private void fetchCanteenCart(Long canteenId) {
        Log.d(TAG, "Fetching cart for canteen: " + canteenId);
        
        apiService.getCartByCanteen(canteenId).enqueue(new Callback<List<CartItemResponse>>() {
            @Override
            public void onResponse(Call<List<CartItemResponse>> call, Response<List<CartItemResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<CartItemResponse> cartItems = response.body();
                    Log.d(TAG, "Fetched " + cartItems.size() + " cart items for canteen " + canteenId);
                    
                    // Sync cart with server data - this will trigger cart update listeners
                    CartManager cartManager = CartManager.getInstance();
                    cartManager.syncWithServerCart(cartItems);
                    
                    Log.d(TAG, "Cart synced, total items: " + cartManager.getTotalItemCount());
                } else {
                    Log.e(TAG, "Failed to fetch canteen cart: " + response.code() + " - " + response.message());
                }
            }
            
            @Override
            public void onFailure(Call<List<CartItemResponse>> call, Throwable t) {
                Log.e(TAG, "Error fetching canteen cart", t);
            }
        });
    }
    
    private long calculateDataHash(List<CanteenResponse> canteens) {
        if (canteens == null || canteens.isEmpty()) return 0;
        
        long hash = 1;
        for (CanteenResponse canteen : canteens) {
            hash = 31 * hash + (canteen.getId() != null ? canteen.getId().hashCode() : 0);
            hash = 31 * hash + (canteen.getName() != null ? canteen.getName().hashCode() : 0);
        }
        return hash;
    }
}
