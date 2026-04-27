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
import android.widget.TextView;
import android.widget.Toast;

import com.example.memorystorage.Adapters.MemoryStickAdapter;
import com.example.memorystorage.Enums.FormFactor;
import com.example.memorystorage.Enums.MemoryCapacity;
import com.example.memorystorage.Enums.MemoryGeneration;
import com.example.memorystorage.Enums.MemorySpeed;
import com.example.memorystorage.Models.MemoryStick;
import com.example.memorystorage.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment class for displaying statistics and advanced filtering of the memory inventory.
 * This fragment allows users to filter the inventory by multiple criteria (form factor, capacity,
 * generation, and speed) and see the total count of matches in real-time.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public class StatsFragment extends Fragment {

    // UI components - Variable names match the IDs in the XML layout
    private Spinner statSpFormFactor, statSpCapacity, statSpGeneration, statSpSpeed;
    private TextView statTVTotal;
    private RecyclerView statRVInventory;
    private MemoryStickAdapter adapter;

    private ArrayList<MemoryStick> allSticks = new ArrayList<>();
    private ArrayList<MemoryStick> filteredSticks = new ArrayList<>();

    // Current selection variables (null represents "All")
    private FormFactor filterFF = null;
    private MemoryCapacity filterCap = null;
    private MemoryGeneration filterGen = null;
    private MemorySpeed filterSpd = null;

    public StatsFragment() {}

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
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    /**
     * Called immediately after {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)} has returned.
     * Initializes views, setup the RecyclerView, configures all spinners, and loads data from Firestore.
     *
     * @param view The View returned by {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)}.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupRecyclerView();
        setupAllSpinners();
        loadDataFromFirestore();
    }

    /**
     * Binds UI components from the layout to the class members using their XML IDs.
     *
     * @param view  The root view containing the layout elements.
     */
    private void initViews(View view) {
        statSpFormFactor = view.findViewById(R.id.statSpFormFactor);
        statSpCapacity = view.findViewById(R.id.statSpCapacity);
        statSpGeneration = view.findViewById(R.id.statSpGeneration);
        statSpSpeed = view.findViewById(R.id.statSpSpeed);
        statTVTotal = view.findViewById(R.id.statTVTotal);
        statRVInventory = view.findViewById(R.id.statRVInventory);
    }

    /**
     * Initializes the RecyclerView with a custom adapter and layout manager.
     */
    private void setupRecyclerView() {
        adapter = new MemoryStickAdapter(requireContext(), filteredSticks);
        statRVInventory.setLayoutManager(new LinearLayoutManager(requireContext()));
        statRVInventory.setAdapter(adapter);
    }

    /**
     * Configures all Spinners in the fragment with their respective Enum values.
     */
    private void setupAllSpinners() {
        setupSingleSpinner(statSpFormFactor, FormFactor.values(), "FormFactor");
        setupSingleSpinner(statSpCapacity, MemoryCapacity.values(), "Capacity");
        setupSingleSpinner(statSpGeneration, MemoryGeneration.values(), "Generation");
        setupSingleSpinner(statSpSpeed, MemorySpeed.values(), "Speed");
    }

    /**
     * Configures a specific Spinner with data, including an "All" option at the top.
     * Handles item selection to update filters and refresh the displayed list.
     *
     * @param spinner       The Spinner to configure.
     * @param enumValues    The array of Enum constants to populate the Spinner.
     * @param type          The type of data being filtered (e.g., "FormFactor", "Capacity").
     */
    private void setupSingleSpinner(Spinner spinner, Object[] enumValues, String type) {
        List<String> list = new ArrayList<>();
        list.add("All");
        for (Object val : enumValues) {
            list.add(((Enum<?>) val).name());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(requireContext(),
                android.R.layout.simple_spinner_item, list) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                if (position > 0) {
                    ((TextView) v).setText(getDisplayText(type, list.get(position)));
                }
                return v;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View v = super.getDropDownView(position, convertView, parent);
                if (position > 0) {
                    ((TextView) v).setText(getDisplayText(type, list.get(position)));
                }
                return v;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = (position == 0) ? null : list.get(position);
                updateFilterVariable(type, selected);
                filterData();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    /**
     * Helper function to get friendly display text for the Spinner based on Enum toString().
     *
     * @param type      The type of Enum (FormFactor, Capacity, Generation, Speed).
     * @param enumName  The technical name of the Enum constant.
     * @return The user-friendly string representation.
     */
    private String getDisplayText(String type, String enumName) {
        try {
            switch (type) {
                case "FormFactor": return FormFactor.valueOf(enumName).toString();
                case "Capacity": return MemoryCapacity.valueOf(enumName).toString();
                case "Generation": return MemoryGeneration.valueOf(enumName).toString();
                case "Speed": return MemorySpeed.valueOf(enumName).toString();
                default: return enumName;
            }
        } catch (Exception e) { return enumName; }
    }

    /**
     * Updates the corresponding filter variable based on the Spinner selection.
     *
     * @param type  The type of data to update (e.g., "FormFactor").
     * @param value The selected Enum name as a string, or null for "All".
     */
    private void updateFilterVariable(String type, String value) {
        try {
            switch (type) {
                case "FormFactor": filterFF = (value == null) ? null : FormFactor.valueOf(value); break;
                case "Capacity": filterCap = (value == null) ? null : MemoryCapacity.valueOf(value); break;
                case "Generation": filterGen = (value == null) ? null : MemoryGeneration.valueOf(value); break;
                case "Speed": filterSpd = (value == null) ? null : MemorySpeed.valueOf(value); break;
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    /**
     * Loads inventory data from Firestore and listens for real-time updates.
     */
    private void loadDataFromFirestore() {
        refInventory.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    return;
                }
                if (value != null) {
                    allSticks.clear();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        MemoryStick stick = doc.toObject(MemoryStick.class);
                        if (stick != null) allSticks.add(stick);
                    }
                    filterData();
                }
            }
        });
    }

    /**
     * Performs multi-criteria filtering on the full inventory list based on current selections.
     * Updates the UI to show the total results found and refreshes the adapter.
     */
    private void filterData() {
        filteredSticks.clear();
        for (MemoryStick stick : allSticks) {
            boolean matches = true;

            if (filterFF != null && stick.getFormFactor() != filterFF) matches = false;
            if (filterCap != null && stick.getCapacity() != filterCap) matches = false;
            if (filterGen != null && stick.getGeneration() != filterGen) matches = false;
            if (filterSpd != null && stick.getSpeed() != filterSpd) matches = false;

            if (matches) filteredSticks.add(stick);
        }

        statTVTotal.setText("Total found: " + filteredSticks.size());
        adapter.notifyDataSetChanged();
    }
}