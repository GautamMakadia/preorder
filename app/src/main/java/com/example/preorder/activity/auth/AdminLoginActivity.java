package com.example.preorder.activity.auth;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.widget.Button;

import com.example.preorder.R;

public class AdminLoginActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login); // Reuse the user login layout for admin login
        // TODO: Add admin-specific login logic here
        Button btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(AdminLoginActivity.this, com.example.preorder.activity.AdminActivity.class);
            startActivity(intent);
            finish();
        });
    }
} 