package com.example.memorystorage.Network;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Utility class for managing Firebase Realtime Database, Firestore, and Authentication references.
 * This class provides centralized access to Firebase services and helper methods to 
 * initialize user-specific database paths.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public class FBRef {
    /**
     * Static reference to the Firebase Authentication service.
     */
    public static FirebaseAuth refAuth = FirebaseAuth.getInstance();

    /**
     * Static reference to the Firebase Realtime Database service.
     */
    public static FirebaseDatabase RTDB = FirebaseDatabase.getInstance();

    /**
     * Static reference to the root node for memory sticks in Realtime Database.
     */
    public static DatabaseReference refRoot = RTDB.getReference("MemSticks");

    /**
     * Static reference to the users node in Realtime Database.
     */
    public static DatabaseReference refUsers = refRoot.child("Users");

    /**
     * Static reference to the Firebase Firestore service.
     */
    public static FirebaseFirestore FSDB = FirebaseFirestore.getInstance();

    /**
     * Collection reference for the inventory. This path may be updated to be user-specific.
     */
    public static CollectionReference refInventory = FSDB.collection("inventory");

    /**
     * Updates the global inventory reference to point to a specific user's collection.
     *
     * @param user The currently authenticated {@link FirebaseUser}.
     */
    public static void getUser(FirebaseUser user) {
        if (user != null) {
            String uid = user.getUid();
            refInventory = FSDB.collection("users").document(uid).collection("inventory");
        }
    }
}
