package com.brewgo.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.brewgo.model.CartItem;
import java.util.ArrayList;
import java.util.List;

public class CartDao {

    private final BrewGoDatabase dbHelper;

    public CartDao(Context context) {
        dbHelper = new BrewGoDatabase(context);
    }

    public void addOrUpdate(CartItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(BrewGoDatabase.COL_PRODUCT_ID,   item.getProductId());
        values.put(BrewGoDatabase.COL_PRODUCT_NAME, item.getProductName());
        values.put(BrewGoDatabase.COL_PRICE,        item.getPrice());
        values.put(BrewGoDatabase.COL_QUANTITY,     item.getQuantity());
        values.put(BrewGoDatabase.COL_IMAGE_URL,    item.getImageUrl());

        // insert or replace handles both add and update
        db.insertWithOnConflict(BrewGoDatabase.TABLE_CART, null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public void removeItem(int productId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(BrewGoDatabase.TABLE_CART,
                BrewGoDatabase.COL_PRODUCT_ID + "=?",
                new String[]{String.valueOf(productId)});
        db.close();
    }

    public void clearCart() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(BrewGoDatabase.TABLE_CART, null, null);
        db.close();
    }

    public List<CartItem> getAll() {
        List<CartItem> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(BrewGoDatabase.TABLE_CART, null,
                null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                CartItem item = new CartItem(
                        cursor.getInt(cursor.getColumnIndexOrThrow(BrewGoDatabase.COL_PRODUCT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BrewGoDatabase.COL_PRODUCT_NAME)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(BrewGoDatabase.COL_PRICE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(BrewGoDatabase.COL_QUANTITY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(BrewGoDatabase.COL_IMAGE_URL))
                );
                items.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return items;
    }

    public int getCartCount() {
        return getAll().size();
    }
}
