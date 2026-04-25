package com.example.memorystorage.Network;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * @author		Albert Levy albert.school2015@gmail.com
 * @version     2.1
 * @since		9/3/2024
 * <p>
 * Utility class for managing Firebase Realtime Database and Authentication references.
 *
 * <p>This class provides static references to Firebase services such as {@link FirebaseAuth}
 * and {@link FirebaseDatabase}. It also offers helper methods to initialize database
 * references specific to the currently authenticated user.
 *
 * <p>Usage example:
 * <pre>
 * {@code
 * // After user authentication:
 * FirebaseUser currentUser = FBRef.refAuth.getCurrentUser();
 * if (currentUser != null) {
 *     FBRef.getUser(currentUser);
 *     // Now you can use FBRef.refTasks, FBRef.refDoneTasks, etc.
 *     FBRef.refTasks.child("newTask").setValue("Task details");
 * }
 * }
 * </pre>
 */
public class FBRef {
    /**
     * Static reference to the Firebase Authentication service.
     * Used for user authentication operations like sign-in, sign-up, and sign-out.
     */
    public static FirebaseAuth refAuth=FirebaseAuth.getInstance();

    /**
     * Static reference to the Firebase Realtime Database service.
     * Used as the entry point for accessing the database.
     */
    public static FirebaseDatabase RTDB = FirebaseDatabase.getInstance();
    /**
     * Static reference to the "Users" node in the Firebase Realtime Database.
     * This node can be used to store general user information.
     */
    public static DatabaseReference refRoot=RTDB.getReference("MemSticks");
    public static DatabaseReference refUsers=refRoot.child("Users");

    public static FirebaseFirestore FSDB = FirebaseFirestore.getInstance();
    // Default path
    public static CollectionReference refInventory = FSDB.collection("inventory");

    public static void getUser(FirebaseUser user) {
        if (user != null) {
            String uid = user.getUid();
            refInventory = FSDB.collection("users").document(uid).collection("inventory");
        }
    }

}
