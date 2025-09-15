package com.example.preorder.activity.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.preorder.MainActivity;
import com.example.preorder.R;
import com.example.preorder.activity.CustomerActivity;
import com.example.preorder.api.ApiClient;
import com.example.preorder.models.User;
import com.example.preorder.models.UserRole;

import com.example.preorder.schema.auth.LoginRequest;
import com.example.preorder.schema.auth.LoginResponse;
import com.example.preorder.service.AuthService;
import com.example.preorder.utils.SessionManager;
import com.example.preorder.utils.UserManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private TextInputLayout emailLayout, passwordLayout;
    private MaterialButton btnLogin;
    private TextView tvRegisterLink, tvAdminLink;
    
    private AuthService authService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize services
        authService = ApiClient.getAuthService();
        sessionManager = new SessionManager(this);

        // Initialize views
        initViews();
        
        // Set click listeners
        setClickListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        
        emailLayout = (TextInputLayout) etEmail.getParent().getParent();
        passwordLayout = (TextInputLayout) etPassword.getParent().getParent();
        
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);
        tvAdminLink = findViewById(R.id.tvAdminLink);
    }

    private void setClickListeners() {
        btnLogin.setOnClickListener(v -> {
            if (validateForm()) {
                performLogin();
            }
        });

        tvRegisterLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        tvAdminLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, AdminLoginActivity.class);
            startActivity(intent);
        });
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");
        
        LoginRequest loginRequest = new LoginRequest(email, password);
        
        authService.login(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");
                
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    
                    // Create user object
                    User user = new User();
                    user.setId(loginResponse.getId());
                    user.setEmail(email);
                    user.setRole(UserRole.fromString(loginResponse.getRole()));
                    
                    // Save session
                    sessionManager.createLoginSession(user);
                    UserManager.getInstance().setCurrentUser(user);
                    
                    Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                    
                    // Navigate based on role
                    navigateToAppropriateActivity(user.getRole());
                } else {
                    Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void navigateToAppropriateActivity(UserRole role) {
        Intent intent;
        if (role == UserRole.ADMIN) {
            // Navigate to Admin Activity (you'll need to create this)
            intent = new Intent(LoginActivity.this, MainActivity.class);
        } else {
            // Navigate to Customer Activity
            intent = new Intent(LoginActivity.this, MainActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private boolean validateForm() {
        boolean isValid = true;
        
        // Reset all errors
        emailLayout.setError(null);
        passwordLayout.setError(null);

        // Validate Email
        String email = etEmail.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            emailLayout.setError("Please enter your email");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError("Please enter a valid email address");
            isValid = false;
        }

        // Validate Password
        String password = etPassword.getText().toString().trim();
        if (TextUtils.isEmpty(password)) {
            passwordLayout.setError("Please enter your password");
            isValid = false;
        }

        return isValid;
    }
} 