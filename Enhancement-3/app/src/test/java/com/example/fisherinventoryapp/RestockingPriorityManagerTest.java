package com.example.fisherinventoryapp;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class RestockingPriorityManagerTest {

    @Test
    public void itemsAreOrderedByShortage() {
        RestockingPriorityManager manager =
                new RestockingPriorityManager();

        List<InventoryItem> items = Arrays.asList(
                new InventoryItem(1, "Shoes", 3),
                new InventoryItem(2, "Socks", 8),
                new InventoryItem(3, "Water Bottles", 0)
        );

        List<InventoryItem> results =
                manager.getRestockingRecommendations(items);

        assertEquals(3, results.size());
        assertEquals("Water Bottles", results.get(0).getName());
        assertEquals("Shoes", results.get(1).getName());
        assertEquals("Socks", results.get(2).getName());
    }

    @Test
    public void itemsAtOrAboveThresholdAreExcluded() {
        RestockingPriorityManager manager =
                new RestockingPriorityManager();

        List<InventoryItem> items = Arrays.asList(
                new InventoryItem(1, "Shoes", 5),
                new InventoryItem(2, "Socks", 10),
                new InventoryItem(3, "Hats", 15)
        );

        List<InventoryItem> results =
                manager.getRestockingRecommendations(items);

        assertEquals(1, results.size());
        assertEquals("Shoes", results.get(0).getName());
    }

    @Test
    public void emptyInventoryReturnsNoRecommendations() {
        RestockingPriorityManager manager =
                new RestockingPriorityManager();

        List<InventoryItem> results =
                manager.getRestockingRecommendations(
                        Collections.emptyList()
                );

        assertTrue(results.isEmpty());
    }

    @Test
    public void fullyStockedInventoryReturnsNoRecommendations() {
        RestockingPriorityManager manager =
                new RestockingPriorityManager();

        List<InventoryItem> items = Arrays.asList(
                new InventoryItem(1, "Shoes", 10),
                new InventoryItem(2, "Socks", 20)
        );

        assertTrue(
                manager.getRestockingRecommendations(items).isEmpty()
        );
    }

    @Test
    public void equalShortagesAreSortedByName() {
        RestockingPriorityManager manager =
                new RestockingPriorityManager();

        List<InventoryItem> items = Arrays.asList(
                new InventoryItem(1, "Zebra", 3),
                new InventoryItem(2, "Alpha", 3)
        );

        List<InventoryItem> results =
                manager.getRestockingRecommendations(items);

        assertEquals("Alpha", results.get(0).getName());
        assertEquals("Zebra", results.get(1).getName());
    }

    @Test
    public void equalNamesAndShortagesAreSortedById() {
        RestockingPriorityManager manager =
                new RestockingPriorityManager();

        List<InventoryItem> items = Arrays.asList(
                new InventoryItem(7, "Socks", 3),
                new InventoryItem(2, "Socks", 3)
        );

        List<InventoryItem> results =
                manager.getRestockingRecommendations(items);

        assertEquals(2, results.get(0).getId());
        assertEquals(7, results.get(1).getId());
    }

    @Test
    public void customThresholdWorks() {
        RestockingPriorityManager manager =
                new RestockingPriorityManager(5);

        List<InventoryItem> items = Arrays.asList(
                new InventoryItem(1, "Shoes", 3),
                new InventoryItem(2, "Socks", 7)
        );

        List<InventoryItem> results =
                manager.getRestockingRecommendations(items);

        assertEquals(1, results.size());
        assertEquals("Shoes", results.get(0).getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidThresholdIsRejected() {
        new RestockingPriorityManager(0);
    }

    @Test
    public void largeInventoryMaintainsCorrectOrder() {
        RestockingPriorityManager manager =
                new RestockingPriorityManager();

        List<InventoryItem> items = new ArrayList<>();

        // Create 1,000 inventory items with varying quantities
        for (int i = 0; i < 1000; i++) {
            items.add(
                    new InventoryItem(
                            i + 1,
                            "Item " + i,
                            i % 15
                    )
            );
        }

        List<InventoryItem> results =
                manager.getRestockingRecommendations(items);

        // 670 items have quantities below 10
        assertEquals(670, results.size());

        // Quantities should be in ascending order
        for (int i = 1; i < results.size(); i++) {
            assertTrue(
                    results.get(i - 1).getQuantity()
                            <= results.get(i).getQuantity()
            );
        }

        assertEquals(0, results.get(0).getQuantity());
    }

    @Test
    public void individualTargetsDetermineRestockingPriority() {

        RestockingPriorityManager manager =
                new RestockingPriorityManager();

        List<InventoryItem> items = Arrays.asList(
                new InventoryItem(1, "Shoes", 3, 25),
                new InventoryItem(2, "Socks", 8, 50),
                new InventoryItem(3, "Shipping Boxes", 1, 10)
        );

        List<InventoryItem> results =
                manager.getRestockingRecommendations(items);

        // Socks need 42, Shoes need 22, Boxes need 9
        assertEquals(3, results.size());
        assertEquals("Socks", results.get(0).getName());
        assertEquals("Shoes", results.get(1).getName());
        assertEquals("Shipping Boxes", results.get(2).getName());
    }

    @Test
    public void itemsMeetingIndividualTargetsAreExcluded() {

        RestockingPriorityManager manager =
                new RestockingPriorityManager();

        List<InventoryItem> items = Arrays.asList(
                new InventoryItem(1, "Shoes", 3, 25),
                new InventoryItem(2, "Socks", 15, 10),
                new InventoryItem(3, "Insoles", 5, 5)
        );

        List<InventoryItem> results =
                manager.getRestockingRecommendations(items);

        assertEquals(1, results.size());
        assertEquals("Shoes", results.get(0).getName());
    }

}
