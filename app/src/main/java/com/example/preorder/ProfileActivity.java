package com.example.preorder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Get data from intent
        Intent intent = getIntent();
        String name = intent.getStringExtra("NAME");
        String mobile = intent.getStringExtra("MOBILE");
        String email = intent.getStringExtra("EMAIL");
        String id = intent.getStringExtra("ID");

        // Set data to views
        ((TextView) findViewById(R.id.profileName)).setText(name);
        ((TextView) findViewById(R.id.profileMobile)).setText(mobile);
        ((TextView) findViewById(R.id.profileEmail)).setText(email);
        ((TextView) findViewById(R.id.profileId)).setText(id);
        // Image is static, set in XML
        findViewById(R.id.profileBackButton).setOnClickListener(v -> finish());
    }
} 