package com.example.preorder.service;

import com.example.preorder.schema.auth.LoginRequest;
import com.example.preorder.schema.auth.LoginResponse;
import com.example.preorder.schema.auth.SignupRequest;
import com.example.preorder.schema.auth.SignupResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthService {
    
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);
    
    @POST("auth/signup")
    Call<SignupResponse> signup(@Body SignupRequest signupRequest);
}
