package com.example.preorder.activity;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.preorder.R;
import com.example.preorder.api.ApiClient;
import com.example.preorder.schema.cart.CartItemResponse;
import com.example.preorder.service.ApiService;
import com.example.preorder.utils.CartManager;
import com.example.preorder.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.badge.BadgeDrawable;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import androidx.activity.OnBackPressedCallback;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowCompat;
import android.view.Window;
import android.os.Build;

public class CustomerActivity extends AppCompatActivity implements CartManager.CartUpdateListener {

    private static final String TAG = "CustomerActivity";
    
    private NavController navController;
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNavigation;
    private BadgeDrawable cartBadge;
    private CartManager cartManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Enable edge-to-edge display with translucent system bars
        enableEdgeToEdge();
        
        setContentView(R.layout.activity_customer);
        
        Log.d(TAG, "CustomerActivity onCreate");
        
        initializeViews();
        setupNavigation();
        setupCartManager();
        setupWindowInsets();
        setupBackNavigation();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        
        setSupportActionBar(toolbar);
        Log.d(TAG, "Views initialized");
    }

    private void setupNavigation() {
        // Get NavController from NavHostFragment using getSupportFragmentManager
        Fragment navHostFragment = getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment instanceof NavHostFragment) {
            navController = ((NavHostFragment) navHostFragment).getNavController();
            
            // Configure AppBar with NavController
            AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.canteenFragment, R.id.cartFragment, R.id.ordersFragment, R.id.profileFragment)
                    .build();
            
            NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
            
            // Setup BottomNavigationView with NavController
            NavigationUI.setupWithNavController(bottomNavigation, navController);
            
            // Add debug logging for navigation item selection
            bottomNavigation.setOnItemSelectedListener(item -> {
                Log.d(TAG, "Bottom nav item selected: " + item.getTitle() + " (ID: " + item.getItemId() + ")");
                
                // Force navigation to the selected destination
                int itemId = item.getItemId();
                try {
                    if (itemId == R.id.cartFragment) {
                        Log.d(TAG, "Forcing navigation to cartFragment");
                        navController.navigate(R.id.cartFragment);
                        return true;
                    } else if (itemId == R.id.ordersFragment) {
                        Log.d(TAG, "Forcing navigation to ordersFragment");
                        navController.navigate(R.id.ordersFragment);
                        return true;
                    } else if (itemId == R.id.profileFragment) {
                        Log.d(TAG, "Forcing navigation to profileFragment");
                        navController.navigate(R.id.profileFragment);
                        return true;
                    } else if (itemId == R.id.canteenFragment) {
                        Log.d(TAG, "Forcing navigation to canteenFragment");
                        navController.navigate(R.id.canteenFragment);
                        return true;
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Navigation failed", e);
                }
                
                return false;
            });
            
            
            // Add destination changed listener to handle nested navigation properly
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                int destinationId = destination.getId();
                
                // Map nested destinations to their parent bottom nav items
                // Don't trigger navigation, just update the visual selection
                if (destinationId == R.id.canteenFragment || 
                    destinationId == R.id.categoryFragment || 
                    destinationId == R.id.itemFragment) {
                    // For nested fragments in the Home flow, select Home tab
                    bottomNavigation.getMenu().findItem(R.id.canteenFragment).setChecked(true);
                } else if (destinationId == R.id.cartFragment) {
                    bottomNavigation.getMenu().findItem(R.id.cartFragment).setChecked(true);
                } else if (destinationId == R.id.ordersFragment) {
                    bottomNavigation.getMenu().findItem(R.id.ordersFragment).setChecked(true);
                } else if (destinationId == R.id.profileFragment) {
                    bottomNavigation.getMenu().findItem(R.id.profileFragment).setChecked(true);
                }
                
                Log.d(TAG, "Navigated to: " + destination.getLabel());
            });
            
            Log.d(TAG, "Navigation setup completed");
        } else {
            Log.e(TAG, "NavHostFragment not found!");
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (navController != null) {
            return navController.navigateUp() || super.onSupportNavigateUp();
        }
        return super.onSupportNavigateUp();
    }
    
    private void setupBackNavigation() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (navController != null && !navController.navigateUp()) {
                    finish();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }
    
    private void enableEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
            getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
        } else {
            getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
            getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
            getWindow().getDecorView().setSystemUiVisibility(
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            );
        }
    }
    
    private void setupWindowInsets() {
        // Handle insets for the toolbar
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, insets) -> {
            androidx.core.graphics.Insets statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            v.setPadding(v.getPaddingLeft(), statusBarInsets.top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
        
        // Handle insets for the bottom navigation
        ViewCompat.setOnApplyWindowInsetsListener(bottomNavigation, (v, insets) -> {
            androidx.core.graphics.Insets navBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), navBarInsets.bottom);
            return insets;
        });
        
        // Handle insets for the main container
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            androidx.core.graphics.Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBarsInsets.left, 0, systemBarsInsets.right, 0);
            return insets;
        });
    }
    
    private void setupCartManager() {
        cartManager = CartManager.getInstance();
        cartManager.addCartUpdateListener(this);
        
        // Setup cart badge
        cartBadge = bottomNavigation.getOrCreateBadge(R.id.cartFragment);
        cartBadge.setVisible(false);
        
        // Fetch cart from API to sync with server
        fetchCartFromApi();
    }
    
    @Override
    public void onCartUpdated(int itemCount) {
        runOnUiThread(() -> {
            if (itemCount > 0) {
                cartBadge.setNumber(itemCount);
                cartBadge.setVisible(true);
            } else {
                cartBadge.setVisible(false);
            }
        });
    }
    
    private void fetchCartFromApi() {
        SessionManager sessionManager = new SessionManager(this);
        
        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            Log.w(TAG, "User not logged in, skipping cart fetch");
            onCartUpdated(cartManager.getTotalItemCount());
            return;
        }
        
        Log.d(TAG, "User ID: " + sessionManager.getUserId() + ", fetching cart from API");
        ApiService apiService = ApiClient.getClient(sessionManager).create(ApiService.class);
        
        Call<List<CartItemResponse>> call = apiService.getCart();
        call.enqueue(new Callback<List<CartItemResponse>>() {
            @Override
            public void onResponse(Call<List<CartItemResponse>> call, Response<List<CartItemResponse>> response) {
                Log.d(TAG, "Cart API Response received: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    List<CartItemResponse> cartItems = response.body();
                    
                    // Sync local cart with server data
                    cartManager.syncWithServerCart(cartItems);
                    
                    Log.d(TAG, "Cart fetched successfully: " + cartItems.size() + " items");
                } else {
                    Log.e(TAG, "Failed to fetch cart: " + response.code() + " - " + response.message());
                    // Fallback to local cart count
                    onCartUpdated(cartManager.getTotalItemCount());
                }
            }
            
            @Override
            public void onFailure(Call<List<CartItemResponse>> call, Throwable t) {
                Log.e(TAG, "Error fetching cart", t);
                // Fallback to local cart count
                onCartUpdated(cartManager.getTotalItemCount());
            }
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cartManager != null) {
            cartManager.removeCartUpdateListener(this);
        }
    }
}