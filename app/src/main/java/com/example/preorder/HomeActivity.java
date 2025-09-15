package com.example.preorder;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.preorder.activity.auth.LoginActivity;
import com.example.preorder.activity.CustomerActivity;

public class HomeActivity extends AppCompatActivity {

    private LinearLayout menuOverlay;
    private ImageView menuTrigger;
    private ImageView backButton;
    private TextView usernameText;
    private LinearLayout welcomeContainer;
    private LinearLayout buttonContainer;
    private boolean isMenuOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize views
        initViews();
        
        // Set click listeners
        setClickListeners();
    }

    private void initViews() {
        menuOverlay = findViewById(R.id.menuOverlay);
        menuTrigger = findViewById(R.id.menuTrigger);
        backButton = findViewById(R.id.backButton);
        usernameText = findViewById(R.id.usernameText);
        welcomeContainer = findViewById(R.id.welcomeContainer);
        buttonContainer = findViewById(R.id.buttonContainer);
        
        // Set initial position of menu overlay (off-screen to the right)
        menuOverlay.post(() -> {
            menuOverlay.setTranslationX(menuOverlay.getWidth());
        });
        
        // Get username from intent and display it
        String username = getIntent().getStringExtra("USERNAME");
        if (username != null && !username.isEmpty()) {
            // Capitalize first letter of each word
            String[] words = username.split(" ");
            StringBuilder capitalizedName = new StringBuilder();
            for (String word : words) {
                if (!word.isEmpty()) {
                    capitalizedName.append(word.substring(0, 1).toUpperCase())
                                 .append(word.substring(1).toLowerCase())
                                 .append(" ");
                }
            }
            usernameText.setText(capitalizedName.toString().trim());
        } else {
            usernameText.setText("User");
        }
    }

    private void setClickListeners() {
        // Profile menu trigger click
        menuTrigger.setOnClickListener(v -> toggleMenu());

        // Back button click
        backButton.setOnClickListener(v -> toggleMenu());

        // Menu items click listeners
        findViewById(R.id.menuProfile).setOnClickListener(v -> {
            toggleMenu();
            // Navigate to profile activity here
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            String name = getIntent().getStringExtra("USERNAME");
            intent.putExtra("NAME", name != null ? name : "User");
            intent.putExtra("MOBILE", "1234567890"); // Placeholder
            intent.putExtra("EMAIL", "user@example.com"); // Placeholder
            intent.putExtra("ID", "ID12345"); // Placeholder
            startActivity(intent);
        });

        findViewById(R.id.menuHistory).setOnClickListener(v -> {
            toggleMenu();
            Toast.makeText(this, "History clicked", Toast.LENGTH_SHORT).show();
            // Navigate to history activity here
        });

        findViewById(R.id.menuSettings).setOnClickListener(v -> {
            toggleMenu();
            Toast.makeText(this, "Settings clicked", Toast.LENGTH_SHORT).show();
            // Navigate to settings activity here
        });

        findViewById(R.id.menuLogout).setOnClickListener(v -> {
            toggleMenu();
            // Navigate back to login
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Canteen buttons - Updated to use dynamic CustomerActivity
        findViewById(R.id.btnGirlsCanteen).setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CustomerActivity.class);
            String username = getIntent().getStringExtra("USERNAME");
            if (username != null) {
                intent.putExtra("USERNAME", username);
            }
            intent.putExtra("CANTEEN_ID", 2); // Girls Canteen ID
            intent.putExtra("CANTEEN_NAME", "Girls Canteen");
            intent.putExtra("CANTEEN_TYPE", "GIRLS");
            startActivity(intent);
        });

        findViewById(R.id.btnBoysCanteen).setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, CustomerActivity.class);
            String username = getIntent().getStringExtra("USERNAME");
            if (username != null) {
                intent.putExtra("USERNAME", username);
            }
            intent.putExtra("CANTEEN_ID", 1); // Boys Canteen ID
            intent.putExtra("CANTEEN_NAME", "Boys Canteen");
            intent.putExtra("CANTEEN_TYPE", "BOYS");
            startActivity(intent);
        });
    }

    private void toggleMenu() {
        if (isMenuOpen) {
            // Close menu
            ObjectAnimator slideOut = ObjectAnimator.ofFloat(menuOverlay, "translationX", 0f, menuOverlay.getWidth());
            slideOut.setDuration(500);
            slideOut.setInterpolator(new AccelerateDecelerateInterpolator());
            slideOut.start();
            
            // Show welcome text and buttons
            welcomeContainer.setVisibility(View.VISIBLE);
            buttonContainer.setVisibility(View.VISIBLE);
            
            isMenuOpen = false;
        } else {
            // Open menu
            menuOverlay.setVisibility(View.VISIBLE);
            ObjectAnimator slideIn = ObjectAnimator.ofFloat(menuOverlay, "translationX", menuOverlay.getWidth(), 0f);
            slideIn.setDuration(500);
            slideIn.setInterpolator(new AccelerateDecelerateInterpolator());
            slideIn.start();
            
            // Hide welcome text and buttons
            welcomeContainer.setVisibility(View.GONE);
            buttonContainer.setVisibility(View.GONE);
            
            isMenuOpen = true;
        }
    }

    @Override
    public void onBackPressed() {
        if (isMenuOpen) {
            toggleMenu();
        } else {
            super.onBackPressed();
        }
    }
} 