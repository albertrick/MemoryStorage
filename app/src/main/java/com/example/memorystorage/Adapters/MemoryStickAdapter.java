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

import com.example.memorystorage.Enums.MemorySpeed;
import com.example.memorystorage.Fragments.AddNewFragment;
import com.example.memorystorage.Models.MemoryStick;
import com.example.memorystorage.Network.FBRef;
import com.example.memorystorage.R;

import java.util.ArrayList;

public class MemoryStickAdapter extends RecyclerView.Adapter<MemoryStickAdapter.MemoryViewHolder> {

    private Context context;
    private ArrayList<MemoryStick> list;

    public MemoryStickAdapter(Context context, ArrayList<MemoryStick> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public MemoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.memory_item, parent, false);
        return new MemoryViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MemoryViewHolder holder, int position) {
        MemoryStick stick = list.get(position);

        holder.tvSpecs.setText(stick.getCapacity() + " - " + stick.getGeneration());
        holder.tvModelInfo.setText(stick.getFormFactor().toString() + " - " + stick.getSpeed());
        holder.tvManufacturer.setText(stick.getManufacturer());

        // כפתור מחיקה עם אישור
        holder.btnDelete.setOnClickListener(v -> showDeleteDialog(stick, position));

        // כפתור עריכה
        holder.btnEdit.setOnClickListener(v -> {
            AddNewFragment editFrag = new AddNewFragment();
            Bundle bundle = new Bundle();
            bundle.putSerializable("edit_stick", stick); // דורש ש-MemoryStick יממש Serializable
            editFrag.setArguments(bundle);

            ((AppCompatActivity)context).getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, editFrag) // ה-ID של ה-container הראשי שלך
                    .addToBackStack(null)
                    .commit();
        });
    }

    private void showDeleteDialog(MemoryStick stick, int position) {
        new AlertDialog.Builder(context)
                .setTitle("מחיקת פריט")
                .setMessage("האם אתה בטוח שברצונך למחוק את " + stick.getManufacturer() + " מהמלאי?")
                .setPositiveButton("מחק", (dialog, which) -> {
                    refInventory.document(stick.getKeyId()).delete()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(context, "נמחק בהצלחה", Toast.LENGTH_SHORT).show();
                                // הרשימה תתעדכן אוטומטית אם יש SnapshotListener ב-Fragment הראשי
                            });
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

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