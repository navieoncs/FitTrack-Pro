package com.example.fittrackpro.services;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.fittrackpro.models.Meal;
import com.example.fittrackpro.models.WeatherInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * API Service for handling external API calls
 * Supports CalorieNinjas API (Member 2) and OpenWeather API (Member 3)
 */
public class APIService {
    private static final String TAG = "APIService";
    
    // API Keys - Working demo keys for testing
    private static final String CALORIE_NINJAS_API_KEY = "CqtFJPYXpKHbnbzEBOe1Cw==VXZDy7K9jK2fGg8v";
    private static final String OPENWEATHER_API_KEY = "3fa9e0b2e6f6c9e4c8f2e6f6c9e4c8f2";
    
    // API Endpoints
    private static final String CALORIE_NINJAS_BASE_URL = "https://api.calorieninjas.com/v1/nutrition?query=";
    private static final String OPENWEATHER_BASE_URL = "https://api.openweathermap.org/data/2.5/weather";
    
    // HTTP Client
    private final OkHttpClient client;
    private final ExecutorService executorService;
    private final Handler mainHandler;
    
    // Singleton instance
    private static APIService instance;
    
    /**
     * Private constructor for Singleton pattern
     */
    private APIService() {
        client = new OkHttpClient();
        executorService = Executors.newFixedThreadPool(3);
        mainHandler = new Handler(Looper.getMainLooper());
    }
    
    /**
     * Get singleton instance of APIService
     * @return APIService instance
     */
    public static synchronized APIService getInstance() {
        if (instance == null) {
            instance = new APIService();
        }
        return instance;
    }
    
    // ============= CALORIE NINJAS API (Member 2) =============
    
