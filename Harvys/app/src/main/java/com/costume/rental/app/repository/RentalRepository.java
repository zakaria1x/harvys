package com.costume.rental.app.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.costume.rental.app.model.ApiResponse;
import com.costume.rental.app.model.Rental;
import com.costume.rental.app.model.RentalsResponse;
import com.costume.rental.app.network.RetrofitClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RentalRepository {
    
    private final RetrofitClient retrofitClient;
    
    public RentalRepository(Context context) {
        this.retrofitClient = RetrofitClient.getInstance(context);
    }
    
    /**
     * Get user's rentals
     */
    public LiveData<ApiResponse<List<Rental>>> getRentals() {
        MutableLiveData<ApiResponse<List<Rental>>> result = new MutableLiveData<>();
        
        retrofitClient.getApiService().getRentals().enqueue(new Callback<RentalsResponse>() {
            @Override
            public void onResponse(Call<RentalsResponse> call, Response<RentalsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    RentalsResponse rentalsResponse = response.body();
                    
                    // Convert to ApiResponse for consistency
                    ApiResponse<List<Rental>> apiResponse = new ApiResponse<>();
                    apiResponse.setSuccess(rentalsResponse.isSuccess());
                    apiResponse.setMessage(rentalsResponse.getMessage());
                    apiResponse.setData(rentalsResponse.getRentals());  // Get rentals list
                    
                    result.setValue(apiResponse);
                } else {
                    ApiResponse<List<Rental>> errorResponse = new ApiResponse<>();
                    errorResponse.setSuccess(false);
                    errorResponse.setMessage("Erreur de chargement des locations");
                    result.setValue(errorResponse);
                }
            }
            
            @Override
            public void onFailure(Call<RentalsResponse> call, Throwable t) {
                ApiResponse<List<Rental>> errorResponse = new ApiResponse<>();
                errorResponse.setSuccess(false);
                errorResponse.setMessage("Erreur de connexion: " + t.getMessage());
                result.setValue(errorResponse);
            }
        });
        
        return result;
    }
    
    /**
     * Create new rental
     */
    public LiveData<ApiResponse<Rental>> createRental(Rental rental) {
        MutableLiveData<ApiResponse<Rental>> result = new MutableLiveData<>();
        
        // Backend expects {suit_id: X} format
        Map<String, Object> body = new HashMap<>();
        body.put("suit_id", rental.getCostumeId());  // FIXED: Use getCostumeId() not getSuitId()
        
        retrofitClient.getApiService().createRental(body).enqueue(new Callback<ApiResponse<Rental>>() {
            @Override
            public void onResponse(Call<ApiResponse<Rental>> call, Response<ApiResponse<Rental>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(response.body());
                } else {
                    ApiResponse<Rental> errorResponse = new ApiResponse<>();
                    errorResponse.setSuccess(false);
                    errorResponse.setMessage("Erreur lors de la location");
                    result.setValue(errorResponse);
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<Rental>> call, Throwable t) {
                ApiResponse<Rental> errorResponse = new ApiResponse<>();
                errorResponse.setSuccess(false);
                errorResponse.setMessage("Erreur de connexion: " + t.getMessage());
                result.setValue(errorResponse);
            }
        });
        
        return result;
    }
}
