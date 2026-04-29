package com.example.lostandfound;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Name of the SQLite database file
    private static final String DB_NAME = "lostfound.db";

    // Database version number, used when upgrading the schema
    private static final int DB_VERSION = 1;

    // Table name where all item records are stored
    public static final String TABLE_NAME = "items";

    // Column names for the database table
    public static final String COL_ID = "id";
    public static final String COL_TYPE = "type";
    public static final String COL_CATEGORY = "category";
    public static final String COL_NAME = "name";
    public static final String COL_PHONE = "phone";
    public static final String COL_DESC = "description";
    public static final String COL_DATETIME = "datetime";
    public static final String COL_LOCATION = "location";
    public static final String COL_IMAGE = "imageUri";

    // Constructor: passes database name and version to the parent SQLiteOpenHelper
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // Called automatically when the database is created for the first time
    @Override
    public void onCreate(SQLiteDatabase db) {
        // SQL statement to create the items table
        String create = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TYPE + " TEXT, " +
                COL_CATEGORY + " TEXT, " +
                COL_NAME + " TEXT, " +
                COL_PHONE + " TEXT, " +
                COL_DESC + " TEXT, " +
                COL_DATETIME + " TEXT, " +
                COL_LOCATION + " TEXT, " +
                COL_IMAGE + " TEXT)";

        // Execute the SQL statement
        db.execSQL(create);
    }

    // Called when the database version changes and an upgrade is needed
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop the old table if it exists
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);

        // Recreate the table with the updated schema
        onCreate(db);
    }

    // Inserts a new lost/found item into the database
    public long insertItem(String type, String category, String name, String phone, String desc,
                           String dateTime, String location, String imageUri) {

        // Open the database for writing
        SQLiteDatabase db = getWritableDatabase();

        // Store column values in a ContentValues object
        ContentValues values = new ContentValues();
        values.put(COL_TYPE, type);
        values.put(COL_CATEGORY, category);
        values.put(COL_NAME, name);
        values.put(COL_PHONE, phone);
        values.put(COL_DESC, desc);
        values.put(COL_DATETIME, dateTime);
        values.put(COL_LOCATION, location);
        values.put(COL_IMAGE, imageUri);

        // Insert the row and return the new row ID
        return db.insert(TABLE_NAME, null, values);
    }

    // Reads all items from the database, newest first
    public ArrayList<Item> getAllItems() {
        ArrayList<Item> list = new ArrayList<>();

        // Open the database for reading
        SQLiteDatabase db = getReadableDatabase();

        // Query all rows ordered by newest item first
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC",
                null
        );

        // Move through each row and convert it into an Item object
        if (cursor.moveToFirst()) {
            do {
                list.add(new Item(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DATETIME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE))
                ));
            } while (cursor.moveToNext());
        }

        // Always close the cursor to avoid memory leaks
        cursor.close();
        return list;
    }

    // Reads items from the database filtered by category
    public ArrayList<Item> getItemsByCategory(String category) {
        ArrayList<Item> list = new ArrayList<>();

        // Open the database for reading
        SQLiteDatabase db = getReadableDatabase();

        // Prepare the query depending on whether we want all items or one category
        Cursor cursor;
        if (category == null || category.equals("All")) {
            cursor = db.rawQuery(
                    "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC",
                    null
            );
        } else {
            cursor = db.rawQuery(
                    "SELECT * FROM " + TABLE_NAME + " WHERE " + COL_CATEGORY + " = ? ORDER BY " + COL_ID + " DESC",
                    new String[]{category}
            );
        }

        // Convert the matching rows into Item objects
        if (cursor.moveToFirst()) {
            do {
                list.add(new Item(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DATETIME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE))
                ));
            } while (cursor.moveToNext());
        }

        // Close the cursor after reading
        cursor.close();
        return list;
    }

    // Deletes a row from the database using its ID
    public void deleteItem(int id) {
        // Open the database for writing
        SQLiteDatabase db = getWritableDatabase();

        // Delete the row where the ID matches
        db.delete(TABLE_NAME, COL_ID + "=?", new String[]{String.valueOf(id)});
    }
}