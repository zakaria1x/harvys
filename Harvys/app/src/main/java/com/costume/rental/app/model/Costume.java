package com.costume.rental.app.model;

import com.google.gson.annotations.SerializedName;
import android.os.Parcel;
import android.os.Parcelable;

public class Costume implements Parcelable {
    
    @SerializedName("id")
    private String id;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("description")
    private String description;
    
    @SerializedName("category")
    private String category;
    
    @SerializedName("size")
    private String size;
    
    @SerializedName("price")  // FIXED: Backend sends "price" not "price_per_day"
    private double pricePerDay;
    
    @SerializedName("image_url")
    private String imageUrl;
    
    @SerializedName("available")  // FIXED: Backend sends "available" not "is_available"
    private boolean isAvailable;
    
    public Costume() {
    }
    
    public Costume(String id, String name, String description, String category, 
                   String size, double pricePerDay, String imageUrl, boolean isAvailable) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.size = size;
        this.pricePerDay = pricePerDay;
        this.imageUrl = imageUrl;
        this.isAvailable = isAvailable;
    }
    
    // Parcelable implementation
    protected Costume(Parcel in) {
        id = in.readString();
        name = in.readString();
        description = in.readString();
        category = in.readString();
        size = in.readString();
        pricePerDay = in.readDouble();
        imageUrl = in.readString();
        isAvailable = in.readByte() != 0;
    }
    
    public static final Creator<Costume> CREATOR = new Creator<Costume>() {
        @Override
        public Costume createFromParcel(Parcel in) {
            return new Costume(in);
        }
        
        @Override
        public Costume[] newArray(int size) {
            return new Costume[size];
        }
    };
    
    @Override
    public int describeContents() {
        return 0;
    }
    
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(name);
        dest.writeString(description);
        dest.writeString(category);
        dest.writeString(size);
        dest.writeDouble(pricePerDay);
        dest.writeString(imageUrl);
        dest.writeByte((byte) (isAvailable ? 1 : 0));
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getSize() {
        return size;
    }
    
    public void setSize(String size) {
        this.size = size;
    }
    
    public double getPricePerDay() {
        return pricePerDay;
    }
    
    public void setPricePerDay(double pricePerDay) {
        this.pricePerDay = pricePerDay;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public boolean isAvailable() {
        return isAvailable;
    }
    
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}
