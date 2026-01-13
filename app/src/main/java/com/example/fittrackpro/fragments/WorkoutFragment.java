package com.example.fittrackpro.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fittrackpro.R;
import com.example.fittrackpro.adapters.WorkoutHistoryAdapter;
import com.example.fittrackpro.models.Workout;
import com.example.fittrackpro.services.FirebaseService;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Member 1 - Workout Tracking Module
 * Fragment for tracking and managing workout history
 * Displays workouts in RecyclerView with add, edit, and delete functionality
 */
public class WorkoutFragment extends Fragment implements WorkoutHistoryAdapter.OnWorkoutItemClickListener {
    
    private static final String TAG = "WorkoutFragment";
    
    // UI Components
    private RecyclerView recyclerViewWorkouts;
    private WorkoutHistoryAdapter workoutAdapter;
    private FloatingActionButton fabAddWorkout;
    private ProgressBar progressBar;
    private View emptyStateView;
    
    // Data
    private List<Workout> workoutList;
    private FirebaseService firebaseService;
    
    public WorkoutFragment() {
        // Required empty public constructor
    }
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        firebaseService = FirebaseService.getInstance();
        workoutList = new ArrayList<>();
    }
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_workout, container, false);
        
        // Initialize views
        initializeViews(view);
        
        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup FAB click listener
        fabAddWorkout.setOnClickListener(v -> showAddWorkoutDialog());
        
        // Load workouts from Firebase
        loadWorkouts();
        
        return view;
    }
    
    /**
     * Initialize all view components
     * @param view Root view of the fragment
     */
    private void initializeViews(View view) {
        recyclerViewWorkouts = view.findViewById(R.id.recyclerViewWorkouts);
        fabAddWorkout = view.findViewById(R.id.fabAddWorkout);
        progressBar = view.findViewById(R.id.progressBar);
        emptyStateView = view.findViewById(R.id.emptyStateView);
    }
    
    /**
     * Setup RecyclerView with adapter and layout manager
     */
    private void setupRecyclerView() {
        workoutAdapter = new WorkoutHistoryAdapter(workoutList, this);
        recyclerViewWorkouts.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewWorkouts.setAdapter(workoutAdapter);
    }
    
    /**
     * Load all workouts from Firebase Firestore
     */
    private void loadWorkouts() {
        showLoading(true);
        
        firebaseService.getWorkouts(new FirebaseService.WorkoutListCallback() {
            @Override
            public void onWorkoutsLoaded(List<Workout> workouts) {
                showLoading(false);
                workoutList.clear();
                workoutList.addAll(workouts);
                workoutAdapter.notifyDataSetChanged();
                
                // Show/hide empty state
                updateEmptyState();
            }
            
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Show dialog to add a new workout
     */
    private void showAddWorkoutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_workout, null);
        
        // Get input fields
        EditText etWorkoutName = dialogView.findViewById(R.id.etWorkoutName);
        EditText etSets = dialogView.findViewById(R.id.etSets);
        EditText etReps = dialogView.findViewById(R.id.etReps);
        EditText etCalories = dialogView.findViewById(R.id.etCalories);
        
        builder.setView(dialogView)
                .setTitle("Add New Workout")
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        
        AlertDialog dialog = builder.create();
        dialog.show();
        
        // Override positive button to validate input
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etWorkoutName.getText().toString().trim();
            String setsStr = etSets.getText().toString().trim();
            String repsStr = etReps.getText().toString().trim();
            String caloriesStr = etCalories.getText().toString().trim();
            
            // Validate inputs
            if (name.isEmpty()) {
                etWorkoutName.setError("Workout name is required");
                return;
            }
            if (setsStr.isEmpty()) {
                etSets.setError("Sets are required");
                return;
            }
            if (repsStr.isEmpty()) {
                etReps.setError("Reps are required");
                return;
            }
            if (caloriesStr.isEmpty()) {
                etCalories.setError("Calories are required");
                return;
            }
            
            try {
                int sets = Integer.parseInt(setsStr);
                int reps = Integer.parseInt(repsStr);
                double calories = Double.parseDouble(caloriesStr);
                
                // Create workout object
                Workout workout = new Workout(name, sets, reps, calories);
                
                // Save to Firebase
                saveWorkout(workout);
                
                dialog.dismiss();
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Show dialog to edit an existing workout
     * @param workout Workout to edit
     * @param position Position in the list
     */
    private void showEditWorkoutDialog(Workout workout, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_workout, null);
        
        // Get input fields and pre-fill with existing data
        EditText etWorkoutName = dialogView.findViewById(R.id.etWorkoutName);
        EditText etSets = dialogView.findViewById(R.id.etSets);
        EditText etReps = dialogView.findViewById(R.id.etReps);
        EditText etCalories = dialogView.findViewById(R.id.etCalories);
        
        etWorkoutName.setText(workout.getWorkoutName());
        etSets.setText(String.valueOf(workout.getSets()));
        etReps.setText(String.valueOf(workout.getReps()));
        etCalories.setText(String.valueOf(workout.getCaloriesBurned()));
        
        builder.setView(dialogView)
                .setTitle("Edit Workout")
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        
        AlertDialog dialog = builder.create();
        dialog.show();
        
        // Override positive button
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etWorkoutName.getText().toString().trim();
            String setsStr = etSets.getText().toString().trim();
            String repsStr = etReps.getText().toString().trim();
            String caloriesStr = etCalories.getText().toString().trim();
            
            if (!name.isEmpty() && !setsStr.isEmpty() && !repsStr.isEmpty() && !caloriesStr.isEmpty()) {
                try {
                    workout.setWorkoutName(name);
                    workout.setSets(Integer.parseInt(setsStr));
                    workout.setReps(Integer.parseInt(repsStr));
                    workout.setCaloriesBurned(Double.parseDouble(caloriesStr));
                    
                    // Update in Firebase
                    updateWorkout(workout, position);
                    
                    dialog.dismiss();
                } catch (NumberFormatException e) {
                    Toast.makeText(getContext(), "Please enter valid numbers", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    
    /**
     * Save a new workout to Firebase
     * @param workout Workout to save
     */
    private void saveWorkout(Workout workout) {
        showLoading(true);
        
        firebaseService.saveWorkout(workout, new FirebaseService.FirebaseCallback() {
            @Override
            public void onSuccess(String message) {
                showLoading(false);
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                loadWorkouts(); // Reload list
            }
            
            @Override
            public void onFailure(String error) {
                showLoading(false);
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Update an existing workout in Firebase
     * @param workout Updated workout
     * @param position Position in the list
     */
    private void updateWorkout(Workout workout, int position) {
        showLoading(true);
        
        firebaseService.updateWorkout(workout, new FirebaseService.FirebaseCallback() {
            @Override
            public void onSuccess(String message) {
                showLoading(false);
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                workoutList.set(position, workout);
                workoutAdapter.notifyItemChanged(position);
            }
            
            @Override
            public void onFailure(String error) {
                showLoading(false);
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Delete a workout from Firebase
     * @param workout Workout to delete
     * @param position Position in the list
     */
    private void deleteWorkout(Workout workout, int position) {
        showLoading(true);
        
        firebaseService.deleteWorkout(workout.getId(), new FirebaseService.FirebaseCallback() {
            @Override
            public void onSuccess(String message) {
                showLoading(false);
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                workoutList.remove(position);
                workoutAdapter.notifyItemRemoved(position);
                updateEmptyState();
            }
            
            @Override
            public void onFailure(String error) {
                showLoading(false);
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Show or hide loading indicator
     * @param show True to show, false to hide
     */
    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }
    
    /**
     * Update empty state visibility based on workout list size
     */
    private void updateEmptyState() {
        if (emptyStateView != null) {
            emptyStateView.setVisibility(workoutList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }
    
    // ============= WorkoutHistoryAdapter.OnWorkoutItemClickListener Implementation =============
    
    @Override
    public void onWorkoutClick(Workout workout, int position) {
        // Show workout details or edit dialog
        showEditWorkoutDialog(workout, position);
    }
    
    @Override
    public void onEditClick(Workout workout, int position) {
        showEditWorkoutDialog(workout, position);
    }
    
    @Override
    public void onDeleteClick(Workout workout, int position) {
        // Show confirmation dialog
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Workout")
                .setMessage("Are you sure you want to delete this workout?")
                .setPositiveButton("Delete", (dialog, which) -> deleteWorkout(workout, position))
                .setNegativeButton("Cancel", null)
                .show();
    }
}
