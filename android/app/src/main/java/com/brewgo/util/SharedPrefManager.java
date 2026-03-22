package com.brewgo.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {

    private static SharedPrefManager instance;
    private final SharedPreferences prefs;

    private SharedPrefManager(Context context) {
        prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
    }

    public static SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveUser(String userId, String name, String email, String phone, String role) {
        prefs.edit()
                .putString(Constants.KEY_USER_ID,    userId)
                .putString(Constants.KEY_USER_NAME,  name)
                .putString(Constants.KEY_USER_EMAIL, email)
                .putString(Constants.KEY_USER_PHONE, phone)
                .putString(Constants.KEY_USER_ROLE,  role)
                .apply();
    }

    public String getUserId()    { return prefs.getString(Constants.KEY_USER_ID, ""); }
    public String getUserName()  { return prefs.getString(Constants.KEY_USER_NAME, ""); }
    public String getUserEmail() { return prefs.getString(Constants.KEY_USER_EMAIL, ""); }
    public String getUserPhone() { return prefs.getString(Constants.KEY_USER_PHONE, ""); }
    public String getUserRole()  { return prefs.getString(Constants.KEY_USER_ROLE, "CUSTOMER"); }
    public String getFcmToken()  { return prefs.getString(Constants.KEY_FCM_TOKEN, ""); }

    public void saveFcmToken(String token) {
        prefs.edit().putString(Constants.KEY_FCM_TOKEN, token).apply();
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
