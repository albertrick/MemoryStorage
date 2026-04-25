package com.example.memorystorage.Activities;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import com.example.memorystorage.Fragments.AddNewFragment;
import com.example.memorystorage.Fragments.MainFragment;
import com.example.memorystorage.Fragments.StatsFragment;
import com.example.memorystorage.Models.MasterActivity;
import com.example.memorystorage.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends MasterActivity {
    private BottomNavigationView bottomNav;
    private Bundle sIS;
    private final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sIS = savedInstanceState;
        bottomNav = findViewById(R.id.bottom_navigation);

        // הגדרת מאזין ללחיצות בתפריט
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            // בדיקה איזה כפתור נלחץ
            if (id == R.id.nav_main) {
                selectedFragment = new MainFragment();
            } else if (id == R.id.nav_add_stick) {
                selectedFragment = new AddNewFragment();
            } else if (id == R.id.nav_stat) {
                selectedFragment = new StatsFragment();
            }

            // החלפת הפרגמנט בפועל
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });
        // הצגת פרגמנט ברירת מחדל בכניסה לאפליקציה
        if (sIS == null) {
            bottomNav.setSelectedItemId(R.id.nav_main);
        }

    }

    @Override
    protected void onStart() {
        super.onStart();
    }
}
