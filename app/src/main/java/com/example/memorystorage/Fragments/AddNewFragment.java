package com.example.memorystorage.Fragments;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.memorystorage.Enums.FormFactor;
import com.example.memorystorage.Enums.MemoryCapacity;
import com.example.memorystorage.Enums.MemoryGeneration;
import com.example.memorystorage.Enums.MemorySpeed;
import com.example.memorystorage.Models.MemoryStick;
import com.example.memorystorage.Network.FBRef;
import com.example.memorystorage.R;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * create an instance of this fragment.
 */
public class AddNewFragment extends Fragment {

    // רכיבי ממשק המשתמש
    private Spinner spFormFactor, spCapacity, spGeneration, spSpeed;
    private EditText eTManufacturer, eTSerialNumber;
    private Button btnTakePhoto, btnEnterData;
    private ImageView iVFront, iVBack;

    // משתנים גלובליים לשמירת הבחירות - כעת כולם מטיפוס Enum
    private FormFactor selectedFormFactor;
    private MemoryCapacity selectedCapacity;
    private MemoryGeneration selectedGeneration;
    private MemorySpeed selectedSpeed;
    private String manufacturer, serial, extraInfo;


    public AddNewFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_new, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupAllSpinners();
    }

    private void initViews(View view) {
        spFormFactor = view.findViewById(R.id.spFormFactor);
        spCapacity = view.findViewById(R.id.spCapacity);
        spGeneration = view.findViewById(R.id.spGeneration);
        spSpeed = view.findViewById(R.id.spSpeed);

        eTManufacturer = view.findViewById(R.id.eTManufacturer);
        eTSerialNumber = view.findViewById(R.id.eTSerialNumber);

        btnTakePhoto = view.findViewById(R.id.btnTakePhoto);

        iVFront = view.findViewById(R.id.iVFront);
        iVBack = view.findViewById(R.id.iVBack);
    }

    private void setupAllSpinners() {
        setupSpinner(spFormFactor, getEnumNamesWithPrompt(FormFactor.values()), "FormFactor");
        setupSpinner(spCapacity, getEnumNamesWithPrompt(MemoryCapacity.values()), "Capacity");
        setupSpinner(spGeneration, getEnumNamesWithPrompt(MemoryGeneration.values()), "Generation");
        setupSpinner(spSpeed, getEnumNamesWithPrompt(MemorySpeed.values()), "Speed");
    }

    /**
     * פונקציית עזר להמרת Enum לרשימת מחרוזות עם כותרת "Choose:"
     * משתמשת בשמות ה-Enum (name) לצורך ה-mapping ב-switch, אך ה-Spinner יציג את ה-toString().
     */
    private List<String> getEnumNamesWithPrompt(Object[] enumValues) {
        List<String> list = new ArrayList<>();
        list.add("Choose:");
        for (Object value : enumValues) {
            // שים לב: אנו מוסיפים את שם ה-Enum (הקבוע) כדי שנוכל להשתמש ב-valueOf מאוחר יותר
            list.add(((Enum<?>) value).name());
        }
        return list;
    }

    private void setupSpinner(Spinner spinner, List<String> data, String type) {
        // יצירת Adapter מותאם שמציג את ה-toString() היפה של ה-Enum במקום את השם הטכני
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(requireContext(),
                android.R.layout.simple_spinner_item, data) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                if (position > 0) {
                    ((android.widget.TextView) v).setText(getDisplayText(type, data.get(position)));
                }
                return v;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View v = super.getDropDownView(position, convertView, parent);
                if (position > 0) {
                    ((android.widget.TextView) v).setText(getDisplayText(type, data.get(position)));
                }
                return v;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    updateGlobalVariable(type, null);
                } else {
                    updateGlobalVariable(type, data.get(position));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    /**
     * פונקציית עזר להצגת טקסט ידידותי בספינר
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

    private void updateGlobalVariable(String type, String value) {
        try {
            switch (type) {
                case "FormFactor":
                    selectedFormFactor = (value == null) ? null : FormFactor.valueOf(value);
                    break;
                case "Capacity":
                    selectedCapacity = (value == null) ? null : MemoryCapacity.valueOf(value);
                    break;
                case "Generation":
                    selectedGeneration = (value == null) ? null : MemoryGeneration.valueOf(value);
                    break;
                case "Speed":
                    selectedSpeed = (value == null) ? null : MemorySpeed.valueOf(value);
                    break;
            }
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        }
    }

    public void takePhoto(View view) {
        Toast.makeText(getContext(), "Opening Camera...", Toast.LENGTH_SHORT).show();
    }

    public void logToInv(View view) {
        if (selectedFormFactor == null || selectedCapacity == null ||
                selectedGeneration == null || selectedSpeed == null) {
            Toast.makeText(getContext(), "Please complete all selections!", Toast.LENGTH_LONG).show();
            return;
        } else {
            manufacturer = eTManufacturer.getText().toString();
            serial = eTSerialNumber.getText().toString();
            if (extraInfo == null || extraInfo.isEmpty()) {
                extraInfo = "Typed by the user";
            }

            MemoryStick stick = new MemoryStick(selectedCapacity, selectedGeneration, selectedFormFactor,
                    selectedSpeed.ordinal(), manufacturer, serial, extraInfo);
            FBRef.refInventory.add(stick);

            Toast.makeText(getContext(), "Stick logged: " + selectedGeneration + ", " +
                    selectedCapacity + " at " + selectedSpeed, Toast.LENGTH_SHORT).show();
        }
    }
}