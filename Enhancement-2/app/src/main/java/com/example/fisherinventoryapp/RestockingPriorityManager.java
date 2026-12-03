package com.example.fisherinventoryapp;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class RestockingPriorityManager {

    private static final int DEFAULT_THRESHOLD = 10;

    private final int reorderThreshold;

    public RestockingPriorityManager() {
        this(DEFAULT_THRESHOLD);
    }

    public RestockingPriorityManager(int reorderThreshold) {
        if (reorderThreshold <= 0) {
            throw new IllegalArgumentException(
                    "Reorder threshold must be positive."
            );
        }

        this.reorderThreshold = reorderThreshold;
    }

    // Find and prioritize items that need restocking
    public List<InventoryItem> getRestockingRecommendations(
            List<InventoryItem> inventoryItems) {

        // Larger shortages receive higher priority
        PriorityQueue<InventoryItem> priorityQueue =
                new PriorityQueue<>((item1, item2) -> {

                    long shortage1 =
                            (long) reorderThreshold - item1.getQuantity();

                    long shortage2 =
                            (long) reorderThreshold - item2.getQuantity();

                    int comparison =
                            Long.compare(shortage2, shortage1);

                    // Use the item name to break equal-priority ties
                    if (comparison == 0) {
                        comparison = item1.getName()
                                .compareToIgnoreCase(item2.getName());
                    }

                    if (comparison == 0) {
                        comparison = Integer.compare(
                                item1.getId(), item2.getId()
                        );
                    }

                    return comparison;
                });

        // Check every inventory item
        for (InventoryItem item : inventoryItems) {

            if (item.getQuantity() < reorderThreshold) {
                priorityQueue.add(item);
            }
        }

        // Retrieve items in priority order
        List<InventoryItem> recommendations =
                new ArrayList<>();

        while (!priorityQueue.isEmpty()) {
            recommendations.add(priorityQueue.poll());
        }

        return recommendations;
    }
}

