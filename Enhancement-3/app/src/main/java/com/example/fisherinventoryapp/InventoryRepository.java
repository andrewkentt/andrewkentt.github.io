package com.example.fisherinventoryapp;

import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

public class InventoryRepository implements InventoryDataSource {

    private final DatabaseHelper databaseHelper;

    public InventoryRepository(Context context) {
        databaseHelper = new DatabaseHelper(context);
    }

    // Retrieve all inventory items
    public List<InventoryItem> getAllItems() {
        List<InventoryItem> items = new ArrayList<>();

        try (Cursor cursor = databaseHelper.getAllInventoryItems()) {

            while (cursor.moveToNext()) {
                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                );

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")
                );

                int quantity = cursor.getInt(
                        cursor.getColumnIndexOrThrow("quantity")
                );

                int targetQuantity = cursor.getInt(
                        cursor.getColumnIndexOrThrow("target_quantity")
                );

                items.add(new InventoryItem(
                        id,
                        name,
                        quantity,
                        targetQuantity
                ));
            }
        }

        return items;
    }

    // Add a new inventory item
    public boolean addItem(String name, int quantity) {
        return databaseHelper.addInventoryItem(name, quantity);
    }

    // Update an item's quantity
    public boolean updateQuantity(int itemId, int quantity) {
        return databaseHelper.updateInventoryQuantity(
                itemId, quantity
        );
    }

    // Update an item's target stock quantity
    public boolean updateTargetQuantity(
            int itemId, int targetQuantity) {

        return databaseHelper.updateInventoryTargetQuantity(
                itemId, targetQuantity
        );
    }

    // Delete an inventory item
    public boolean deleteItem(int itemId) {
        return databaseHelper.deleteInventoryItem(itemId);
    }

    // Retrieve inventory history from SQLite
    @Override
    public List<InventoryHistoryEntry> getInventoryHistory() {

        List<InventoryHistoryEntry> history = new ArrayList<>();

        try (Cursor cursor = databaseHelper.getInventoryHistory()) {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                );

                int itemId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("item_id")
                );

                String itemName = cursor.getString(
                        cursor.getColumnIndexOrThrow("item_name")
                );

                int previousQuantity = cursor.getInt(
                        cursor.getColumnIndexOrThrow("previous_quantity")
                );

                int newQuantity = cursor.getInt(
                        cursor.getColumnIndexOrThrow("new_quantity")
                );

                long timestamp = cursor.getLong(
                        cursor.getColumnIndexOrThrow("changed_at")
                );

                history.add(new InventoryHistoryEntry(
                        id,
                        itemId,
                        itemName,
                        previousQuantity,
                        newQuantity,
                        timestamp
                ));
            }
        }

        return history;
    }
}
