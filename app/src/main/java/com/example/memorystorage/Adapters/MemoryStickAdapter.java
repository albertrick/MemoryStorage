package com.example.memorystorage.Adapters;

import static com.example.memorystorage.Network.FBRef.refInventory;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.memorystorage.Activities.MainActivity;
import com.example.memorystorage.Enums.MemorySpeed;
import com.example.memorystorage.Fragments.AddNewFragment;
import com.example.memorystorage.Models.MemoryStick;
import com.example.memorystorage.Network.FBRef;
import com.example.memorystorage.R;

import java.util.ArrayList;

/**
 * Adapter class for managing and displaying a list of {@link MemoryStick} objects in a RecyclerView.
 * This adapter facilitates the display of memory stick details (capacity, generation, speed, etc.)
 * and provides interaction handlers for editing and deleting items from the Firebase inventory.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public class MemoryStickAdapter extends RecyclerView.Adapter<MemoryStickAdapter.MemoryViewHolder> {

    private Context context;
    private ArrayList<MemoryStick> list;

    /**
     * Constructs a new MemoryStickAdapter.
     *
     * @param context The context where the adapter is running, used for layout inflation and dialogs.
     * @param list    The list of {@link MemoryStick} objects to be displayed in the RecyclerView.
     */
    public MemoryStickAdapter(Context context, ArrayList<MemoryStick> list) {
        this.context = context;
        this.list = list;
    }

    /**
     * Inflates the layout for individual memory stick items.
     *
     * @param parent      The ViewGroup into which the new View will be added after it is bound to an adapter position.
     * @param viewType    The view type of the new View.
     * @return A new {@link MemoryViewHolder} that holds the View for each list item.
     */
    @NonNull
    @Override
    public MemoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.memory_item, parent, false);
        return new MemoryViewHolder(v);
    }

    /**
     * Binds the data from a specific {@link MemoryStick} object to the UI components in the ViewHolder.
     * Sets up click listeners for the Edit and Delete actions.
     *
     * @param holder      The ViewHolder which should be updated to represent the contents of the item at the given position.
     * @param position    The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull MemoryViewHolder holder, int position) {
        MemoryStick stick = list.get(position);

        holder.tvSpecs.setText(stick.getCapacity() + " - " + stick.getGeneration());
        holder.tvModelInfo.setText(stick.getFormFactor().toString() + " - " + stick.getSpeed());
        holder.tvManufacturer.setText(stick.getManufacturer());

        holder.btnDelete.setOnClickListener(v -> showDeleteDialog(stick, position));

        holder.btnEdit.setOnClickListener(v -> {
            if (context instanceof MainActivity) {
                ((MainActivity) context).navigateToEdit(stick);
            }
        });
    }

    /**
     * Displays a confirmation dialog to the user before deleting a memory stick from the Firebase database.
     *
     * @param stick     The {@link MemoryStick} object to be deleted.
     * @param position  The position of the item in the list.
     */
    private void showDeleteDialog(MemoryStick stick, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Memory stick delete")
                .setMessage("Are you sure to want to delete from the inventory:\n" +
                        stick.getCapacity() + " - " + stick.getGeneration() + "\n" +
                        stick.getFormFactor().toString() + " - " + stick.getSpeed() + "\n" +
                        stick.getManufacturer())
                .setPositiveButton("Confirm", (dialog, which) -> {
                    refInventory.document(stick.getKeyId()).delete()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(context, "Stick deleted", Toast.LENGTH_LONG).show();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Returns the total number of items in the data set held by the adapter.
     *
     * @return The size of the memory stick list.
     */
    @Override
    public int getItemCount() {
        return list.size();
    }

    /**
     * ViewHolder class that provides a reference to the views for each data item.
     * Used to cache the view references to avoid repeated calls to {@code findViewById}.
     */
    public static class MemoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvModelInfo, tvSpecs, tvManufacturer;
        ImageButton btnEdit, btnDelete;

        public MemoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvModelInfo = itemView.findViewById(R.id.tvModelInfo);
            tvSpecs = itemView.findViewById(R.id.tvSpecs);
            tvManufacturer = itemView.findViewById(R.id.tvManufacturer);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}