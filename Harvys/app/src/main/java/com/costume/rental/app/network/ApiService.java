package com.costume.rental.app.network;

import com.costume.rental.app.model.ApiResponse;
import com.costume.rental.app.model.AuthResponse;
import com.costume.rental.app.model.Costume;
import com.costume.rental.app.model.Rental;
import com.costume.rental.app.model.RentalsResponse;
import com.costume.rental.app.model.SuitsResponse;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    
    // Authentication endpoints - use AuthResponse
    @POST("/auth/register")
    Call<AuthResponse> register(@Body Map<String, String> body);
    
    @POST("/auth/login")
    Call<AuthResponse> login(@Body Map<String, String> body);
    
    // Suit endpoints (backend uses 'suits' not 'costumes') - use SuitsResponse
    @GET("/suits")
    Call<SuitsResponse> getCostumes();
    
    @GET("/suits/{id}")
    Call<ApiResponse<Costume>> getCostumeById(@Path("id") String id);
    
    @POST("/suits")
    Call<ApiResponse<Costume>> createCostume(@Body Costume costume);
    
    @PUT("/suits/{id}")
    Call<ApiResponse<Costume>> updateCostume(@Path("id") String id, @Body Costume costume);
    
    @DELETE("/suits/{id}")
    Call<ApiResponse<Void>> deleteCostume(@Path("id") String id);
    
    // Rental endpoints - use RentalsResponse
    @GET("/rentals")
    Call<RentalsResponse> getRentals();
    
    @POST("/rentals/rent")
    Call<ApiResponse<Rental>> createRental(@Body Map<String, Object> body);
}
