package com.example.fisherinventoryapp;

public class InventoryHistoryEntry {

    private final int id;
    private final int itemId;
    private final String itemName;
    private final int previousQuantity;
    private final int newQuantity;
    private final long timestamp;

    public InventoryHistoryEntry(
            int id,
            int itemId,
            String itemName,
            int previousQuantity,
            int newQuantity,
            long timestamp) {

        this.id = id;
        this.itemId = itemId;
        this.itemName = itemName;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.timestamp = timestamp;
    }

    public int getId() {
        return id;
    }

    public int getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public int getPreviousQuantity() {
        return previousQuantity;
    }

    public int getNewQuantity() {
        return newQuantity;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
