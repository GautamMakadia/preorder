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
import com.example.preorder.api.ApiClient;
import com.example.preorder.models.User;
import com.example.preorder.models.UserRole;
import com.example.preorder.schema.auth.SignupRequest;
import com.example.preorder.schema.auth.SignupResponse;
import com.example.preorder.service.AuthService;
import com.example.preorder.utils.SessionManager;
import com.example.preorder.utils.UserManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPhone, etPassword, etConfirmPassword;
    private TextInputLayout nameLayout, emailLayout, phoneLayout, passwordLayout, confirmPasswordLayout;
    private MaterialButton btnRegister;
    private TextView tvLoginLink;
    
    private AuthService authService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize services
        authService = ApiClient.getAuthService();
        sessionManager = new SessionManager(this);

        // Initialize views
        initViews();
        
        // Set click listeners
        setClickListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        
        nameLayout = (TextInputLayout) etName.getParent().getParent();
        emailLayout = (TextInputLayout) etEmail.getParent().getParent();
        phoneLayout = (TextInputLayout) etPhone.getParent().getParent();
        passwordLayout = (TextInputLayout) etPassword.getParent().getParent();
        confirmPasswordLayout = (TextInputLayout) etConfirmPassword.getParent().getParent();
        
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);
    }

    private void setClickListeners() {
        btnRegister.setOnClickListener(v -> {
            if (validateForm()) {
                performRegistration();
            }
        });

        tvLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }
    
    private void performRegistration() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        btnRegister.setEnabled(false);
        btnRegister.setText("Registering...");
        
        // Default role is CUSTOMER
        SignupRequest signupRequest = new SignupRequest(email, password, "CUSTOMER", Long.parseLong(phone), name);
        
        authService.signup(signupRequest).enqueue(new Callback<SignupResponse>() {
            @Override
            public void onResponse(Call<SignupResponse> call, Response<SignupResponse> response) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Register");
                
                if (response.isSuccessful() && response.body() != null) {
                    SignupResponse signupResponse = response.body();
                    
                    // Create user object
                    User user = new User();
                    user.setId(signupResponse.getId());
                    user.setName(signupResponse.getName());
                    user.setEmail(signupResponse.getEmail());
                    user.setPhone(signupResponse.getPhone());
                    user.setRole(UserRole.fromString(signupResponse.getRole()));
                    
                    // Save session
                    sessionManager.createLoginSession(user);
                    UserManager.getInstance().setCurrentUser(user);
                    
                    Toast.makeText(RegisterActivity.this, "Registration successful! Welcome " + name, Toast.LENGTH_SHORT).show();
                    
                    // Navigate to main activity
                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<SignupResponse> call, Throwable t) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Register");
                Toast.makeText(RegisterActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateForm() {
        boolean isValid = true;
        
        // Reset all errors
        nameLayout.setError(null);
        emailLayout.setError(null);
        phoneLayout.setError(null);
        passwordLayout.setError(null);
        confirmPasswordLayout.setError(null);

        // Validate Name
        String name = etName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            nameLayout.setError("Please enter your name");
            isValid = false;
        } else if (name.length() < 3) {
            nameLayout.setError("Name must be at least 3 characters");
            isValid = false;
        }

        // Validate Email
        String email = etEmail.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            emailLayout.setError("Please enter your email");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError("Please enter a valid email address");
            isValid = false;
        }

        // Validate Phone
        String phone = etPhone.getText().toString().trim();
        if (TextUtils.isEmpty(phone)) {
            phoneLayout.setError("Please enter your phone number");
            isValid = false;
        } else if (phone.length() < 10) {
            phoneLayout.setError("Please enter a valid phone number");
            isValid = false;
        }

        // Validate Password
        String password = etPassword.getText().toString().trim();
        if (TextUtils.isEmpty(password)) {
            passwordLayout.setError("Please enter your password");
            isValid = false;
        } else if (password.length() < 6) {
            passwordLayout.setError("Password must be at least 6 characters");
            isValid = false;
        }

        // Validate Confirm Password
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        if (TextUtils.isEmpty(confirmPassword)) {
            confirmPasswordLayout.setError("Please confirm your password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            confirmPasswordLayout.setError("Passwords do not match");
            isValid = false;
        }

        return isValid;
    }
} 