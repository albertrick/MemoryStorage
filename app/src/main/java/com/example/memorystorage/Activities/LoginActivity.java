package com.example.memorystorage.Activities;

import static com.example.memorystorage.Network.FBRef.getUser;
import static com.example.memorystorage.Network.FBRef.refAuth;
import static com.example.memorystorage.Network.FBRef.refUsers;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.memorystorage.Models.User;
import com.example.memorystorage.R;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

/**
 * Activity for handling user login and registration, including Google Sign-In.
 * This class manages the authentication flow with Firebase, persistent login state via
 * SharedPreferences, and switching between login and registration UI states.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public class LoginActivity extends AppCompatActivity {

    private TextView tVtitle, tVregister;
    private EditText eTname, eTemail, eTpass;
    private CheckBox cBstayconnect;
    private Button btn;

    private String name, email, password, uid;
    private User userdb;
    private Boolean stayConnect, registered;
    private SharedPreferences settings;
    private GoogleSignInClient mGoogleSignInClient;

    private static final int REQUEST_CODE_SIGN_IN = 100;
    private static final String TAG = "LoginActivity";

    /**
     * Initializes the activity, sets up the UI, and configures Google Sign-In options.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the data it most recently supplied.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        settings = getSharedPreferences("PREFS_NAME", MODE_PRIVATE);
        initViews();

//        // Google Sign-In Configuration
//        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
//                .requestIdToken(getString(R.string.default_web_client_id)) // Requires google-services.json
//                .requestEmail()
//                .build();
//        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        stayConnect = false;
        registered = true;
        regoption();
    }

    /**
     * Finds and initializes all UI components from the layout.
     */
    private void initViews() {
        tVtitle = findViewById(R.id.tVtitle);
        eTname = findViewById(R.id.eTname);
        eTemail = findViewById(R.id.eTemail);
        eTpass = findViewById(R.id.eTpass);
        cBstayconnect = findViewById(R.id.cBstayconnect);
        tVregister = findViewById(R.id.tVregister);
        btn = findViewById(R.id.btn);
    }

    /**
     * Checks if a user is already authenticated and if the "stay connected" option was selected.
     * If so, redirects the user to the MainActivity.
     */
    @Override
    protected void onStart() {
        super.onStart();
        Boolean isChecked = settings.getBoolean("stayConnect", false);
        if (refAuth.getCurrentUser() != null && isChecked) {
            Log.i(TAG, "User already logged in");
            stayConnect = true;
            Intent si = new Intent(LoginActivity.this, MainActivity.class);
            si.putExtra("isNewUser", false);
            startActivity(si);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        getUser(refAuth.getCurrentUser());
        if (stayConnect) finish();
    }

    /**
     * Triggered by the Google Sign-In button in XML (onClick="signInWithGoogle").
     */
    public void signInWithGoogle(View view) {
        Log.i(TAG, "Request to sign in with google");
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, REQUEST_CODE_SIGN_IN);
    }

    /**
     * Configures the UI to display registration options and sets up clickable spans
     * for switching to the registration view.
     */
    private void regoption() {
        SpannableString ss = new SpannableString("Don't have an account?\n Register here!");
        ClickableSpan span = new ClickableSpan() {
            @Override
            public void onClick(View textView) {
                tVtitle.setText("Register");
                eTname.setVisibility(View.VISIBLE);
                btn.setText("Register");
                registered = false;
                logoption();
            }
        };
        ss.setSpan(span, 24, 38, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tVregister.setText(ss);
        tVregister.setMovementMethod(LinkMovementMethod.getInstance());
    }

    /**
     * Configures the UI to display login options and sets up clickable spans
     * for switching to the login view.
     */
    private void logoption() {
        SpannableString ss = new SpannableString("Already have an account?\n Login here!");
        ClickableSpan span = new ClickableSpan() {
            @Override
            public void onClick(View textView) {
                tVtitle.setText("Login");
                eTname.setVisibility(View.INVISIBLE);
                btn.setText("Login");
                registered = true;
                regoption();
            }
        };
        ss.setSpan(span, 26, 37, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tVregister.setText(ss);
        tVregister.setMovementMethod(LinkMovementMethod.getInstance());
    }

    /**
     * Handles the login or registration process based on the current state of the {@code registered} flag.
     * Validates input fields and communicates with Firebase Authentication.
     *
     * @param view The view that triggered this method (usually the login/register button).
     */
    public void logorreg(View view) {
        if (registered) {
            Log.i(TAG, "Request to sign in with email & password");
            email = eTemail.getText().toString();
            password = eTpass.getText().toString();

            final ProgressDialog pd = ProgressDialog.show(this, "Login", "Connecting...", true);
            refAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            pd.dismiss();
                            handleAuthResult(task, false);
                        }
                    });
        } else {
            Log.i(TAG, "Request to register in with email & password");
            name = eTname.getText().toString();
            email = eTemail.getText().toString();
            password = eTpass.getText().toString();

            final ProgressDialog pd = ProgressDialog.show(this, "Register", "Registering...", true);
            refAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            pd.dismiss();
                            if (task.isSuccessful()) {
                                FirebaseUser user = refAuth.getCurrentUser();
                                uid = user.getUid();
                                Log.i(TAG, "Register success, Uid = "+uid);
                                userdb = new User(uid, name);
                                refUsers.child(uid).setValue(userdb);
                                Toast.makeText(LoginActivity.this, "Successful registration", Toast.LENGTH_LONG).show();
                                handleAuthResult(task, false);
                            } else {
                                if (task.getException() instanceof FirebaseAuthUserCollisionException)
                                    Toast.makeText(LoginActivity.this, "User with e-mail already exist!", Toast.LENGTH_SHORT).show();
                                else
                                    Toast.makeText(LoginActivity.this, "User create failed.", Toast.LENGTH_LONG).show();
                            }
                        }
                    });
        }
    }

    /**
     * Shared logic to handle successful authentication (Email or Google).
     */
    private void handleAuthResult(Task<AuthResult> task, boolean isGoogleNewUser) {
        if (task.isSuccessful()) {
            FirebaseUser user = refAuth.getCurrentUser();
            if (isGoogleNewUser) {
                // If it's a first time Google login, save user to DB
                uid = user.getUid();
                userdb = new User(uid, user.getDisplayName());
                refUsers.child(uid).setValue(userdb);
            }
            settings = getSharedPreferences("PREFS_NAME", MODE_PRIVATE);
            savePrefsAndMove();
        } else {
            Toast.makeText(LoginActivity.this, "Authentication failed.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Saves the user's connection preferences to SharedPreferences and navigates to the MainActivity.
     */
    private void savePrefsAndMove() {
        SharedPreferences.Editor editor = settings.edit();
        editor.putBoolean("stayConnect", cBstayconnect.isChecked());
        editor.commit();
        Intent si = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(si);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Handle Google Sign-In Result
        if (requestCode == REQUEST_CODE_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account);
            } catch (ApiException e) {
                Log.w(TAG, "Google sign in failed", e);
                Toast.makeText(this, "Google Sign-In failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Authenticates a user with Firebase using a Google account credential.
     *
     * @param acct The GoogleSignInAccount containing the ID token for authentication.
     */
    private void firebaseAuthWithGoogle(GoogleSignInAccount acct) {
        AuthCredential credential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
        final ProgressDialog pd = ProgressDialog.show(this, "Google Login", "Authenticating...", true);
        refAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        pd.dismiss();
                        boolean isNew = task.isSuccessful() && task.getResult().getAdditionalUserInfo().isNewUser();
                        handleAuthResult(task, isNew);
                    }
                });
    }
}