package com.example.fisherinventoryapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class InventoryAdapter extends
        RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder> {

    private List<InventoryItem> items = new ArrayList<>();
    private final OnItemActionListener listener;

    // Actions handled by InventoryActivity
    public interface OnItemActionListener {
        void onIncrease(InventoryItem item);
        void onDecrease(InventoryItem item);
        void onDelete(InventoryItem item);
        void onEditTarget(InventoryItem item);
    }

    public InventoryAdapter(OnItemActionListener listener) {
        this.listener = listener;
    }

    // Update the inventory list
    public void setItems(List<InventoryItem> newItems) {
        items = new ArrayList<>(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InventoryViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory, parent, false);

        return new InventoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull InventoryViewHolder holder,
            int position) {

        InventoryItem item = items.get(position);

        holder.nameText.setText(item.getName());
        holder.quantityText.setText(
                "Qty: " + item.getQuantity()
        );

        holder.targetText.setText(
                "Target: " + item.getTargetQuantity()
        );

        holder.increaseButton.setOnClickListener(
                v -> listener.onIncrease(item)
        );

        holder.decreaseButton.setOnClickListener(
                v -> listener.onDecrease(item)
        );

        holder.deleteButton.setOnClickListener(
                v -> listener.onDelete(item)
        );

        holder.editTargetButton.setOnClickListener(
                v -> listener.onEditTarget(item)
        );
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // Holds the views for each inventory row
    static class InventoryViewHolder extends RecyclerView.ViewHolder {

        TextView nameText;
        TextView quantityText;
        TextView targetText;
        Button increaseButton;
        Button decreaseButton;
        Button deleteButton;
        Button editTargetButton;

        public InventoryViewHolder(@NonNull View itemView) {
            super(itemView);

            nameText = itemView.findViewById(
                    R.id.itemNameText
            );

            quantityText = itemView.findViewById(
                    R.id.itemQuantityText
            );

            targetText = itemView.findViewById(
                    R.id.itemTargetText
            );

            increaseButton = itemView.findViewById(
                    R.id.increaseButton
            );

            decreaseButton = itemView.findViewById(
                    R.id.decreaseButton
            );

            deleteButton = itemView.findViewById(
                    R.id.deleteButton
            );

            editTargetButton = itemView.findViewById(
                    R.id.editTargetButton
            );
        }
    }
}
