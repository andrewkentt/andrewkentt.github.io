package com.example.fisherinventoryapp;

public class InventoryItem {

    private final int id;
    private final String name;
    private final int quantity;
    private final int targetQuantity;

    // Keep the original constructor for compatibility
    public InventoryItem(int id, String name, int quantity) {
        this(id, name, quantity, 10);
    }

    // New constructor that accepts a custom target quantity
    public InventoryItem(int id, String name, int quantity,
                         int targetQuantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.targetQuantity = targetQuantity;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getTargetQuantity() {
        return targetQuantity;
    }
}
