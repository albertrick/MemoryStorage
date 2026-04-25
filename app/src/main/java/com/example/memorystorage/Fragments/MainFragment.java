package com.example.memorystorage.Fragments;

import static com.example.memorystorage.Network.FBRef.refInventory;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.memorystorage.Adapters.MemoryStickAdapter;
import com.example.memorystorage.Enums.FormFactor;
import com.example.memorystorage.Models.MemoryStick;
import com.example.memorystorage.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment המציג את מלאי רכיבי הזיכרון.
 * מאפשר סינון לפי סוג המארז (FormFactor) ותצוגה ב-RecyclerView.
 */
public class MainFragment extends Fragment {

    private RecyclerView rvInventory;
    private MemoryStickAdapter adapter;
    private ArrayList<MemoryStick> allSticksList;
    private ArrayList<MemoryStick> filteredList;
    private Spinner spFilterFormFactor;
    private String currentFilter = "All";

    public MainFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_main, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupSpinner();
        setupRecyclerView();
        listenToInventoryUpdates();
    }

    private void initViews(View view) {
        rvInventory = view.findViewById(R.id.mainRVInventory); // וודא שזה ה-ID ב-fragment_main.xml
        spFilterFormFactor = view.findViewById(R.id.mainSpFormFactor);
    }

    private void setupRecyclerView() {
        allSticksList = new ArrayList<>();
        filteredList = new ArrayList<>();
        adapter = new MemoryStickAdapter(requireContext(), filteredList);
        rvInventory.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvInventory.setAdapter(adapter);
    }

    private void setupSpinner() {
        List<String> options = new ArrayList<>();
        options.add("All");
        for (FormFactor factor : FormFactor.values()) {
            options.add(factor.name());
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, options);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterFormFactor.setAdapter(spinnerAdapter);

        spFilterFormFactor.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentFilter = options.get(position);
                filterList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    /**
     * האזנה לשינויים ב-Firestore בזמן אמת.
     */
    private void listenToInventoryUpdates() {
        refInventory.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Toast.makeText(getContext(), "Error loading data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    return;
                }

                if (value != null) {
                    allSticksList.clear();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        MemoryStick stick = doc.toObject(MemoryStick.class);
                        if (stick != null) {
                            allSticksList.add(stick);
                        }
                    }
                    filterList();
                }
            }
        });
    }

    /**
     * פילטור הרשימה המוצגת לפי הבחירה בספינר.
     */
    private void filterList() {
        filteredList.clear();
        if (currentFilter.equals("All")) {
            filteredList.addAll(allSticksList);
        } else {
            for (MemoryStick stick : allSticksList) {
                if (stick.getFormFactor() != null && stick.getFormFactor().name().equals(currentFilter)) {
                    filteredList.add(stick);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }
}