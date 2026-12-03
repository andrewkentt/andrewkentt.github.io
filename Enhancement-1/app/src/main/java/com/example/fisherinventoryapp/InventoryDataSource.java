package com.example.fisherinventoryapp;

import java.util.List;

public interface InventoryDataSource {

    List<InventoryItem> getAllItems();

    boolean addItem(String name, int quantity);

    boolean updateQuantity(int itemId, int quantity);

    boolean deleteItem(int itemId);
}
