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
import com.example.fittrackpro.adapters.MealAdapter;
import com.example.fittrackpro.models.Meal;
import com.example.fittrackpro.services.APIService;
import com.example.fittrackpro.services.FirebaseService;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Member 2 - Diet & Calorie Module
 * Fragment for searching food nutrition data using CalorieNinjas API
 * and tracking daily meals
 */
public class DietFragment extends Fragment implements MealAdapter.OnMealItemClickListener {
    
    private static final String TAG = "DietFragment";
    
    // UI Components
    private TextInputEditText etFoodSearch;
    private Button btnSearchFood;
    private RecyclerView recyclerViewMeals;
    private MealAdapter mealAdapter;
    private ProgressBar progressBar;
    private View emptyStateView;
    private MaterialCardView cardNutritionInfo;
    
    // Nutrition info display
    private android.widget.TextView tvFoodNameResult;
    private android.widget.TextView tvCaloriesResult;
    private android.widget.TextView tvProteinResult;
    private android.widget.TextView tvCarbsResult;
    private android.widget.TextView tvFatResult;
    private Button btnSaveMeal;
    
    // Data
    private List<Meal> mealList;
    private FirebaseService firebaseService;
    private APIService apiService;
    private Meal currentMeal;
    
    public DietFragment() {
        // Required empty public constructor
    }
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        firebaseService = FirebaseService.getInstance();
        apiService = APIService.getInstance();
        mealList = new ArrayList<>();
    }
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_diet, container, false);
        
        // Initialize views
        initializeViews(view);
        
        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup button listeners
        setupListeners();
        
        // Load saved meals from Firebase
        loadMeals();
        
        return view;
    }
    
    /**
     * Initialize all view components
     * @param view Root view of the fragment
     */
    private void initializeViews(View view) {
        etFoodSearch = view.findViewById(R.id.etFoodSearch);
        btnSearchFood = view.findViewById(R.id.btnSearchFood);
        recyclerViewMeals = view.findViewById(R.id.recyclerViewMeals);
        progressBar = view.findViewById(R.id.progressBar);
        emptyStateView = view.findViewById(R.id.emptyStateView);
        cardNutritionInfo = view.findViewById(R.id.cardNutritionInfo);
        
        // Nutrition info views
        tvFoodNameResult = view.findViewById(R.id.tvFoodNameResult);
        tvCaloriesResult = view.findViewById(R.id.tvCaloriesResult);
        tvProteinResult = view.findViewById(R.id.tvProteinResult);
        tvCarbsResult = view.findViewById(R.id.tvCarbsResult);
        tvFatResult = view.findViewById(R.id.tvFatResult);
        btnSaveMeal = view.findViewById(R.id.btnSaveMeal);
        
        // Initially hide nutrition card
        cardNutritionInfo.setVisibility(View.GONE);
    }
    
    /**
     * Setup RecyclerView with adapter and layout manager
     */
    private void setupRecyclerView() {
        mealAdapter = new MealAdapter(mealList, this);
        recyclerViewMeals.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewMeals.setAdapter(mealAdapter);
    }
    
    /**
     * Setup button click listeners
     */
    private void setupListeners() {
        btnSearchFood.setOnClickListener(v -> searchFoodNutrition());
        btnSaveMeal.setOnClickListener(v -> saveMealToFirebase());
    }
    
    /**
     * Search for food nutrition using CalorieNinjas API
     */
    private void searchFoodNutrition() {
        String foodQuery = etFoodSearch.getText().toString().trim();
        
        if (foodQuery.isEmpty()) {
            etFoodSearch.setError("Please enter a food item");
            return;
        }
        
        showLoading(true);
        cardNutritionInfo.setVisibility(View.GONE);
        
        // Call CalorieNinjas API
        apiService.fetchNutritionInfo(foodQuery, new APIService.NutritionCallback() {
            @Override
            public void onSuccess(Meal meal) {
                showLoading(false);
                currentMeal = meal;
                displayNutritionInfo(meal);
            }
            
            @Override
            public void onError(String error) {
                showLoading(false);
                
                // Fallback to dummy data if API fails
                Toast.makeText(getContext(), 
                        "API Error: Using sample data. " + error, 
                        Toast.LENGTH_LONG).show();
                
                currentMeal = apiService.getDummyNutritionData(foodQuery);
                displayNutritionInfo(currentMeal);
            }
        });
    }
    
    /**
     * Display nutrition information in the card
     * @param meal Meal object with nutrition data
     */
    private void displayNutritionInfo(Meal meal) {
        cardNutritionInfo.setVisibility(View.VISIBLE);
        
        tvFoodNameResult.setText(meal.getFoodName());
        tvCaloriesResult.setText(String.format("%.1f kcal", meal.getCalories()));
        tvProteinResult.setText(String.format("%.1f g", meal.getProtein()));
        tvCarbsResult.setText(String.format("%.1f g", meal.getCarbs()));
        tvFatResult.setText(String.format("%.1f g", meal.getFat()));
    }
    
    /**
     * Save the current meal to Firebase
     */
    private void saveMealToFirebase() {
        if (currentMeal == null) {
            Toast.makeText(getContext(), "No meal to save", Toast.LENGTH_SHORT).show();
            return;
        }
        
        showLoading(true);
        
        firebaseService.saveMeal(currentMeal, new FirebaseService.FirebaseCallback() {
            @Override
            public void onSuccess(String message) {
                showLoading(false);
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                
                // Clear search and hide card
                etFoodSearch.setText("");
                cardNutritionInfo.setVisibility(View.GONE);
                currentMeal = null;
                
                // Reload meals list
                loadMeals();
            }
            
            @Override
            public void onFailure(String error) {
                showLoading(false);
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Load all saved meals from Firebase
     */
    private void loadMeals() {
        showLoading(true);
        
        firebaseService.getMeals(new FirebaseService.MealListCallback() {
            @Override
            public void onMealsLoaded(List<Meal> meals) {
                showLoading(false);
                mealList.clear();
                mealList.addAll(meals);
                mealAdapter.notifyDataSetChanged();
                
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
     * Delete a meal from Firebase
     * @param meal Meal to delete
     * @param position Position in the list
     */
    private void deleteMeal(Meal meal, int position) {
        showLoading(true);
        
        firebaseService.deleteMeal(meal.getId(), new FirebaseService.FirebaseCallback() {
            @Override
            public void onSuccess(String message) {
                showLoading(false);
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                mealList.remove(position);
                mealAdapter.notifyItemRemoved(position);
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
     * Update empty state visibility based on meal list size
     */
    private void updateEmptyState() {
        if (emptyStateView != null) {
            emptyStateView.setVisibility(mealList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }
    
    // ============= MealAdapter.OnMealItemClickListener Implementation =============
    
    @Override
    public void onMealClick(Meal meal, int position) {
        // Show meal details dialog
        showMealDetailsDialog(meal);
    }
    
    @Override
    public void onDeleteClick(Meal meal, int position) {
        // Show confirmation dialog
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Meal")
                .setMessage("Are you sure you want to delete this meal?")
                .setPositiveButton("Delete", (dialog, which) -> deleteMeal(meal, position))
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    /**
     * Show detailed information about a meal
     * @param meal Meal to display
     */
    private void showMealDetailsDialog(Meal meal) {
        String details = "Food: " + meal.getFoodName() + "\n\n" +
                "Calories: " + String.format("%.1f kcal", meal.getCalories()) + "\n" +
                "Protein: " + String.format("%.1f g", meal.getProtein()) + "\n" +
                "Carbs: " + String.format("%.1f g", meal.getCarbs()) + "\n" +
                "Fat: " + String.format("%.1f g", meal.getFat()) + "\n" +
                "Serving Size: " + String.format("%.0f g", meal.getServingSizeG());
        
        new AlertDialog.Builder(getContext())
                .setTitle("Meal Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }
}
