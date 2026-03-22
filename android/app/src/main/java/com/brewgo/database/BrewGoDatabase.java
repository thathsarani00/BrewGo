package com.brewgo.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BrewGoDatabase extends SQLiteOpenHelper {

    private static final String DB_NAME    = "brewgo.db";
    private static final int    DB_VERSION = 1;

    public static final String TABLE_CART = "cart_items";
    public static final String COL_PRODUCT_ID   = "product_id";
    public static final String COL_PRODUCT_NAME = "product_name";
    public static final String COL_PRICE        = "price";
    public static final String COL_QUANTITY     = "quantity";
    public static final String COL_IMAGE_URL    = "image_url";

    private static final String CREATE_CART_TABLE =
            "CREATE TABLE " + TABLE_CART + " (" +
                    COL_PRODUCT_ID   + " INTEGER PRIMARY KEY, " +
                    COL_PRODUCT_NAME + " TEXT, " +
                    COL_PRICE        + " REAL, " +
                    COL_QUANTITY     + " INTEGER, " +
                    COL_IMAGE_URL    + " TEXT)";

    public BrewGoDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_CART_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        onCreate(db);
    }
}
