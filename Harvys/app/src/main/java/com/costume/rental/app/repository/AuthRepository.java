package com.costume.rental.app.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.costume.rental.app.model.ApiResponse;
import com.costume.rental.app.model.AuthResponse;
import com.costume.rental.app.model.User;
import com.costume.rental.app.network.RetrofitClient;
import com.costume.rental.app.utils.SessionManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {
    
    private final RetrofitClient retrofitClient;
    private final SessionManager sessionManager;
    
    public AuthRepository(Context context) {
        this.retrofitClient = RetrofitClient.getInstance(context);
        this.sessionManager = new SessionManager(context);
    }
    
    /**
     * Login user
     */
    public LiveData<ApiResponse<User>> login(String email, String password) {
        MutableLiveData<ApiResponse<User>> result = new MutableLiveData<>();
        
        Map<String, String> body = new HashMap<>();
        body.put("username", email);  // Backend expects "username" not "email"
        body.put("password", password);
        
        retrofitClient.getApiService().login(body).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    
                    // Create ApiResponse for consistency with app
                    ApiResponse<User> apiResponse = new ApiResponse<>();
                    apiResponse.setSuccess(authResponse.isSuccess());
                    apiResponse.setMessage(authResponse.getMessage());
                    
                    // Save user session if login successful
                    if (authResponse.isSuccess() && authResponse.getUser() != null) {
                        User user = authResponse.getUser();
                        String token = authResponse.getToken();  // Token is separate in backend response
                        user.setToken(token);  // Set token in user object
                        
                        sessionManager.saveUserSession(
                            String.valueOf(user.getId()),
                            user.getName(),
                            user.getEmail(),
                            user.getRole(),
                            token
                        );
                        
                        apiResponse.setData(user);
                    }
                    
                    result.setValue(apiResponse);
                } else {
                    ApiResponse<User> errorResponse = new ApiResponse<>();
                    errorResponse.setSuccess(false);
                    errorResponse.setMessage("Échec de la connexion");
                    result.setValue(errorResponse);
                }
            }
            
            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                ApiResponse<User> errorResponse = new ApiResponse<>();
                errorResponse.setSuccess(false);
                errorResponse.setMessage("Erreur de connexion: " + t.getMessage());
                result.setValue(errorResponse);
            }
        });
        
        return result;
    }
    
    /**
     * Register new user
     */
    public LiveData<ApiResponse<User>> register(String name, String email, String password) {
        MutableLiveData<ApiResponse<User>> result = new MutableLiveData<>();
        
        Map<String, String> body = new HashMap<>();
        body.put("username", email);  // Backend expects "username" not "email"
        body.put("password", password);
        // Note: backend doesn't use "name" field in registration
        
        retrofitClient.getApiService().register(body).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    
                    // Create ApiResponse for consistency
                    ApiResponse<User> apiResponse = new ApiResponse<>();
                    apiResponse.setSuccess(authResponse.isSuccess());
                    apiResponse.setMessage(authResponse.getMessage());
                    
                    if (authResponse.isSuccess() && authResponse.getUser() != null) {
                        apiResponse.setData(authResponse.getUser());
                    }
                    
                    result.setValue(apiResponse);
                } else {
                    ApiResponse<User> errorResponse = new ApiResponse<>();
                    errorResponse.setSuccess(false);
                    errorResponse.setMessage("Échec de l'inscription");
                    result.setValue(errorResponse);
                }
            }
            
            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                ApiResponse<User> errorResponse = new ApiResponse<>();
                errorResponse.setSuccess(false);
                errorResponse.setMessage("Erreur de connexion: " + t.getMessage());
                result.setValue(errorResponse);
            }
        });
        
        return result;
    }
    
    /**
     * Logout user
     */
    public void logout() {
        sessionManager.clearSession();
    }
    
    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }
}
