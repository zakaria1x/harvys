package com.costume.rental.app.utils;

public class Constants {
    
    // API Configuration
    // TODO: Update this with your Flask backend URL
    public static final String BASE_URL = "http://10.0.2.2:5000"; // Android emulator localhost
    // For physical device, use: "http://YOUR_IP_ADDRESS:5000"
    
    // SharedPreferences keys
    public static final String PREF_NAME = "HarvysPref";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_ROLE = "user_role";
    public static final String KEY_AUTH_TOKEN = "auth_token";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    
    // User roles
    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";
    
    // API endpoints
    public static final String ENDPOINT_LOGIN = "/api/auth/login";
    public static final String ENDPOINT_REGISTER = "/api/auth/register";
    public static final String ENDPOINT_COSTUMES = "/api/costumes";
    public static final String ENDPOINT_RENTALS = "/api/rentals";
    
    // Request codes
    public static final int REQUEST_ADD_COSTUME = 1001;
    public static final int REQUEST_EDIT_COSTUME = 1002;
}
