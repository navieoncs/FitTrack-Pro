package com.example.fittrackpro.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fittrackpro.R;
import com.example.fittrackpro.models.Meal;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView Adapter for displaying meal history
 * Member 2 - Diet & Calorie Module
 */
public class MealAdapter extends RecyclerView.Adapter<MealAdapter.MealViewHolder> {
    
    private final List<Meal> mealList;
    private final OnMealItemClickListener listener;
    
    /**
     * Interface for handling click events on meal items
     */
    public interface OnMealItemClickListener {
        void onMealClick(Meal meal, int position);
        void onDeleteClick(Meal meal, int position);
    }
    
    /**
     * Constructor
     * @param mealList List of meals to display
     * @param listener Click event listener
     */
    public MealAdapter(List<Meal> mealList, OnMealItemClickListener listener) {
        this.mealList = mealList;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_meal, parent, false);
        return new MealViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        Meal meal = mealList.get(position);
        holder.bind(meal, position);
    }
    
    @Override
    public int getItemCount() {
        return mealList.size();
    }
    
    /**
     * ViewHolder class for meal items
     */
    class MealViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvFoodName;
        private final TextView tvCalories;
        private final TextView tvMacros;
        private final TextView tvDate;
        private final ImageButton btnDelete;
        
        public MealViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName = itemView.findViewById(R.id.tvFoodName);
            tvCalories = itemView.findViewById(R.id.tvCalories);
            tvMacros = itemView.findViewById(R.id.tvMacros);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
        
        /**
         * Bind meal data to views
         * @param meal Meal object to display
         * @param position Position in the list
         */
        public void bind(Meal meal, int position) {
            // Set food name
            tvFoodName.setText(meal.getFoodName());
            
            // Set calories
            String calories = String.format(Locale.getDefault(), "%.0f kcal", meal.getCalories());
            tvCalories.setText(calories);
            
            // Set macros (Protein/Carbs/Fat)
            String macros = String.format(Locale.getDefault(), 
                    "P: %.1fg | C: %.1fg | F: %.1fg", 
                    meal.getProtein(), meal.getCarbs(), meal.getFat());
            tvMacros.setText(macros);
            
            // Set date
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            String dateStr = sdf.format(new Date(meal.getTimestamp()));
            tvDate.setText(dateStr);
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMealClick(meal, position);
                }
            });
            
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(meal, position);
                }
            });
        }
    }
}
