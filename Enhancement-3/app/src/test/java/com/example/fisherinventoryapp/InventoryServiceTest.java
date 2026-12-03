package com.example.fisherinventoryapp;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class InventoryServiceTest {

    private FakeInventoryDataSource fakeRepository;
    private InventoryService inventoryService;

    @Before
    public void setUp() {
        fakeRepository = new FakeInventoryDataSource();
        inventoryService = new InventoryService(fakeRepository);
    }

    @Test
    public void addItemRejectsInvalidInput() {
        assertFalse(inventoryService.addItem("", 5));
        assertFalse(inventoryService.addItem("   ", 5));
        assertFalse(inventoryService.addItem(null, 5));
        assertFalse(inventoryService.addItem("Shoes", -1));

        assertTrue(fakeRepository.getAllItems().isEmpty());
    }

    @Test
    public void addItemAcceptsValidInput() {
        assertTrue(inventoryService.addItem(" Running Shoes ", 10));

        List<InventoryItem> items = fakeRepository.getAllItems();

        assertEquals(1, items.size());
        assertEquals("Running Shoes", items.get(0).getName());
        assertEquals(10, items.get(0).getQuantity());
    }

    @Test
    public void increaseQuantityWorks() {
        InventoryItem item =
                fakeRepository.addSampleItem(1, "Shoes", 5);

        assertTrue(inventoryService.increaseQuantity(item));

        assertEquals(
                6,
                fakeRepository.getAllItems().get(0).getQuantity()
        );
    }

    @Test
    public void decreaseQuantityStopsAtZero() {
        InventoryItem item =
                fakeRepository.addSampleItem(1, "Shoes", 1);

        assertTrue(inventoryService.decreaseQuantity(item));

        InventoryItem updatedItem =
                fakeRepository.getAllItems().get(0);

        assertEquals(0, updatedItem.getQuantity());

        // Decreasing an item at zero must not create
        // a negative quantity.
        assertTrue(inventoryService.decreaseQuantity(updatedItem));

        assertEquals(
                0,
                fakeRepository.getAllItems().get(0).getQuantity()
        );
    }

    @Test
    public void increaseQuantityPreventsOverflow() {
        InventoryItem item = fakeRepository.addSampleItem(
                1,
                "Shoes",
                Integer.MAX_VALUE
        );

        assertFalse(inventoryService.increaseQuantity(item));

        assertEquals(
                Integer.MAX_VALUE,
                fakeRepository.getAllItems().get(0).getQuantity()
        );
    }

    @Test
    public void updateQuantityRejectsInvalidValues() {
        assertFalse(inventoryService.updateQuantity(0, 5));
        assertFalse(inventoryService.updateQuantity(-1, 5));
        assertFalse(inventoryService.updateQuantity(1, -5));

        // Item 999 does not exist.
        assertFalse(inventoryService.updateQuantity(999, 5));
    }

    @Test
    public void deleteItemHandlesMissingItems() {
        assertFalse(inventoryService.deleteItem(-1));
        assertFalse(inventoryService.deleteItem(999));

        fakeRepository.addSampleItem(1, "Shoes", 5);

        assertTrue(inventoryService.deleteItem(1));
        assertTrue(fakeRepository.getAllItems().isEmpty());
    }

    @Test
    public void updateTargetRejectsInvalidValues() {

        fakeRepository.addSampleItem(1, "Shoes", 5);

        assertFalse(inventoryService.updateTargetQuantity(0, 20));
        assertFalse(inventoryService.updateTargetQuantity(-1, 20));
        assertFalse(inventoryService.updateTargetQuantity(1, 0));
        assertFalse(inventoryService.updateTargetQuantity(1, -5));

        assertEquals(
                10,
                fakeRepository.getAllItems().get(0).getTargetQuantity()
        );
    }

    @Test
    public void updateTargetSavesNewValue() {

        fakeRepository.addSampleItem(1, "Shoes", 5);

        assertTrue(
                inventoryService.updateTargetQuantity(1, 25)
        );

        InventoryItem updated =
                fakeRepository.getAllItems().get(0);

        assertEquals(25, updated.getTargetQuantity());
        assertEquals(5, updated.getQuantity());

        // Updating current stock should not reset the target
        assertTrue(inventoryService.updateQuantity(1, 8));

        InventoryItem afterQuantityChange =
                fakeRepository.getAllItems().get(0);

        assertEquals(25, afterQuantityChange.getTargetQuantity());
        assertEquals(8, afterQuantityChange.getQuantity());
    }

    @Test
    public void updateTargetRejectsMissingItem() {

        assertFalse(
                inventoryService.updateTargetQuantity(999, 25)
        );
    }

    // A fake repository lets us test without SQLite.
    private static class FakeInventoryDataSource
            implements InventoryDataSource {

        private final Map<Integer, InventoryItem> items =
                new LinkedHashMap<>();

        private int nextId = 1;

        public InventoryItem addSampleItem(
                int id, String name, int quantity) {

            InventoryItem item =
                    new InventoryItem(id, name, quantity);

            items.put(id, item);
            nextId = Math.max(nextId, id + 1);

            return item;
        }

        @Override
        public List<InventoryHistoryEntry> getInventoryHistory() {
            return new ArrayList<>();
        }

        @Override
        public List<InventoryItem> getAllItems() {
            return new ArrayList<>(items.values());
        }

        @Override
        public boolean addItem(String name, int quantity) {
            addSampleItem(nextId++, name, quantity);
            return true;
        }

        @Override
        public boolean updateQuantity(int itemId, int quantity) {
            InventoryItem existing = items.get(itemId);

            if (existing == null) {
                return false;
            }

            items.put(
                    itemId,
                    new InventoryItem(
                            itemId,
                            existing.getName(),
                            quantity,
                            existing.getTargetQuantity()
                    )
            );

            return true;
        }

        @Override
        public boolean updateTargetQuantity(int itemId, int targetQuantity) {

            InventoryItem existing = items.get(itemId);

            if (existing == null) {
                return false;
            }

            items.put(
                    itemId,
                    new InventoryItem(
                            itemId,
                            existing.getName(),
                            existing.getQuantity(),
                            targetQuantity
                    )
            );

            return true;
        }

        @Override
        public boolean deleteItem(int itemId) {
            return items.remove(itemId) != null;
        }
    }
}

