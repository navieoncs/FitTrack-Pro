package com.example.fittrackpro;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.fittrackpro.fragments.DietFragment;
import com.example.fittrackpro.fragments.WeatherFragment;
import com.example.fittrackpro.fragments.WorkoutFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

/**
 * Main Activity with Bottom Navigation
 * Manages navigation between three main modules:
 * - Workout Tracking (Member 1)
 * - Diet & Calorie (Member 2)
 * - Weather Suggestions (Member 3)
 */
public class MainActivity extends AppCompatActivity {
    
    private BottomNavigationView bottomNavigationView;
    private FragmentManager fragmentManager;
    
    // Fragment instances
    private WorkoutFragment workoutFragment;
    private DietFragment dietFragment;
    private WeatherFragment weatherFragment;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Initialize views
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        fragmentManager = getSupportFragmentManager();
        
        // Initialize fragments
        initializeFragments();
        
        // Setup bottom navigation
        setupBottomNavigation();
        
        // Load default fragment (Workout)
        if (savedInstanceState == null) {
            loadFragment(workoutFragment);
            bottomNavigationView.setSelectedItemId(R.id.nav_workout);
        }
    }
    
    /**
     * Initialize all fragment instances
     */
    private void initializeFragments() {
        workoutFragment = new WorkoutFragment();
        dietFragment = new DietFragment();
        weatherFragment = new WeatherFragment();
    }
    
    /**
     * Setup bottom navigation item selection listener
     */
    private void setupBottomNavigation() {
        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                
                if (itemId == R.id.nav_workout) {
                    loadFragment(workoutFragment);
                    setTitle("Workout Tracker");
                    return true;
                } else if (itemId == R.id.nav_diet) {
                    loadFragment(dietFragment);
                    setTitle("Diet & Calories");
                    return true;
                } else if (itemId == R.id.nav_weather) {
                    loadFragment(weatherFragment);
                    setTitle("Weather Suggestions");
                    return true;
                }
                
                return false;
            }
        });
    }
    
    /**
     * Load a fragment into the container
     * @param fragment Fragment to load
     */
    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.fragmentContainer, fragment);
        transaction.commit();
    }
    
    @Override
    public void onBackPressed() {
        // If not on workout fragment, go back to workout fragment
        if (bottomNavigationView.getSelectedItemId() != R.id.nav_workout) {
            bottomNavigationView.setSelectedItemId(R.id.nav_workout);
        } else {
            // Exit app
            super.onBackPressed();
        }
    }
}
