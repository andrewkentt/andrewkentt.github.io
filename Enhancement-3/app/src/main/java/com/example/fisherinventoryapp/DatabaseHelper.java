package com.example.fisherinventoryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "inventory.db";
    private static final int DATABASE_VERSION = 3;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String USER_ID = "id";
    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";

    // Inventory table
    private static final String TABLE_INVENTORY = "inventory";
    private static final String ITEM_ID = "id";
    private static final String ITEM_NAME = "item_name";
    private static final String ITEM_QUANTITY = "quantity";
    private static final String ITEM_TARGET_QUANTITY = "target_quantity";

    // Inventory history table
    private static final String TABLE_HISTORY = "inventory_history";
    private static final String HISTORY_ID = "id";
    private static final String HISTORY_ITEM_ID = "item_id";
    private static final String HISTORY_ITEM_NAME = "item_name";
    private static final String HISTORY_PREVIOUS_QTY = "previous_quantity";
    private static final String HISTORY_NEW_QTY = "new_quantity";
    private static final String HISTORY_TIMESTAMP = "changed_at";


    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create a table to record inventory quantity changes
    private void createHistoryTable(SQLiteDatabase db) {

        String createHistoryTable =
                "CREATE TABLE IF NOT EXISTS " + TABLE_HISTORY + " (" +
                        HISTORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        HISTORY_ITEM_ID + " INTEGER NOT NULL, " +
                        HISTORY_ITEM_NAME + " TEXT NOT NULL, " +
                        HISTORY_PREVIOUS_QTY +
                        " INTEGER NOT NULL CHECK(" +
                        HISTORY_PREVIOUS_QTY + " >= 0), " +
                        HISTORY_NEW_QTY +
                        " INTEGER NOT NULL CHECK(" +
                        HISTORY_NEW_QTY + " >= 0), " +
                        HISTORY_TIMESTAMP + " INTEGER NOT NULL)";

        db.execSQL(createHistoryTable);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createUsersTable =
                "CREATE TABLE " + TABLE_USERS + " (" +
                        USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        USERNAME + " TEXT UNIQUE, " +
                        PASSWORD + " TEXT)";

        String createInventoryTable =
                "CREATE TABLE " + TABLE_INVENTORY + " (" +
                        ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        ITEM_NAME + " TEXT, " +
                        ITEM_QUANTITY + " INTEGER, " +
                        ITEM_TARGET_QUANTITY + " INTEGER NOT NULL DEFAULT 10)";

        db.execSQL(createUsersTable);
        db.execSQL(createInventoryTable);
        createHistoryTable(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        // Version 2: Add target quantities without deleting records
        if (oldVersion < 2) {
            db.execSQL(
                    "ALTER TABLE " + TABLE_INVENTORY +
                            " ADD COLUMN " + ITEM_TARGET_QUANTITY +
                            " INTEGER NOT NULL DEFAULT 10"
            );
        }

        // Version 3: Add inventory transaction history
        if (oldVersion < 3) {
            createHistoryTable(db);
        }
    }

    // ---------------- USER METHODS ----------------

    public boolean addUser(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(USERNAME, username);

        // Store a salted password hash instead of plaintext
        values.put(
                PASSWORD,
                PasswordHasher.hashPassword(password)
        );

        long result = db.insert(TABLE_USERS, null, values);

        return result != -1;
    }


    public boolean userExists(String username) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{USER_ID},
                USERNAME + "=?",
                new String[]{username},
                null,
                null,
                null
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }

    public boolean checkUser(String username, String password) {

        if (username == null || password == null
                || username.trim().isEmpty() || password.isEmpty()) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();
        String storedPassword;

        // Retrieve the saved password value by username
        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{PASSWORD},
                USERNAME + "=?",
                new String[]{username},
                null,
                null,
                null
        )) {

            if (!cursor.moveToFirst()) {
                return false;
            }

            storedPassword = cursor.getString(0);
        }

        if (storedPassword == null) {
            return false;
        }

        // Verify accounts that already use password hashing
        if (PasswordHasher.isHashed(storedPassword)) {
            return PasswordHasher.verifyPassword(
                    password, storedPassword
            );
        }

        // Check an older account with a plaintext password
        boolean validLegacyPassword = MessageDigest.isEqual(
                password.getBytes(StandardCharsets.UTF_8),
                storedPassword.getBytes(StandardCharsets.UTF_8)
        );

        if (!validLegacyPassword) {
            return false;
        }

        // Upgrade the old password after successful login
        ContentValues values = new ContentValues();

        values.put(
                PASSWORD,
                PasswordHasher.hashPassword(password)
        );

        int rowsUpdated = db.update(
                TABLE_USERS,
                values,
                USERNAME + "=? AND " + PASSWORD + "=?",
                new String[]{username, storedPassword}
        );

        return rowsUpdated == 1;
    }

    // ---------------- INVENTORY METHODS ----------------

    // Create
    public boolean addInventoryItem(String name, int quantity) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(ITEM_NAME, name);
        values.put(ITEM_QUANTITY, quantity);

        long result = db.insert(TABLE_INVENTORY, null, values);

        return result != -1;
    }

    // Read
    public Cursor getAllInventoryItems() {
        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_INVENTORY,
                null,
                null,
                null,
                null,
                null,
                ITEM_ID + " ASC"
        );
    }


    // Update inventory and save the change to history
    public boolean updateInventoryQuantity(int id, int quantity) {

        if (id <= 0 || quantity < 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        try {
            db.beginTransaction();

            String itemName;
            int previousQuantity;

            // Find the item's current information
            try (Cursor cursor = db.query(
                    TABLE_INVENTORY,
                    new String[]{ITEM_NAME, ITEM_QUANTITY},
                    ITEM_ID + "=?",
                    new String[]{String.valueOf(id)},
                    null,
                    null,
                    null
            )) {

                if (!cursor.moveToFirst()) {
                    return false;
                }

                itemName = cursor.getString(
                        cursor.getColumnIndexOrThrow(ITEM_NAME)
                );

                previousQuantity = cursor.getInt(
                        cursor.getColumnIndexOrThrow(ITEM_QUANTITY)
                );
            }

            // No history entry is needed if nothing changed
            if (previousQuantity == quantity) {
                db.setTransactionSuccessful();
                return true;
            }

            // Update the current inventory quantity
            ContentValues values = new ContentValues();
            values.put(ITEM_QUANTITY, quantity);

            int rowsUpdated = db.update(
                    TABLE_INVENTORY,
                    values,
                    ITEM_ID + "=?",
                    new String[]{String.valueOf(id)}
            );

            if (rowsUpdated != 1) {
                return false;
            }

            // Record the quantity change
            ContentValues historyValues = new ContentValues();

            historyValues.put(HISTORY_ITEM_ID, id);
            historyValues.put(HISTORY_ITEM_NAME, itemName);
            historyValues.put(
                    HISTORY_PREVIOUS_QTY, previousQuantity
            );
            historyValues.put(HISTORY_NEW_QTY, quantity);
            historyValues.put(
                    HISTORY_TIMESTAMP,
                    System.currentTimeMillis()
            );

            long historyId = db.insert(
                    TABLE_HISTORY,
                    null,
                    historyValues
            );

            if (historyId == -1) {
                return false;
            }

            // Save both changes together
            db.setTransactionSuccessful();
            return true;

        } catch (SQLiteException e) {
            return false;

        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
        }
    }

    // Update an item's target quantity
    public boolean updateInventoryTargetQuantity(
            int id, int targetQuantity) {

        // Prevent invalid item IDs and target quantities
        if (id <= 0 || targetQuantity <= 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(ITEM_TARGET_QUANTITY, targetQuantity);

        int rowsUpdated = db.update(
                TABLE_INVENTORY,
                values,
                ITEM_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        return rowsUpdated > 0;
    }

    // Delete
    public boolean deleteInventoryItem(int id) {
        SQLiteDatabase db = getWritableDatabase();

        int rowsDeleted = db.delete(
                TABLE_INVENTORY,
                ITEM_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        return rowsDeleted > 0;
    }

    // Retrieve inventory history, newest changes first
    public Cursor getInventoryHistory() {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_HISTORY,
                null,
                null,
                null,
                null,
                null,
                HISTORY_TIMESTAMP + " DESC, " + HISTORY_ID + " DESC"
        );
    }
}