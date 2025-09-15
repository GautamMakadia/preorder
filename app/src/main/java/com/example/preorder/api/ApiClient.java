package com.example.preorder.api;

import com.example.preorder.service.ApiService;
import com.example.preorder.service.AuthService;
import com.example.preorder.service.CartService;
import com.example.preorder.utils.SessionManager;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.IOException;

public class ApiClient {
    // Base URL Configuration - Update based on your setup:
    // For Android Emulator: "http://10.0.2.2:8080/"
    // For Physical Device on same WiFi: "http://192.168.1.24:8080/" 
    // For localhost/computer IP: "http://YOUR_COMPUTER_IP:8080/"
    // For mock/test server: "https://jsonplaceholder.typicode.com/"
    private static final String BASE_URL = "http://10.56.59.48:8080/"; // Physical device via wireless debugging
    
    private static Retrofit retrofitWithAuth = null;
    private static Retrofit retrofitWithoutAuth = null;
    private static ApiService apiService = null;
    private static AuthService authService = null;
    private static CartService cartService = null;

    public static Retrofit getClient() {
        if (retrofitWithoutAuth == null) {
            retrofitWithoutAuth = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofitWithoutAuth;
    }
    
    public static Retrofit getClient(SessionManager sessionManager) {
        if (sessionManager == null) {
            return getClient();
        }
        
        if (retrofitWithAuth == null) {
            OkHttpClient.Builder httpClient = new OkHttpClient.Builder();
            
            // Add interceptor for X-USER-ID header for non-auth requests
            httpClient.addInterceptor(new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request original = chain.request();
                    
                    // Skip adding header for auth endpoints
                    String url = original.url().toString();
                    android.util.Log.d("ApiClient", "Making request to: " + url);
                    
                    if (url.contains("/auth/")) {
                        android.util.Log.d("ApiClient", "Auth endpoint, skipping user ID header");
                        return chain.proceed(original);
                    }
                    
                    // Add X-USER-ID header for other requests
                    Long userId = sessionManager.getUserId();
                    android.util.Log.d("ApiClient", "Adding X-USER-ID header: " + userId);
                    
                    if (userId != null) {
                        Request.Builder requestBuilder = original.newBuilder()
                                .header("X-USER-ID", String.valueOf(userId))
                                .header("Content-Type", "application/json");
                        Request request = requestBuilder.build();
                        
                        android.util.Log.d("ApiClient", "Request headers: " + request.headers().toString());
                        return chain.proceed(request);
                    }
                    
                    return chain.proceed(original);
                }
            });
            
            retrofitWithAuth = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient.build())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofitWithAuth;
    }

    public static ApiService getApiService() {
        if (apiService == null) {
            apiService = getClient().create(ApiService.class);
        }
        return apiService;
    }
    
    public static ApiService getApiService(SessionManager sessionManager) {
        return getClient(sessionManager).create(ApiService.class);
    }
    
    public static AuthService getAuthService() {
        if (authService == null) {
            authService = getClient().create(AuthService.class);
        }
        return authService;
    }
    
    public static CartService getCartService() {
        if (cartService == null) {
            cartService = getClient().create(CartService.class);
        }
        return cartService;
    }
}
