package com.costume.rental.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.costume.rental.app.model.ApiResponse;
import com.costume.rental.app.model.User;
import com.costume.rental.app.repository.AuthRepository;

public class AuthViewModel extends AndroidViewModel {
    
    private final AuthRepository authRepository;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    
    public AuthViewModel(@NonNull Application application) {
        super(application);
        authRepository = new AuthRepository(application);
    }
    
    /**
     * Login user
     */
    public LiveData<ApiResponse<User>> login(String email, String password) {
        isLoading.setValue(true);
        LiveData<ApiResponse<User>> result = authRepository.login(email, password);
        
        // Observe result to set loading state
        result.observeForever(response -> isLoading.setValue(false));
        
        return result;
    }
    
    /**
     * Register user
     */
    public LiveData<ApiResponse<User>> register(String name, String email, String password) {
        isLoading.setValue(true);
        LiveData<ApiResponse<User>> result = authRepository.register(name, email, password);
        
        // Observe result to set loading state
        result.observeForever(response -> isLoading.setValue(false));
        
        return result;
    }
    
    /**
     * Logout user
     */
    public void logout() {
        authRepository.logout();
    }
    
    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return authRepository.isLoggedIn();
    }
    
    /**
     * Get loading state
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
}
