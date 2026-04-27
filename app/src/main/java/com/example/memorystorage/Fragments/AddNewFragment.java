package com.example.memorystorage.Fragments;

import static com.example.memorystorage.Network.FBRef.refAuth;
import static com.example.memorystorage.Network.FBRef.refInventory;
import static com.example.memorystorage.Network.Prompts.PHOTOS_PROMPT;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.memorystorage.Activities.MainActivity;
import com.example.memorystorage.Enums.FormFactor;
import com.example.memorystorage.Enums.MemoryCapacity;
import com.example.memorystorage.Enums.MemoryGeneration;
import com.example.memorystorage.Enums.MemorySpeed;
import com.example.memorystorage.Models.MemoryStick;
import com.example.memorystorage.Network.FBRef;
import com.example.memorystorage.Network.GeminiCallback;
import com.example.memorystorage.Network.GeminiManager;
import com.example.memorystorage.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Fragment class for adding new memory sticks to the inventory or editing existing ones.
 * This fragment provides an interface for capturing photos, utilizing Gemini AI for automatic
 * data extraction, and manual entry of memory stick specifications.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public class AddNewFragment extends Fragment {

    // UI components
    private TextView addTVTitle;
    private ImageView addIVFront, addIVBack;
    private Button addBtnTakePhoto, addBtnPrompt, addBtnEnterData;
    private Spinner addSpFormFactor, addSpCapacity, addSpGeneration, addSpSpeed;
    private EditText addETManufacturer, addETSerialNumber;

    // Global variables for selections - all using Enum types
    private FormFactor selectedFormFactor;
    private MemoryCapacity selectedCapacity;
    private MemoryGeneration selectedGeneration;
    private MemorySpeed selectedSpeed;
    private String keyID, manufacturer, serial, extraInfo;

    private final String TAG = "addNewFragment";
    private static final int REQUEST_CAMERA_PERMISSION = 101;
    private static final int REQUEST_READ_EXTERNAL_STORAGE_PERMISSION = 102;
    private static final int REQUEST_FULL_IMAGE_CAPTURE = 202;

    private String imagePath;
    private GeminiManager geminiManager;
    private int photosCount;
    private ArrayList<Bitmap> photos;
    private MemoryStick editStick;
    private boolean isEditMode = false;

    public AddNewFragment() {}

    /**
     * Initializes the fragment's UI and requests necessary permissions.
     *
     * @param inflater The LayoutInflater object that can be used to inflate any views in the fragment.
     * @param container If non-null, this is the parent view that the fragment's UI should be attached to.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     * @return The View for the fragment's UI, or null.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        if (ContextCompat.checkSelfPermission(getContext(), android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{android.Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        }
        if (ContextCompat.checkSelfPermission(getContext(), android.Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_READ_EXTERNAL_STORAGE_PERMISSION);
        }
        return inflater.inflate(R.layout.fragment_add_new, container, false);
    }

    /**
     * onRequestPermissionsResult method
     * <p> Method triggered by other activities returning result of permissions request
     * </p>
     *
     * @param requestCode the request code triggered the activity
     * @param permissions the array of permissions granted
     * @param grantResults the array of permissions granted
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (!(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                Toast.makeText(getContext(), "Camera permission denied", Toast.LENGTH_LONG).show();
            }
        }
        if (requestCode == REQUEST_READ_EXTERNAL_STORAGE_PERMISSION) {
            if (!(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                Toast.makeText(getContext(), "External storage permission denied", Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Called immediately after {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)} has returned.
     * Initializes views, setup spinners, and handles potential edit mode from arguments.
     *
     * @param view The View returned by {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)}.
     * @param savedInstanceState If non-null, this fragment is being re-constructed from a previous saved state.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupAllSpinners();

        geminiManager = GeminiManager.getInstance();
        photos = new ArrayList<>();
        photosCount = 0;
        if (getArguments() != null && getArguments().containsKey("edit_stick")) {
            editStick = (MemoryStick) getArguments().getSerializable("edit_stick");
            isEditMode = true;
            addTVTitle.setText("Edit Memory Stick"); // שינוי כותרת המסך
            addBtnEnterData.setText("Update stick in inventory"); // שינוי טקסט הלחצן
            fillFieldsFromMemoryStick(editStick);
        }
        addBtnTakePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (photosCount < 2) {
                    addPhoto(getView());
                } else {
                    AlertDialog.Builder adb = new AlertDialog.Builder(getContext());
                    adb.setTitle("Delete photos !");
                    adb.setMessage("Are you sure you want to delete all the photos?");
                    adb.setPositiveButton("Confirm", (dialog, which) -> {
                            photosCount = 0;
                            photos.clear();
                            addIVFront.setImageResource(0);
                            addIVBack.setImageResource(0);
                            addBtnTakePhoto.setText("Take front (1)");
                    });
                    adb.setNegativeButton("Cancel", null);
                    adb.show();
                }
            }
        });
        addBtnPrompt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (photosCount != 0) {
                    photosPrompt(getView());
                } else {
                    Toast.makeText(getContext(), "Please take at least one photo first", Toast.LENGTH_LONG).show();
                }
            }
        });
        addBtnEnterData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                logToInv(view);
            }
        });
    }

    /**
     * Checks if the fragment should enter edit mode whenever it resumes.
     * Necessary because ViewPager2 might not destroy fragments between transitions.
     */
    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof MainActivity) {
            MemoryStick stick = ((MainActivity) getActivity()).getStickToEdit();
            if (stick != null) {
                enterEditMode(stick);
            }
        }
    }

    /**
     * Transitions the screen to edit mode and populates fields with stick data.
     *
     * @param stick The {@link MemoryStick} to edit.
     */
    private void enterEditMode(MemoryStick stick) {
        this.editStick = stick;
        this.isEditMode = true;
        addTVTitle.setText("Edit Memory Stick");
        addBtnEnterData.setText("Update stick in inventory");
        fillFieldsFromMemoryStick(stick);
    }

    /**
     * Binds UI components from the layout to the class members.
     *
     * @param view The root view containing the layout elements.
     */
    private void initViews(View view) {
        addTVTitle = view.findViewById(R.id.addTVTitle);

        addIVFront = view.findViewById(R.id.addIVFront);
        addIVBack = view.findViewById(R.id.addIVBack);

        addBtnTakePhoto = view.findViewById(R.id.addBtnTakePhoto);
        addBtnPrompt = view.findViewById(R.id.addBtnPrompt);

        addSpFormFactor = view.findViewById(R.id.addSpFormFactor);
        addSpCapacity = view.findViewById(R.id.addSpCapacity);
        addSpGeneration = view.findViewById(R.id.addSpGeneration);
        addSpSpeed = view.findViewById(R.id.addSpSpeed);

        addETManufacturer = view.findViewById(R.id.addETManufacturer);
        addETSerialNumber = view.findViewById(R.id.addETSerialNumber);

        addBtnEnterData = view.findViewById(R.id.addBtnEnterData);
    }

    /**
     * Configures all Spinners in the fragment with their respective Enum values.
     */
    private void setupAllSpinners() {
        setupSpinner(addSpFormFactor, getEnumNamesWithPrompt(FormFactor.values()), "FormFactor");
        setupSpinner(addSpCapacity, getEnumNamesWithPrompt(MemoryCapacity.values()), "Capacity");
        setupSpinner(addSpGeneration, getEnumNamesWithPrompt(MemoryGeneration.values()), "Generation");
        setupSpinner(addSpSpeed, getEnumNamesWithPrompt(MemorySpeed.values()), "Speed");
    }

    /**
     * Configures a specific Spinner with data and handles item selection.
     *
     * @param spinner The Spinner to configure.
     * @param data The list of strings to populate the Spinner.
     * @param type The type of data being selected (e.g., "FormFactor", "Capacity").
     */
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
     * Helper function to convert an Enum array to a list of strings with a "Choose:" prompt.
     * Uses Enum names for mapping while the Spinner displays the toString() value.
     *
     * @param enumValues The array of Enum constants.
     * @return A list of strings containing the prompt and Enum names.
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

    /**
     * Helper function to get friendly display text for the Spinner based on Enum toString().
     *
     * @param type     The type of Enum (FormFactor, Capacity, Generation, Speed).
     * @param enumName The technical name of the Enum constant.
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
     * Updates the corresponding global selection variable based on the Spinner selection.
     *
     * @param type The type of data to update.
     * @param value The selected Enum name as a string.
     */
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

    /**
     * Prepares the screen for edit mode by filling fields with existing data,
     * updating the key ID, and changing button/title text.
     *
     * @param stick The {@link MemoryStick} object to be edited.
     */
    private void fillFieldsFromMemoryStick(MemoryStick stick) {
        if (stick == null) return;

        addETManufacturer.setText(stick.getManufacturer());
        addETSerialNumber.setText(stick.getSerialNumber());
        keyID = stick.getKeyId(); // שמירת ה-ID המקורי לעדכון
        addSpFormFactor.setSelection(stick.getFormFactor().ordinal() + 1);
        addSpCapacity.setSelection(stick.getCapacity().ordinal() + 1);
        addSpGeneration.setSelection(stick.getGeneration().ordinal() + 1);
        if (stick.getSpeed() != null) {
            addSpSpeed.setSelection(stick.getSpeed().ordinal() + 1);
        }
    }

    /**
     * This method is called when the user clicks the "Add Photo" button.
     * It opens the camera to take a photo and saves it to a temporary file.
     *
     * @param view The view that was clicked.
     */
    public void addPhoto(View view) {
        String filename = "tempfile";
        File storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        try {
            File imgFile = File.createTempFile(filename,".jpg",storageDir);
            imagePath = imgFile.getAbsolutePath();
            Uri imageUri = FileProvider.getUriForFile(getContext(),"com.example.memorystorage.fileprovider",imgFile);
            Intent takePicIntent = new Intent();
            takePicIntent.setAction(MediaStore.ACTION_IMAGE_CAPTURE);
            takePicIntent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,imageUri);
            if (takePicIntent.resolveActivity(requireContext().getPackageManager()) != null) {
                startActivityForResult(takePicIntent, REQUEST_FULL_IMAGE_CAPTURE);
            }
        } catch (IOException e) {
            Toast.makeText(getContext(),"Failed to create temporary file",Toast.LENGTH_LONG);
            Log.e(TAG, "addPhoto/ Error: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * Add selected image file to image list
     * <p>
     *
     * @param requestCode   The call sign of the intent that requested the result
     * @param resultCode    A code that symbols the status of the result of the activity
     * @param data_back     The data returned
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data_back) {
        super.onActivityResult(requestCode, resultCode, data_back);
        if ((resultCode == Activity.RESULT_OK)
                && (requestCode == REQUEST_FULL_IMAGE_CAPTURE)) {
            Bitmap imageBitmap = BitmapFactory.decodeFile(imagePath);
            if (imageBitmap != null) {
                photosCount++;
                photos.add(imageBitmap);
                if (photosCount == 1) {
                    addIVFront.setImageBitmap(imageBitmap);
                    addBtnTakePhoto.setText("Take back (2)");
                } else {
                    addIVBack.setImageBitmap(imageBitmap);
                    addBtnTakePhoto.setText("Reset photos!");
                }
                Toast.makeText(getContext(), "Saved image.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(getContext(), "Error saving image.", Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Prompting the image list to Gemini
     * <p>
     *
     * @param view The view that was clicked.
     */
    public void photosPrompt(View view) {
        ProgressDialog pD = new ProgressDialog(getContext());
        pD.setTitle("Sent Prompt");
        pD.setMessage("Waiting for response...");
        pD.setCancelable(false);
        pD.show();
        String prompt = PHOTOS_PROMPT;
        geminiManager.sendTextWithPhotosPrompt(prompt, photos,
                new GeminiCallback() {
                    @Override
                    public void onSuccess(String result) {
                        if (getActivity() == null) return;
                        getActivity().runOnUiThread(() -> {
                            pD.dismiss();
                            MemoryStick newStick = parseJsonToStick(result);
                            if (newStick != null) {
                                fillFieldsFromMemoryStick(newStick);
                            } else {
                                Toast.makeText(getContext(), "AI result could not be parsed", Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                    @Override
                    public void onFailure(Throwable error) {
                        if (getActivity() == null) return;
                        getActivity().runOnUiThread(() -> {
                            pD.dismiss();
                            AlertDialog.Builder adb = new AlertDialog.Builder(getContext());
                            adb.setTitle("Error in AI decoding");
                            adb.setMessage("" + error.getMessage());
                            adb.setPositiveButton("OK", null);
                            adb.show();
                        });

                        Log.e(TAG, "Error: " + error.getMessage());
                    }
                });
//        MemoryStick newStick = new MemoryStick(FormFactor.SO_DIMM,MemoryCapacity.GB_4,MemoryGeneration.DDR3,MemorySpeed.MHZ_1333,"RAMAXEL","RMT3020EE68E9F-1333","Detected from sticker on the RAM module");
//        fillFieldsFromMemoryStick(newStick);
    }

    /**
     * Parses a JSON string returned from the AI and converts it into a MemoryStick object.
     * Extracts fields for form factor, capacity, generation, speed, manufacturer, and serial number.
     *
     * @param result The raw JSON string from Gemini AI.
     * @return A {@link MemoryStick} object populated with extracted data, or null if parsing fails.
     */
    private MemoryStick parseJsonToStick(String result) {
        try {
            // ניקוי המחרוזת מתגיות Markdown של קוד (כמו ```json ... ```)
            // אנו מחפשים את המיקום של הסוגריים המסולסלים הראשונים והאחרונים
            int start = result.indexOf("{");
            int end = result.lastIndexOf("}");

            if (start != -1 && end != -1 && start < end) {
                result = result.substring(start, end + 1);
            }
            Log.i(TAG, result);
            JSONObject json = new JSONObject(result);

            // חילוץ נתוני ה-Enum לפי שמות הקבועים
            FormFactor ff = FormFactor.valueOf(json.getString("formFactor"));
            MemoryCapacity cap = MemoryCapacity.valueOf(json.getString("capacity"));
            MemoryGeneration gen = MemoryGeneration.valueOf(json.getString("generation"));
            MemorySpeed spd = MemorySpeed.valueOf(json.getString("speed"));

            // נתונים טקסטואליים
            String manufacturer = json.optString("manufacturer", "Unknown");
            String serialNumber = json.optString("serialNumber", "N/A");
            String extra = json.optString("extra_info", "AI Detection");

            return new MemoryStick(ff, cap, gen, spd, manufacturer, serialNumber, extra);

        } catch (JSONException | IllegalArgumentException e) {
            Log.e(TAG, "parseJsonToStick Error: " + e.getMessage());
            return null;
        }
    }


    /**
     * Handles the logic for logging a new memory stick or updating an existing one in the inventory.
     * Validates input and shows a confirmation dialog before proceeding with Firebase operations.
     *
     * @param view The view that was clicked to trigger the log operation.
     */
    public void logToInv(View view) {
        if (selectedFormFactor == null || selectedCapacity == null ||
                selectedGeneration == null || selectedSpeed == null) {
            Toast.makeText(getContext(), "Please complete all selections!", Toast.LENGTH_LONG).show();
            return;
        }

        manufacturer = addETManufacturer.getText().toString();
        serial = addETSerialNumber.getText().toString();

        AlertDialog.Builder adb = new AlertDialog.Builder(getContext());

        if (isEditMode) {
            // מקטע קוד עבור עדכון רכיב קיים
            adb.setTitle("Update Entry");
            adb.setMessage("Are you sure you want to update this stick's info?\n" +
                    selectedFormFactor + ", " + selectedGeneration + ", " + selectedCapacity);

            adb.setPositiveButton("Confirm", (dialog, which) -> {
                extraInfo = (extraInfo == null || extraInfo.isEmpty()) ? "Updated by user" : extraInfo;
                MemoryStick stick = new MemoryStick(selectedFormFactor, selectedCapacity,
                        selectedGeneration, selectedSpeed, manufacturer, serial, extraInfo);

                stick.setKeyId(keyID);
                refInventory.document(keyID).set(stick).addOnSuccessListener(unused -> {
                    Toast.makeText(getContext(), "Updated successfully!", Toast.LENGTH_LONG).show();
                    getParentFragmentManager().popBackStack(); // חזרה למסך המלאי
                }).addOnFailureListener(e -> Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            });
        } else {
            // מקטע קוד עבור הכנסת רכיב חדש
            adb.setTitle("Add Entry");
            adb.setMessage("Are you sure you want to log this stick?\n" +
                    selectedFormFactor + ", " + selectedGeneration + ", " + selectedCapacity);

            adb.setPositiveButton("Confirm", (dialog, which) -> {
                extraInfo = (extraInfo == null || extraInfo.isEmpty()) ? "Typed by user" : extraInfo;
                MemoryStick stick = new MemoryStick(selectedFormFactor, selectedCapacity,
                        selectedGeneration, selectedSpeed, manufacturer, serial, extraInfo);

                DocumentReference docRef = refInventory.document();
                String newID = docRef.getId();
                stick.setKeyId(newID);

                docRef.set(stick).addOnSuccessListener(unused -> {
                    Toast.makeText(getContext(), "Logged successfully!", Toast.LENGTH_LONG).show();
                    resetFields();
                }).addOnFailureListener(e -> Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            });
        }

        adb.setNegativeButton("Cancel", null);
        adb.show();
    }

    /**
     * Resets all input fields and selections in the fragment to their default values.
     */
    private void resetFields() {
        addSpFormFactor.setSelection(0);
        addSpCapacity.setSelection(0);
        addSpGeneration.setSelection(0);
        addSpSpeed.setSelection(0);
        addETManufacturer.setText("");
        addETSerialNumber.setText("");
        extraInfo = "";
        photosCount = 0;
        photos.clear();
        addBtnTakePhoto.setText("Take front (1)");
        addIVFront.setImageResource(0);
        addIVBack.setImageResource(0);
    }
}