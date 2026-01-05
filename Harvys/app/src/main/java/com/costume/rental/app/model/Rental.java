package com.costume.rental.app.model;

import com.google.gson.annotations.SerializedName;

public class Rental {
    
    @SerializedName("id")
    private String id;
    
    @SerializedName("costume_id")
    private String costumeId;
    
    @SerializedName("costume_name")
    private String costumeName;
    
    @SerializedName("user_id")
    private String userId;
    
    @SerializedName("start_date")
    private String startDate;
    
    @SerializedName("number_of_days")
    private int numberOfDays;
    
    @SerializedName("total_price")
    private double totalPrice;
    
    @SerializedName("status")
    private String status; // "rented" or "returned"
    
    public Rental() {
    }
    
    public Rental(String costumeId, String startDate, int numberOfDays) {
        this.costumeId = costumeId;
        this.startDate = startDate;
        this.numberOfDays = numberOfDays;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getCostumeId() {
        return costumeId;
    }
    
    public void setCostumeId(String costumeId) {
        this.costumeId = costumeId;
    }
    
    public String getCostumeName() {
        return costumeName;
    }
    
    public void setCostumeName(String costumeName) {
        this.costumeName = costumeName;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getStartDate() {
        return startDate;
    }
    
    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }
    
    public int getNumberOfDays() {
        return numberOfDays;
    }
    
    public void setNumberOfDays(int numberOfDays) {
        this.numberOfDays = numberOfDays;
    }
    
    public double getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}