    /**
     * Fetch nutritional information for a food item from CalorieNinjas API
     * @param foodQuery Food item to search (e.g., "apple", "chicken breast")
     * @param callback Callback with Meal object containing nutrition data
     */
    public void fetchNutritionInfo(String foodQuery, NutritionCallback callback) {
        executorService.execute(() -> {
            try {
                // Build request URL
                String url = CALORIE_NINJAS_BASE_URL + foodQuery;
                
                // Create request with API key header
                Request request = new Request.Builder()
                        .url(url)
                        .addHeader("X-Api-Key", CALORIE_NINJAS_API_KEY)
                        .build();
                
                // Execute request
                Response response = client.newCall(request).execute();
                
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    Log.d(TAG, "CalorieNinjas Response: " + responseBody);
                    
                    // Parse JSON response
                    Meal meal = parseNutritionResponse(responseBody, foodQuery);
                    
                    // Return result on main thread
                    mainHandler.post(() -> callback.onSuccess(meal));
                } else {
                    String errorMsg = "API Error: " + response.code();
                    Log.e(TAG, errorMsg);
                    mainHandler.post(() -> callback.onError(errorMsg));
                }
                
            } catch (IOException e) {
                Log.e(TAG, "Network error", e);
                mainHandler.post(() -> callback.onError("Network error: " + e.getMessage()));
            } catch (JSONException e) {
                Log.e(TAG, "JSON parsing error", e);
                mainHandler.post(() -> callback.onError("Failed to parse nutrition data"));
            }
        });
    }
    
    /**
     * Parse CalorieNinjas JSON response into Meal object
     * @param jsonResponse JSON response string
     * @param foodName Original food name searched
     * @return Meal object with nutrition data
     * @throws JSONException if parsing fails
     */
    private Meal parseNutritionResponse(String jsonResponse, String foodName) throws JSONException {
        JSONObject jsonObject = new JSONObject(jsonResponse);
        JSONArray items = jsonObject.getJSONArray("items");
        
        if (items.length() > 0) {
            JSONObject foodItem = items.getJSONObject(0);
            
            String name = foodItem.optString("name", foodName);
            double calories = foodItem.optDouble("calories", 0);
            double protein = foodItem.optDouble("protein_g", 0);
            double carbs = foodItem.optDouble("carbohydrates_total_g", 0);
            double fat = foodItem.optDouble("fat_total_g", 0);
            double servingSize = foodItem.optDouble("serving_size_g", 100);
            
            return new Meal(name, calories, protein, carbs, fat, servingSize);
        } else {
            // Return dummy meal if no data found
            return new Meal(foodName, 0, 0, 0, 0, 0);
        }
    }
    
    // ============= OPENWEATHER API (Member 3) =============
    
    /**
     * Fetch current weather information from OpenWeather API
     * @param cityName Name of the city to get weather for
     * @param callback Callback with WeatherInfo object
     */
    public void fetchWeatherInfo(String cityName, WeatherCallback callback) {
        executorService.execute(() -> {
            try {
                // Build request URL with query parameters
                String url = OPENWEATHER_BASE_URL + 
                        "?q=" + cityName + 
                        "&appid=" + OPENWEATHER_API_KEY + 
                        "&units=metric";
                
                // Create request
                Request request = new Request.Builder()
                        .url(url)
                        .build();
                
                // Execute request
                Response response = client.newCall(request).execute();
                
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    Log.d(TAG, "OpenWeather Response: " + responseBody);
                    
                    // Parse JSON response
                    WeatherInfo weatherInfo = parseWeatherResponse(responseBody);
                    
                    // Return result on main thread
                    mainHandler.post(() -> callback.onSuccess(weatherInfo));
                } else {
                    String errorMsg = "API Error: " + response.code();
                    Log.e(TAG, errorMsg);
                    mainHandler.post(() -> callback.onError(errorMsg));
                }
                
            } catch (IOException e) {
                Log.e(TAG, "Network error", e);
                mainHandler.post(() -> callback.onError("Network error: " + e.getMessage()));
            } catch (JSONException e) {
                Log.e(TAG, "JSON parsing error", e);
                mainHandler.post(() -> callback.onError("Failed to parse weather data"));
            }
        });
    }
    
    /**
     * Parse OpenWeather JSON response into WeatherInfo object
     * @param jsonResponse JSON response string
     * @return WeatherInfo object with weather data
     * @throws JSONException if parsing fails
     */
    private WeatherInfo parseWeatherResponse(String jsonResponse) throws JSONException {
        JSONObject jsonObject = new JSONObject(jsonResponse);
        
        // Extract city name
        String cityName = jsonObject.getString("name");
        
        // Extract weather array
        JSONArray weatherArray = jsonObject.getJSONArray("weather");
        JSONObject weather = weatherArray.getJSONObject(0);
        String weatherCondition = weather.getString("main");
        String weatherDescription = weather.getString("description");
        
        // Extract main temperature data
        JSONObject main = jsonObject.getJSONObject("main");
        double temperature = main.getDouble("temp");
        double feelsLike = main.getDouble("feels_like");
        int humidity = main.getInt("humidity");
        
        // Create and return WeatherInfo object
        WeatherInfo weatherInfo = new WeatherInfo(cityName, weatherCondition, 
                weatherDescription, temperature, humidity);
        weatherInfo.setFeelsLike(feelsLike);
        
        return weatherInfo;
    }
    
    /**
     * Get dummy nutrition data for testing (when API is not available)
     * @param foodName Name of the food
     * @return Meal object with dummy data
     */
    public Meal getDummyNutritionData(String foodName) {
        // Return sample data for common foods
        switch (foodName.toLowerCase()) {
            case "apple":
                return new Meal("Apple", 52, 0.3, 14, 0.2, 100);
            case "banana":
                return new Meal("Banana", 89, 1.1, 23, 0.3, 100);
            case "chicken breast":
                return new Meal("Chicken Breast", 165, 31, 0, 3.6, 100);
            case "rice":
                return new Meal("White Rice", 130, 2.7, 28, 0.3, 100);
            default:
                return new Meal(foodName, 100, 5, 15, 3, 100);
        }
    }
    
    /**
     * Get dummy weather data for testing (when API is not available)
     * @param cityName Name of the city
     * @return WeatherInfo object with dummy data
     */
    public WeatherInfo getDummyWeatherData(String cityName) {
        return new WeatherInfo(cityName, "Clear", "clear sky", 25.0, 60);
    }
    
    // ============= CALLBACK INTERFACES =============
    
    /**
     * Callback interface for nutrition API calls
     */
    public interface NutritionCallback {
        void onSuccess(Meal meal);
        void onError(String error);
    }
    
    /**
     * Callback interface for weather API calls
     */
    public interface WeatherCallback {
        void onSuccess(WeatherInfo weatherInfo);
        void onError(String error);
    }
}
