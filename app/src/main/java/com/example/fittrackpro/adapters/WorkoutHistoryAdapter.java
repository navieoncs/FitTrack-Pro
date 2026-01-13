package com.example.fittrackpro.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fittrackpro.R;
import com.example.fittrackpro.models.Workout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView Adapter for displaying workout history
 * Member 1 - Workout Tracking Module
 */
public class WorkoutHistoryAdapter extends RecyclerView.Adapter<WorkoutHistoryAdapter.WorkoutViewHolder> {
    
    private final List<Workout> workoutList;
    private final OnWorkoutItemClickListener listener;
    
    /**
     * Interface for handling click events on workout items
     */
    public interface OnWorkoutItemClickListener {
        void onWorkoutClick(Workout workout, int position);
        void onEditClick(Workout workout, int position);
        void onDeleteClick(Workout workout, int position);
    }
    
    /**
     * Constructor
     * @param workoutList List of workouts to display
     * @param listener Click event listener
     */
    public WorkoutHistoryAdapter(List<Workout> workoutList, OnWorkoutItemClickListener listener) {
        this.workoutList = workoutList;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_workout, parent, false);
        return new WorkoutViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        Workout workout = workoutList.get(position);
        holder.bind(workout, position);
    }
    
    @Override
    public int getItemCount() {
        return workoutList.size();
    }
    
    /**
     * ViewHolder class for workout items
     */
    class WorkoutViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvWorkoutName;
        private final TextView tvWorkoutDetails;
        private final TextView tvCalories;
        private final TextView tvDate;
        private final ImageButton btnEdit;
        private final ImageButton btnDelete;
        
        public WorkoutViewHolder(@NonNull View itemView) {
            super(itemView);
            tvWorkoutName = itemView.findViewById(R.id.tvWorkoutName);
            tvWorkoutDetails = itemView.findViewById(R.id.tvWorkoutDetails);
            tvCalories = itemView.findViewById(R.id.tvCalories);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
        
        /**
         * Bind workout data to views
         * @param workout Workout object to display
         * @param position Position in the list
         */
        public void bind(Workout workout, int position) {
            // Set workout name
            tvWorkoutName.setText(workout.getWorkoutName());
            
            // Set workout details (sets x reps)
            String details = workout.getSets() + " sets × " + workout.getReps() + " reps";
            tvWorkoutDetails.setText(details);
            
            // Set calories burned
            String calories = String.format(Locale.getDefault(), "%.0f kcal", workout.getCaloriesBurned());
            tvCalories.setText(calories);
            
            // Set date
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            String dateStr = sdf.format(new Date(workout.getTimestamp()));
            tvDate.setText(dateStr);
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onWorkoutClick(workout, position);
                }
            });
            
            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(workout, position);
                }
            });
            
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(workout, position);
                }
            });
        }
    }
}
