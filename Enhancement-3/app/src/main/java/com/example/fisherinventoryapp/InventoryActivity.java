package com.example.fisherinventoryapp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.text.InputType;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class InventoryActivity extends AppCompatActivity {

    private RecyclerView inventoryRecyclerView;
    private InventoryAdapter inventoryAdapter;
    private TextView emptyInventoryText;

    private EditText itemNameInput;
    private EditText itemQuantityInput;
    private Button addItemButton;

    private InventoryService inventoryService;

    private static final String PREFS_NAME = "notification_preferences";
    private static final String SMS_ENABLED = "sms_alerts_enabled";
    private static final String PHONE_NUMBER = "phone_number";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Load the new RecyclerView layout
        setContentView(R.layout.activity_inventory_recycler);

        inventoryRecyclerView = findViewById(
                R.id.inventoryRecyclerView
        );

        emptyInventoryText = findViewById(
                R.id.emptyInventoryText
        );

        itemNameInput = findViewById(R.id.itemNameInput);
        itemQuantityInput = findViewById(R.id.itemQuantityInput);
        addItemButton = findViewById(R.id.addItemButton);

        Button viewRestockingButton =
                findViewById(R.id.viewRestockingButton);

        Button viewHistoryButton =
                findViewById(R.id.viewHistoryButton);

        Button notificationSettingsButton =
                findViewById(R.id.notificationSettingsButton);

        // Connect the service and repository
        inventoryService = new InventoryService(
                new InventoryRepository(this)
        );

        // Set up the RecyclerView adapter
        inventoryAdapter = new InventoryAdapter(
                new InventoryAdapter.OnItemActionListener() {

                    @Override
                    public void onIncrease(InventoryItem item) {
                        increaseQuantity(item);
                    }

                    @Override
                    public void onDecrease(InventoryItem item) {
                        decreaseQuantity(item);
                    }

                    @Override
                    public void onDelete(InventoryItem item) {
                        confirmDelete(item);
                    }

                    @Override
                    public void onEditTarget(InventoryItem item) {
                        editTarget(item);
                    }
                }
        );

        inventoryRecyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        inventoryRecyclerView.setAdapter(inventoryAdapter);

        addItemButton.setOnClickListener(v -> addItem());

        viewRestockingButton.setOnClickListener(
                v -> showRestockingPriorities()
        );

        viewHistoryButton.setOnClickListener(
                v -> showInventoryHistory()
        );

        notificationSettingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    InventoryActivity.this,
                    NotificationActivity.class
            );

            startActivity(intent);
        });

        loadInventory();
    }

    // Add a new inventory item
    private void addItem() {

        String name = itemNameInput.getText().toString().trim();
        String quantityText =
                itemQuantityInput.getText().toString().trim();

        if (name.isEmpty() || quantityText.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter an item name and quantity.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int quantity;

        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException e) {
            Toast.makeText(
                    this,
                    "Please enter a valid quantity.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (quantity < 0) {
            Toast.makeText(
                    this,
                    "Quantity cannot be negative.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (inventoryService.addItem(name, quantity)) {

            Toast.makeText(
                    this,
                    "Item added.",
                    Toast.LENGTH_SHORT
            ).show();

            itemNameInput.setText("");
            itemQuantityInput.setText("");

            loadInventory();

        } else {
            Toast.makeText(
                    this,
                    "Item could not be added.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Refresh inventory using the adapter
    private void loadInventory() {

        List<InventoryItem> items =
                inventoryService.getAllItems();

        inventoryAdapter.setItems(items);

        // Display a message when no items are saved
        emptyInventoryText.setVisibility(
                items.isEmpty() ? View.VISIBLE : View.GONE
        );
    }

    private void showRestockingPriorities() {

        List<InventoryItem> recommendations =
                inventoryService.getRestockingRecommendations();

        String message;

        if (recommendations.isEmpty()) {

            message = "No items currently need restocking.";

        } else {

            StringBuilder builder = new StringBuilder();

            for (int i = 0; i < recommendations.size(); i++) {

                InventoryItem item = recommendations.get(i);


                long amountNeeded =
                        (long) item.getTargetQuantity() - item.getQuantity();

                builder.append(i + 1)
                        .append(". ")
                        .append(item.getName())
                        .append("\n")
                        .append("In Stock: ")
                        .append(item.getQuantity())
                        .append(" | Target: ")
                        .append(item.getTargetQuantity())
                        .append("\n")
                        .append("Order ")
                        .append(amountNeeded)
                        .append(" more")
                        .append("\n\n");
            }

            message = builder.toString();
        }

        new AlertDialog.Builder(this)
                .setTitle("Restocking Priorities")
                .setMessage(message)
                .setPositiveButton("Close", null)
                .show();
    }

    private void showInventoryHistory() {

        List<InventoryHistoryEntry> history =
                inventoryService.getInventoryHistory();

        String message;

        if (history.isEmpty()) {

            message = "No inventory changes have been recorded yet.";

        } else {

            StringBuilder builder = new StringBuilder();

            SimpleDateFormat dateFormat = new SimpleDateFormat(
                    "MMM d, yyyy 'at' h:mm a",
                    Locale.getDefault()
            );

            for (InventoryHistoryEntry entry : history) {

                String date = dateFormat.format(
                        new Date(entry.getTimestamp())
                );

                long difference =
                        (long) entry.getNewQuantity()
                                - entry.getPreviousQuantity();

                builder.append(entry.getItemName())
                        .append("\n")
                        .append(date)
                        .append("\n")
                        .append("Previous: ")
                        .append(entry.getPreviousQuantity())
                        .append(" | New: ")
                        .append(entry.getNewQuantity())
                        .append("\n")
                        .append("Change: ")
                        .append(difference > 0 ? "+" : "")
                        .append(difference)
                        .append("\n\n");
            }

            message = builder.toString().trim();
        }

        new AlertDialog.Builder(this)
                .setTitle("Inventory History")
                .setMessage(message)
                .setPositiveButton("Close", null)
                .show();
    }

    private void editTarget(InventoryItem item) {

        EditText targetInput = new EditText(this);

        targetInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        targetInput.setText(
                String.valueOf(item.getTargetQuantity())
        );
        targetInput.selectAll();

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Target Quantity")
                .setMessage(
                        "Enter the target quantity for "
                                + item.getName() + "."
                )
                .setView(targetInput)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(ignored -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String input = targetInput.getText()
                                .toString().trim();

                        int newTarget;

                        try {
                            newTarget = Integer.parseInt(input);
                        } catch (NumberFormatException e) {
                            targetInput.setError(
                                    "Enter a valid whole number."
                            );
                            return;
                        }

                        if (newTarget <= 0) {
                            targetInput.setError(
                                    "Target must be greater than zero."
                            );
                            return;
                        }

                        boolean updated =
                                inventoryService.updateTargetQuantity(
                                        item.getId(),
                                        newTarget
                                );

                        if (updated) {

                            Toast.makeText(
                                    this,
                                    "Target quantity updated.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadInventory();
                            dialog.dismiss();

                        } else {

                            Toast.makeText(
                                    this,
                                    "Target quantity could not be updated.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    });
        });

        dialog.show();
    }

    // Increase an item's quantity
    private void increaseQuantity(InventoryItem item) {

        boolean updated =
                inventoryService.increaseQuantity(item);

        if (updated) {
            loadInventory();
        } else {
            Toast.makeText(
                    this,
                    "Item quantity could not be updated.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Decrease an item's quantity
    private void decreaseQuantity(InventoryItem item) {

        boolean updated =
                inventoryService.decreaseQuantity(item);

        if (updated) {

            // Notify when stock changes from 1 to 0
            if (item.getQuantity() == 1) {
                sendLowInventorySms(item.getName());
            }

            loadInventory();

        } else {
            Toast.makeText(
                    this,
                    "Item quantity could not be updated.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Confirm before deleting an item
    private void confirmDelete(InventoryItem item) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Item")
                .setMessage(
                        "Are you sure you want to delete "
                                + item.getName() + "?"
                )
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted =
                            inventoryService.deleteItem(
                                    item.getId()
                            );

                    if (deleted) {
                        Toast.makeText(
                                this,
                                "Item deleted.",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadInventory();

                    } else {
                        Toast.makeText(
                                this,
                                "Item could not be deleted.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton(
                        "Cancel",
                        (dialog, which) -> dialog.dismiss()
                )
                .show();
    }

    // Existing SMS notification functionality
    private void sendLowInventorySms(String itemName) {

        SharedPreferences preferences =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        boolean smsEnabled =
                preferences.getBoolean(SMS_ENABLED, false);

        String phoneNumber =
                preferences.getString(PHONE_NUMBER, "");

        boolean permissionGranted =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.SEND_SMS
                ) == PackageManager.PERMISSION_GRANTED;

        if (!smsEnabled || !permissionGranted) {
            return;
        }

        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "No phone number is saved.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String message =
                "Inventory Alert: "
                        + itemName
                        + " has reached zero stock.";

        try {

            SmsManager smsManager =
                    getSystemService(SmsManager.class);

            if (smsManager != null) {

                smsManager.sendTextMessage(
                        phoneNumber,
                        null,
                        message,
                        null,
                        null
                );

                Toast.makeText(
                        this,
                        "SMS alert triggered.",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                Toast.makeText(
                        this,
                        "SMS is not available on this device.",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "SMS alert could not be sent.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
