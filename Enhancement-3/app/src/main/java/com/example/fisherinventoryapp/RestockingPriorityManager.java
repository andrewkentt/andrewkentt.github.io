package com.example.fisherinventoryapp;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class RestockingPriorityManager {

    private static final int DEFAULT_THRESHOLD = 10;

    private final int reorderThreshold;
    private final boolean useItemTargets;

    // Normal mode: use each item's saved target quantity
    public RestockingPriorityManager() {
        this.reorderThreshold = DEFAULT_THRESHOLD;
        this.useItemTargets = true;
    }

    // Fixed-threshold mode, retained for compatibility
    public RestockingPriorityManager(int reorderThreshold) {
        if (reorderThreshold <= 0) {
            throw new IllegalArgumentException(
                    "Reorder threshold must be positive."
            );
        }

        this.reorderThreshold = reorderThreshold;
        this.useItemTargets = false;
    }

    // Calculate how many additional units an item needs
    private long calculateShortage(InventoryItem item) {

        int target = useItemTargets
                ? item.getTargetQuantity()
                : reorderThreshold;

        return (long) target - item.getQuantity();
    }

    // Find and prioritize items that need restocking
    public List<InventoryItem> getRestockingRecommendations(
            List<InventoryItem> inventoryItems) {

        // Items with larger shortages receive higher priority
        PriorityQueue<InventoryItem> priorityQueue =
                new PriorityQueue<>((item1, item2) -> {

                    long shortage1 = calculateShortage(item1);
                    long shortage2 = calculateShortage(item2);

                    int comparison =
                            Long.compare(shortage2, shortage1);

                    // Break equal-priority ties alphabetically
                    if (comparison == 0) {
                        comparison = item1.getName()
                                .compareToIgnoreCase(item2.getName());
                    }

                    // Use ID when names are also identical
                    if (comparison == 0) {
                        comparison = Integer.compare(
                                item1.getId(),
                                item2.getId()
                        );
                    }

                    return comparison;
                });

        // Only include items below their target quantity
        for (InventoryItem item : inventoryItems) {
            if (calculateShortage(item) > 0) {
                priorityQueue.add(item);
            }
        }

        // Retrieve recommendations in priority order
        List<InventoryItem> recommendations =
                new ArrayList<>();

        while (!priorityQueue.isEmpty()) {
            recommendations.add(priorityQueue.poll());
        }

        return recommendations;
    }
}
