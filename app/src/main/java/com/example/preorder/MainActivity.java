package com.example.preorder;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.preorder.activity.AdminActivity;
import com.example.preorder.activity.CustomerActivity;
import com.example.preorder.activity.auth.LoginActivity;
import com.example.preorder.models.User;
import com.example.preorder.models.UserRole;
import com.example.preorder.utils.SessionManager;
import com.example.preorder.utils.UserManager;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        sessionManager = new SessionManager(this);
        
        // Check authentication status after a brief delay for splash effect
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            checkAuthenticationAndNavigate();
        }, 2000); // 2 second splash screen
    }
    
    private void checkAuthenticationAndNavigate() {
        if (sessionManager.isLoggedIn()) {
            // User is logged in, get user details and navigate appropriately
            User user = sessionManager.getLoggedInUser();
            UserManager.getInstance().setCurrentUser(user);
            
            navigateBasedOnRole(user.getRole());
        } else {
            // User is not logged in, navigate to login
            navigateToLogin();
        }
    }
    
    private void navigateBasedOnRole(UserRole role) {
        Intent intent;
        
        if (role == UserRole.ADMIN) {
            // Navigate to Admin Activity - you can create AdminActivity later
            // For now, we'll use the existing HomeActivity or create a simple admin dashboard
            intent = new Intent(MainActivity.this, AdminActivity.class);
            intent.putExtra("USER_ROLE", "ADMIN");
        } else {
            // Navigate to Customer Activity (Home for customers)
            intent = new Intent(MainActivity.this, CustomerActivity.class);
            intent.putExtra("USER_ROLE", "CUSTOMER");
        }
        
        User currentUser = UserManager.getInstance().getCurrentUser();
        if (currentUser != null) {
            intent.putExtra("USERNAME", currentUser.getName());
            intent.putExtra("USER_ID", currentUser.getId());
            intent.putExtra("USER_EMAIL", currentUser.getEmail());
        }
        
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}