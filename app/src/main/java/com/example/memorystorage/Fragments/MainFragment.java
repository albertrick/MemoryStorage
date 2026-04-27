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
 * Fragment class for displaying the inventory of memory sticks.
 * This fragment allows users to view the current inventory, filter sticks by their
 * form factor, and see real-time updates from the Firebase Firestore database.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public class MainFragment extends Fragment {

    private RecyclerView rvInventory;
    private MemoryStickAdapter adapter;
    private ArrayList<MemoryStick> allSticksList;
    private ArrayList<MemoryStick> filteredList;
    private Spinner spFilterFormFactor;
    private String currentFilter = "All";

    public MainFragment() {}

    /**
     * Inflates the layout for this fragment.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container If non-null, this is the parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The View for the fragment's UI, or null.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_main, container, false);
    }

    /**
     * Called immediately after {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)} has returned.
     * Initializes views, setup the spinner for filtering, configures the RecyclerView,
     * and starts listening for database updates.
     *
     * @param view The View returned by {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)}.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupSpinner();
        setupRecyclerView();
        listenToInventoryUpdates();
    }

    /**
     * Binds UI components from the layout to the class members.
     *
     * @param view  The root view containing the layout elements.
     */
    private void initViews(View view) {
        rvInventory = view.findViewById(R.id.mainRVInventory); // Ensure this ID exists in fragment_main.xml
        spFilterFormFactor = view.findViewById(R.id.mainSpFormFactor);
    }

    /**
     * Initializes the RecyclerView with a custom adapter and layout manager.
     */
    private void setupRecyclerView() {
        allSticksList = new ArrayList<>();
        filteredList = new ArrayList<>();
        adapter = new MemoryStickAdapter(requireContext(), filteredList);
        rvInventory.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvInventory.setAdapter(adapter);
    }

    /**
     * Configures the Spinner with FormFactor enum values for filtering the inventory list.
     */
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
     * Sets up a real-time listener for Firestore inventory updates.
     * Updates the internal list and refreshes the UI whenever data changes.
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
     * Filters the inventory list based on the selected FormFactor from the spinner.
     * Updates the adapter to reflect changes in the UI.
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