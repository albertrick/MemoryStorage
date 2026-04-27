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

public class MainActivity extends MasterActivity {
    private ViewPager2 vP;
    private BottomNavigationView bottomNav;
    private Bundle sIS;
    private MemoryStick stickToEdit = null;

    private final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sIS = savedInstanceState;
        bottomNav = findViewById(R.id.bottomNav);
        vP = findViewById(R.id.vP);

        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        vP.setAdapter(adapter);

        // הגדרת דף ברירת המחדל למרכז (MainFragment)
        vP.setCurrentItem(1, false);

        // סנכרון: כאשר המשתמש מחליק דף, התפריט התחתון מתעדכן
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

        // הגדרת מאזין ללחיצות בתפריט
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
        // הצגת פרגמנט ברירת מחדל בכניסה לאפליקציה
        if (sIS == null) {
            bottomNav.setSelectedItemId(R.id.nav_main);
        }

    }

    /**
     * פונקציה לניווט למסך העריכה.
     * נקראת מהאדפטור כאשר המשתמש לוחץ על כפתור העריכה.
     * @param stick האובייקט אותו רוצים לערוך.
     */
    public void navigateToEdit(MemoryStick stick) {
        this.stickToEdit = stick;
        // מעבר לטאב של AddNewFragment (אינדקס 2)
        vP.setCurrentItem(2);
    }

    /**
     * מחזירה את האובייקט המיועד לעריכה ומאפסת את המשתנה.
     * משמש את AddNewFragment ב-onResume כדי לבדוק אם הוא נפתח לצורך עריכה.
     */
    public MemoryStick getStickToEdit() {
        MemoryStick temp = stickToEdit;
        stickToEdit = null; // איפוס כדי למנוע כניסה למצב עריכה בפעם הבאה שסתם גוללים לפרגמנט
        return temp;
    }

    /**
     * אדאפטור פנימי לניהול רשימת הפרגמנטים ב-ViewPager2.
     * הסדר קובע את כיוון ההחלקה.
     */
    private static class ViewPagerAdapter extends FragmentStateAdapter {
        public ViewPagerAdapter(@NonNull AppCompatActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0: return new StatsFragment();   // שמאלי
                case 1: return new MainFragment();    // מרכזי
                case 2: return new AddNewFragment();  // ימני
                default: return new MainFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 3; // סך הכל 3 דפים
        }
    }
}
