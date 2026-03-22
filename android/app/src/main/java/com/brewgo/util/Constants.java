package com.brewgo.util;

public class Constants {

    // change this to your backend server IP/URL
    // 10.0.2.2 = emulator localhost | use PC IP for physical device
    public static final String BASE_URL = "http://192.168.31.50:8080/";

    // order statuses
    public static final String STATUS_PENDING          = "PENDING";
    public static final String STATUS_PREPARING        = "PREPARING";
    public static final String STATUS_READY            = "READY";
    public static final String STATUS_OUT_FOR_DELIVERY = "OUT_FOR_DELIVERY";
    public static final String STATUS_COMPLETED        = "COMPLETED";
    public static final String STATUS_CANCELLED        = "CANCELLED";

    // delivery types
    public static final String DELIVERY_PICKUP   = "PICKUP";
    public static final String DELIVERY_HOME     = "DELIVERY";

    // payment methods
    public static final String PAYMENT_COD     = "COD";
    public static final String PAYMENT_PAYHERE = "PAYHERE";

    // SharedPreferences keys
    public static final String PREF_NAME  = "brewgo_prefs";
    public static final String KEY_USER_ID    = "user_id";
    public static final String KEY_USER_NAME  = "user_name";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_PHONE = "user_phone";
    public static final String KEY_USER_ROLE  = "user_role";
    public static final String KEY_FCM_TOKEN  = "fcm_token";
}
