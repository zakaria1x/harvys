package com.costume.rental.app.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.costume.rental.app.model.ApiResponse;
import com.costume.rental.app.model.Costume;
import com.costume.rental.app.model.SuitsResponse;
import com.costume.rental.app.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CostumeRepository {
    
    private final RetrofitClient retrofitClient;
    
    public CostumeRepository(Context context) {
        this.retrofitClient = RetrofitClient.getInstance(context);
    }
    
    /**
     * Get all costumes
     */
    public LiveData<ApiResponse<List<Costume>>> getCostumes() {
        MutableLiveData<ApiResponse<List<Costume>>> result = new MutableLiveData<>();
        
        retrofitClient.getApiService().getCostumes().enqueue(new Callback<SuitsResponse>() {
            @Override
            public void onResponse(Call<SuitsResponse> call, Response<SuitsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SuitsResponse suitsResponse = response.body();
                    
                    // Convert to ApiResponse for consistency
                    ApiResponse<List<Costume>> apiResponse = new ApiResponse<>();
                    apiResponse.setSuccess(suitsResponse.isSuccess());
                    apiResponse.setMessage(suitsResponse.getMessage());
                    apiResponse.setData(suitsResponse.getSuits());  // Get suits list
                    
                    result.setValue(apiResponse);
                } else {
                    ApiResponse<List<Costume>> errorResponse = new ApiResponse<>();
                    errorResponse.setSuccess(false);
                    errorResponse.setMessage("Erreur de chargement des costumes");
                    result.setValue(errorResponse);
                }
            }
            
            @Override
            public void onFailure(Call<SuitsResponse> call, Throwable t) {
                ApiResponse<List<Costume>> errorResponse = new ApiResponse<>();
                errorResponse.setSuccess(false);
                errorResponse.setMessage("Erreur de connexion: " + t.getMessage());
                result.setValue(errorResponse);
            }
        });
        
        return result;
    }
    
    /**
     * Create new costume (Admin only)
     */
    public LiveData<ApiResponse<Costume>> createCostume(Costume costume) {
        MutableLiveData<ApiResponse<Costume>> result = new MutableLiveData<>();
        
        retrofitClient.getApiService().createCostume(costume).enqueue(new Callback<ApiResponse<Costume>>() {
            @Override
            public void onResponse(Call<ApiResponse<Costume>> call, Response<ApiResponse<Costume>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(response.body());
                } else {
                    ApiResponse<Costume> errorResponse = new ApiResponse<>();
                    errorResponse.setSuccess(false);
                    errorResponse.setMessage("Erreur lors de la création du costume");
                    result.setValue(errorResponse);
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<Costume>> call, Throwable t) {
                ApiResponse<Costume> errorResponse = new ApiResponse<>();
                errorResponse.setSuccess(false);
                errorResponse.setMessage("Erreur de connexion: " + t.getMessage());
                result.setValue(errorResponse);
            }
        });
        
        return result;
    }
    
    /**
     * Update costume (Admin only)
     */
    public LiveData<ApiResponse<Costume>> updateCostume(String id, Costume costume) {
        MutableLiveData<ApiResponse<Costume>> result = new MutableLiveData<>();
        
        retrofitClient.getApiService().updateCostume(id, costume).enqueue(new Callback<ApiResponse<Costume>>() {
            @Override
            public void onResponse(Call<ApiResponse<Costume>> call, Response<ApiResponse<Costume>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(response.body());
                } else {
                    ApiResponse<Costume> errorResponse = new ApiResponse<>();
                    errorResponse.setSuccess(false);
                    errorResponse.setMessage("Erreur lors de la modification du costume");
                    result.setValue(errorResponse);
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<Costume>> call, Throwable t) {
                ApiResponse<Costume> errorResponse = new ApiResponse<>();
                errorResponse.setSuccess(false);
                errorResponse.setMessage("Erreur de connexion: " + t.getMessage());
                result.setValue(errorResponse);
            }
        });
        
        return result;
    }
    
    /**
     * Delete costume (Admin only)
     */
    public LiveData<ApiResponse<Void>> deleteCostume(String id) {
        MutableLiveData<ApiResponse<Void>> result = new MutableLiveData<>();
        
        retrofitClient.getApiService().deleteCostume(id).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(response.body());
                } else {
                    ApiResponse<Void> errorResponse = new ApiResponse<>();
                    errorResponse.setSuccess(false);
                    errorResponse.setMessage("Erreur lors de la suppression du costume");
                    result.setValue(errorResponse);
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                ApiResponse<Void> errorResponse = new ApiResponse<>();
                errorResponse.setSuccess(false);
                errorResponse.setMessage("Erreur de connexion: " + t.getMessage());
                result.setValue(errorResponse);
            }
        });
        
        return result;
    }
}
