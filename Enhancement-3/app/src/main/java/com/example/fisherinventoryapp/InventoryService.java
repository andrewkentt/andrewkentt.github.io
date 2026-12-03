package com.example.fisherinventoryapp;

import java.util.List;

public class InventoryService {

    private final InventoryDataSource repository;

    public InventoryService(InventoryDataSource repository) {
        this.repository = repository;
    }

    // Get all inventory items
    public List<InventoryItem> getAllItems() {
        return repository.getAllItems();
    }

    // Get the inventory change history
    public List<InventoryHistoryEntry> getInventoryHistory() {
        return repository.getInventoryHistory();
    }

    // Get inventory items that need restocking
    public List<InventoryItem> getRestockingRecommendations() {

        RestockingPriorityManager priorityManager =
                new RestockingPriorityManager();

        return priorityManager.getRestockingRecommendations(
                repository.getAllItems()
        );
    }

    // Add an item after checking the input
    public boolean addItem(String name, int quantity) {

        if (name == null || name.trim().isEmpty()) {
            return false;
        }

        if (quantity < 0) {
            return false;
        }

        return repository.addItem(name.trim(), quantity);
    }

    // Update an item's quantity
    public boolean updateQuantity(int itemId, int quantity) {

        if (itemId <= 0 || quantity < 0) {
            return false;
        }

        return repository.updateQuantity(itemId, quantity);
    }

    // Update an item's target quantity
    public boolean updateTargetQuantity(int itemId, int targetQuantity) {

        if (itemId <= 0 || targetQuantity <= 0) {
            return false;
        }

        return repository.updateTargetQuantity(itemId, targetQuantity);
    }

    // Increase an item's quantity
    public boolean increaseQuantity(InventoryItem item) {

        if (item == null || item.getQuantity() == Integer.MAX_VALUE) {
            return false;
        }

        return updateQuantity(
                item.getId(),
                item.getQuantity() + 1
        );
    }

    // Decrease an item's quantity without going below zero
    public boolean decreaseQuantity(InventoryItem item) {

        if (item == null) {
            return false;
        }

        int newQuantity = Math.max(
                0,
                item.getQuantity() - 1
        );

        return updateQuantity(item.getId(), newQuantity);
    }

    // Delete an inventory item
    public boolean deleteItem(int itemId) {

        if (itemId <= 0) {
            return false;
        }

        return repository.deleteItem(itemId);
    }
}
