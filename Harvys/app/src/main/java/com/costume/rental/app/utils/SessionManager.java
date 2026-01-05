package com.costume.rental.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    
    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    
    public SessionManager(Context context) {
        pref = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }
    
    /**
     * Save user session
     */
    public void saveUserSession(String userId, String name, String email, String role, String token) {
        editor.putString(Constants.KEY_USER_ID, userId);
        editor.putString(Constants.KEY_USER_NAME, name);
        editor.putString(Constants.KEY_USER_EMAIL, email);
        editor.putString(Constants.KEY_USER_ROLE, role);
        editor.putString(Constants.KEY_AUTH_TOKEN, token);
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.apply();
    }
    
    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return pref.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }
    
    /**
     * Get user ID
     */
    public String getUserId() {
        return pref.getString(Constants.KEY_USER_ID, null);
    }
    
    /**
     * Get user name
     */
    public String getUserName() {
        return pref.getString(Constants.KEY_USER_NAME, "");
    }
    
    /**
     * Get user email
     */
    public String getUserEmail() {
        return pref.getString(Constants.KEY_USER_EMAIL, "");
    }
    
    /**
     * Get user role
     */
    public String getUserRole() {
        return pref.getString(Constants.KEY_USER_ROLE, Constants.ROLE_USER);
    }
    
    /**
     * Get auth token
     */
    public String getAuthToken() {
        return pref.getString(Constants.KEY_AUTH_TOKEN, "");
    }
    
    /**
     * Check if user is admin
     */
    public boolean isAdmin() {
        return Constants.ROLE_ADMIN.equalsIgnoreCase(getUserRole());
    }
    
    /**
     * Clear session (logout)
     */
    public void clearSession() {
        editor.clear();
        editor.apply();
    }
}
