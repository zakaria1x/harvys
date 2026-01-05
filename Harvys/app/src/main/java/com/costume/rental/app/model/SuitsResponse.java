package com.costume.rental.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Response wrapper for Flask backend suits endpoint.
 * Backend returns "suits" array, not "data".
 */
public class SuitsResponse {
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("suits")
    private List<Costume> suits;
    
    public SuitsResponse() {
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
    
    public List<Costume> getSuits() {
        return suits;
    }
    
    public void setSuits(List<Costume> suits) {
        this.suits = suits;
    }
}
