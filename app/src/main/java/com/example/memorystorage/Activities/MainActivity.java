package com.example.memorystorage.Activities;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.memorystorage.Fragments.AddNewFragment;
import com.example.memorystorage.Fragments.MainFragment;
import com.example.memorystorage.Fragments.StatsFragment;
import com.example.memorystorage.Models.MasterActivity;
import com.example.memorystorage.Models.MemoryStick;
import com.example.memorystorage.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

/**
 * Main activity of the application that manages navigation between different fragments
 * using a ViewPager2 and a BottomNavigationView.
 * It coordinates the display of statistics, the main inventory list, and the add/edit screen.
 *
 * @author  Albert Levy albertrick1010@gmail.com
 * @version 1.3
 * @since   23/4/2026
 */
public class MainActivity extends MasterActivity {
    private ViewPager2 vP;
    private BottomNavigationView bottomNav;
    private Bundle sIS;
    private MemoryStick stickToEdit = null;

    private final String TAG = "MainActivity";

    /**
     * Initializes the activity, sets up the ViewPager2 with its adapter, and
     * configures the BottomNavigationView for navigation between fragments.
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                           this Bundle contains the data it most recently supplied.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sIS = savedInstanceState;
        bottomNav = findViewById(R.id.bottomNav);
        vP = findViewById(R.id.vP);

        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        vP.setAdapter(adapter);

        // Set the default page to the center (MainFragment)
        vP.setCurrentItem(1, false);

        // Sync: When the user swipes a page, the bottom menu is updated
        vP.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                switch (position) {
                    case 0:
                        bottomNav.setSelectedItemId(R.id.nav_stat);
                        break;
                    case 1:
                        bottomNav.setSelectedItemId(R.id.nav_main);
                        break;
                    case 2:
                        bottomNav.setSelectedItemId(R.id.nav_add_stick);
                        break;
                }
            }
        });

        // Set listener for menu clicks
        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_stat) {
                    vP.setCurrentItem(0);
                    return true;
                } else if (itemId == R.id.nav_main) {
                    vP.setCurrentItem(1);
                    return true;
                } else if (itemId == R.id.nav_add_stick) {
                    vP.setCurrentItem(2);
                    return true;
                }
                return false;
            }
        });
        // Show default fragment when entering the application
        if (sIS == null) {
            bottomNav.setSelectedItemId(R.id.nav_main);
        }

    }

    /**
     * Navigates to the edit screen (AddNewFragment) for a specific memory stick.
     * Called from the adapter when the user clicks the edit button.
     *
     * @param stick The {@link MemoryStick} object to be edited.
     */
    public void navigateToEdit(MemoryStick stick) {
        this.stickToEdit = stick;
        // Switch to the AddNewFragment tab (index 2)
        vP.setCurrentItem(2);
    }

    /**
     * Returns the memory stick object intended for editing and resets the internal variable.
     * Used by {@code AddNewFragment} in {@code onResume} to check if it was opened for editing.
     *
     * @return The {@link MemoryStick} to edit, or null if not in edit mode.
     */
    public MemoryStick getStickToEdit() {
        MemoryStick temp = stickToEdit;
        stickToEdit = null; // Reset to prevent entering edit mode next time the fragment is scrolled to
        return temp;
    }

    /**
     * Inner adapter for managing the list of fragments in the ViewPager2.
     * The order defines the swipe direction.
     */
    private static class ViewPagerAdapter extends FragmentStateAdapter {
        /**
         * Constructs a new ViewPagerAdapter.
         *
         * @param fragmentActivity  The activity that hosts the adapter.
         */
        public ViewPagerAdapter(@NonNull AppCompatActivity fragmentActivity) {
            super(fragmentActivity);
        }

        /**
         * Creates the fragment for the given position.
         *
         * @param position  The position in the ViewPager.
         * @return The fragment corresponding to the position.
         */
        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0: return new StatsFragment();   // Left
                case 1: return new MainFragment();    // Center
                case 2: return new AddNewFragment();  // Right
                default: return new MainFragment();
            }
        }

        /**
         * Returns the total number of pages in the ViewPager.
         *
         * @return The number of fragments (3).
         */
        @Override
        public int getItemCount() {
            return 3; // Total of 3 pages
        }
    }
}
