package com.costume.rental.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Response wrapper for Flask backend rentals endpoint.
 * Backend returns "rentals" array, not "data".
 */
public class RentalsResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("rentals")
    private List<Rental> rentals;
    
    public RentalsResponse() {
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public List<Rental> getRentals() {
        return rentals;
    }
    
    public void setRentals(List<Rental> rentals) {
        this.rentals = rentals;
    }
}
