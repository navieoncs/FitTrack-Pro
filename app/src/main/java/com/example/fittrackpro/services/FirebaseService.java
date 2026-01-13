package com.example.fittrackpro.services;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.example.fittrackpro.models.Workout;
import com.example.fittrackpro.models.Meal;
import com.example.fittrackpro.models.WeatherInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Firebase Service Helper Class
 * Handles all Firebase Firestore operations for the app
 * Used by all three modules for data persistence
 */
public class FirebaseService {
    private static final String TAG = "FirebaseService";
    
    // Firestore instance
    private final FirebaseFirestore db;
    
    // Collection names
    private static final String WORKOUTS_COLLECTION = "workouts";
    private static final String MEALS_COLLECTION = "meals";
    private static final String WEATHER_COLLECTION = "weather_cache";
    
    // Singleton instance
    private static FirebaseService instance;
    
    /**
     * Private constructor for Singleton pattern
     */
    private FirebaseService() {
        db = FirebaseFirestore.getInstance();
    }
    
    /**
     * Get singleton instance of FirebaseService
     * @return FirebaseService instance
     */
    public static synchronized FirebaseService getInstance() {
        if (instance == null) {
            instance = new FirebaseService();
        }
        return instance;
    }
    
    // ============= WORKOUT OPERATIONS (Member 1) =============
    
    /**
     * Save a workout to Firestore
     * @param workout Workout object to save
     * @param callback Callback with success/failure result
     */
    public void saveWorkout(Workout workout, FirebaseCallback callback) {
        db.collection(WORKOUTS_COLLECTION)
                .add(workout)
                .addOnSuccessListener(documentReference -> {
                    String id = documentReference.getId();
                    workout.setId(id);
                    Log.d(TAG, "Workout saved with ID: " + id);
                    callback.onSuccess("Workout saved successfully!");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving workout", e);
                    callback.onFailure("Failed to save workout: " + e.getMessage());
                });
    }
    
    /**
     * Retrieve all workouts from Firestore
     * @param callback Callback with list of workouts
     */
    public void getWorkouts(WorkoutListCallback callback) {
        db.collection(WORKOUTS_COLLECTION)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Workout> workouts = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Workout workout = document.toObject(Workout.class);
                            workout.setId(document.getId());
                            workouts.add(workout);
                        }
                        Log.d(TAG, "Retrieved " + workouts.size() + " workouts");
                        callback.onWorkoutsLoaded(workouts);
                    } else {
                        Log.e(TAG, "Error getting workouts", task.getException());
                        callback.onError("Failed to load workouts");
                    }
                });
    }
    
    /**
     * Update an existing workout
     * @param workout Workout object with updated data
     * @param callback Callback with success/failure result
     */
    public void updateWorkout(Workout workout, FirebaseCallback callback) {
        if (workout.getId() == null) {
            callback.onFailure("Workout ID is null");
            return;
        }
        
        db.collection(WORKOUTS_COLLECTION)
                .document(workout.getId())
                .set(workout)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Workout updated successfully");
                    callback.onSuccess("Workout updated successfully!");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating workout", e);
                    callback.onFailure("Failed to update workout: " + e.getMessage());
                });
    }
    
    /**
     * Delete a workout from Firestore
     * @param workoutId ID of the workout to delete
     * @param callback Callback with success/failure result
     */
    public void deleteWorkout(String workoutId, FirebaseCallback callback) {
        db.collection(WORKOUTS_COLLECTION)
                .document(workoutId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Workout deleted successfully");
                    callback.onSuccess("Workout deleted successfully!");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting workout", e);
                    callback.onFailure("Failed to delete workout: " + e.getMessage());
                });
    }
    
    // ============= MEAL OPERATIONS (Member 2) =============
    
    /**
     * Save a meal to Firestore
     * @param meal Meal object to save
     * @param callback Callback with success/failure result
     */
    public void saveMeal(Meal meal, FirebaseCallback callback) {
        db.collection(MEALS_COLLECTION)
                .add(meal)
                .addOnSuccessListener(documentReference -> {
                    String id = documentReference.getId();
                    meal.setId(id);
                    Log.d(TAG, "Meal saved with ID: " + id);
                    callback.onSuccess("Meal saved successfully!");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving meal", e);
                    callback.onFailure("Failed to save meal: " + e.getMessage());
                });
    }
    
    /**
     * Retrieve all meals from Firestore
     * @param callback Callback with list of meals
     */
    public void getMeals(MealListCallback callback) {
        db.collection(MEALS_COLLECTION)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Meal> meals = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Meal meal = document.toObject(Meal.class);
                            meal.setId(document.getId());
                            meals.add(meal);
                        }
                        Log.d(TAG, "Retrieved " + meals.size() + " meals");
                        callback.onMealsLoaded(meals);
                    } else {
                        Log.e(TAG, "Error getting meals", task.getException());
                        callback.onError("Failed to load meals");
                    }
                });
    }
    
    /**
     * Delete a meal from Firestore
     * @param mealId ID of the meal to delete
     * @param callback Callback with success/failure result
     */
    public void deleteMeal(String mealId, FirebaseCallback callback) {
        db.collection(MEALS_COLLECTION)
                .document(mealId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Meal deleted successfully");
                    callback.onSuccess("Meal deleted successfully!");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting meal", e);
                    callback.onFailure("Failed to delete meal: " + e.getMessage());
                });
    }
    
    // ============= WEATHER CACHE OPERATIONS (Member 3) =============
    
    /**
     * Save weather information to Firestore cache
     * @param weatherInfo WeatherInfo object to save
     * @param callback Callback with success/failure result
     */
    public void saveWeatherCache(WeatherInfo weatherInfo, FirebaseCallback callback) {
        db.collection(WEATHER_COLLECTION)
                .document(weatherInfo.getCityName())
                .set(weatherInfo)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Weather cache saved for: " + weatherInfo.getCityName());
                    callback.onSuccess("Weather data cached!");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving weather cache", e);
                    callback.onFailure("Failed to cache weather: " + e.getMessage());
                });
    }
    
    /**
     * Retrieve cached weather information for a city
     * @param cityName Name of the city
     * @param callback Callback with weather info or null if not found
     */
    public void getWeatherCache(String cityName, WeatherCacheCallback callback) {
        db.collection(WEATHER_COLLECTION)
                .document(cityName)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        WeatherInfo weatherInfo = documentSnapshot.toObject(WeatherInfo.class);
                        Log.d(TAG, "Weather cache found for: " + cityName);
                        callback.onWeatherLoaded(weatherInfo);
                    } else {
                        Log.d(TAG, "No weather cache found for: " + cityName);
                        callback.onWeatherLoaded(null);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting weather cache", e);
                    callback.onError("Failed to retrieve cached weather");
                });
    }
    
    // ============= CALLBACK INTERFACES =============
    
    /**
     * Generic callback interface for Firebase operations
     */
    public interface FirebaseCallback {
        void onSuccess(String message);
        void onFailure(String error);
    }
    
    /**
     * Callback interface for workout list operations
     */
    public interface WorkoutListCallback {
        void onWorkoutsLoaded(List<Workout> workouts);
        void onError(String error);
    }
    
    /**
     * Callback interface for meal list operations
     */
    public interface MealListCallback {
        void onMealsLoaded(List<Meal> meals);
        void onError(String error);
    }
    
    /**
     * Callback interface for weather cache operations
     */
    public interface WeatherCacheCallback {
        void onWeatherLoaded(WeatherInfo weatherInfo);
        void onError(String error);
    }
}
