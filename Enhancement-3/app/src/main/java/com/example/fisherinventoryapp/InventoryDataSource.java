package com.example.fisherinventoryapp;

import java.util.List;

public interface InventoryDataSource {

    List<InventoryItem> getAllItems();

    List<InventoryHistoryEntry> getInventoryHistory();

    boolean addItem(String name, int quantity);

    boolean updateQuantity(int itemId, int quantity);

    boolean updateTargetQuantity(int itemId, int targetQuantity);

    boolean deleteItem(int itemId);
}
