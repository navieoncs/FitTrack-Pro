package com.example.fittrackpro.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.fittrackpro.R;
import com.example.fittrackpro.models.WeatherInfo;
import com.example.fittrackpro.services.APIService;
import com.example.fittrackpro.services.FirebaseService;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Member 3 - Weather-Based Workout Suggestion Module
 * Fragment for fetching weather data using OpenWeather API
 * and providing workout suggestions based on weather conditions
 */
public class WeatherFragment extends Fragment {
    
    private static final String TAG = "WeatherFragment";
    
    // UI Components
    private TextInputEditText etCityName;
    private Button btnGetWeather;
    private Button btnUseCachedData;
    private MaterialCardView cardWeatherInfo;
    private ProgressBar progressBar;
    
    // Weather info display
    private TextView tvCityName;
    private TextView tvWeatherCondition;
    private TextView tvTemperature;
    private TextView tvFeelsLike;
    private TextView tvHumidity;
    private TextView tvWorkoutSuggestion;
    private TextView tvLastUpdated;
    
    // Services
    private APIService apiService;
    private FirebaseService firebaseService;
    
    // Current weather data
    private WeatherInfo currentWeatherInfo;
    
    public WeatherFragment() {
        // Required empty public constructor
    }
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        apiService = APIService.getInstance();
        firebaseService = FirebaseService.getInstance();
    }
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_weather, container, false);
        
        // Initialize views
        initializeViews(view);
        
        // Setup button listeners
        setupListeners();
        
        return view;
    }
    
    /**
     * Initialize all view components
     * @param view Root view of the fragment
     */
    private void initializeViews(View view) {
        etCityName = view.findViewById(R.id.etCityName);
        btnGetWeather = view.findViewById(R.id.btnGetWeather);
        btnUseCachedData = view.findViewById(R.id.btnUseCachedData);
        cardWeatherInfo = view.findViewById(R.id.cardWeatherInfo);
        progressBar = view.findViewById(R.id.progressBar);
        
        // Weather info views
        tvCityName = view.findViewById(R.id.tvCityName);
        tvWeatherCondition = view.findViewById(R.id.tvWeatherCondition);
        tvTemperature = view.findViewById(R.id.tvTemperature);
        tvFeelsLike = view.findViewById(R.id.tvFeelsLike);
        tvHumidity = view.findViewById(R.id.tvHumidity);
        tvWorkoutSuggestion = view.findViewById(R.id.tvWorkoutSuggestion);
        tvLastUpdated = view.findViewById(R.id.tvLastUpdated);
        
        // Initially hide weather card
        cardWeatherInfo.setVisibility(View.GONE);
    }
    
    /**
     * Setup button click listeners
     */
    private void setupListeners() {
        btnGetWeather.setOnClickListener(v -> fetchWeatherFromAPI());
        btnUseCachedData.setOnClickListener(v -> loadCachedWeatherData());
    }
    
    /**
     * Fetch weather data from OpenWeather API
     */
    private void fetchWeatherFromAPI() {
        String cityName = etCityName.getText().toString().trim();
        
        if (cityName.isEmpty()) {
            etCityName.setError("Please enter a city name");
            return;
        }
        
        showLoading(true);
        cardWeatherInfo.setVisibility(View.GONE);
        
        // Call OpenWeather API
        apiService.fetchWeatherInfo(cityName, new APIService.WeatherCallback() {
            @Override
            public void onSuccess(WeatherInfo weatherInfo) {
                showLoading(false);
                currentWeatherInfo = weatherInfo;
                displayWeatherInfo(weatherInfo);
                
                // Cache the weather data in Firebase
                cacheWeatherData(weatherInfo);
            }
            
            @Override
            public void onError(String error) {
                showLoading(false);
                
                // Fallback to dummy data if API fails
                Toast.makeText(getContext(), 
                        "API Error: Using sample data. " + error, 
                        Toast.LENGTH_LONG).show();
                
                currentWeatherInfo = apiService.getDummyWeatherData(cityName);
                displayWeatherInfo(currentWeatherInfo);
            }
        });
    }
    
    /**
     * Load cached weather data from Firebase
     */
    private void loadCachedWeatherData() {
        String cityName = etCityName.getText().toString().trim();
        
        if (cityName.isEmpty()) {
            etCityName.setError("Please enter a city name");
            return;
        }
        
        showLoading(true);
        
        firebaseService.getWeatherCache(cityName, new FirebaseService.WeatherCacheCallback() {
            @Override
            public void onWeatherLoaded(WeatherInfo weatherInfo) {
                showLoading(false);
                
                if (weatherInfo != null) {
                    currentWeatherInfo = weatherInfo;
                    displayWeatherInfo(weatherInfo);
                    Toast.makeText(getContext(), "Loaded cached data", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), 
                            "No cached data found. Fetch fresh weather data.", 
                            Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onError(String error) {
                showLoading(false);
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    /**
     * Display weather information in the card
     * @param weatherInfo WeatherInfo object with weather data
     */
    private void displayWeatherInfo(WeatherInfo weatherInfo) {
        cardWeatherInfo.setVisibility(View.VISIBLE);
        
        // Set city name
        tvCityName.setText(weatherInfo.getCityName());
        
        // Set weather condition with emoji
        String condition = getWeatherEmoji(weatherInfo.getWeatherCondition()) + " " + 
                          weatherInfo.getWeatherCondition();
        tvWeatherCondition.setText(condition);
        
        // Set temperature
        String temp = String.format(Locale.getDefault(), "%.1f°C", weatherInfo.getTemperature());
        tvTemperature.setText(temp);
        
        // Set feels like temperature
        String feelsLike = String.format(Locale.getDefault(), 
                "Feels like: %.1f°C", weatherInfo.getFeelsLike());
        tvFeelsLike.setText(feelsLike);
        
        // Set humidity
        String humidity = "Humidity: " + weatherInfo.getHumidity() + "%";
        tvHumidity.setText(humidity);
        
        // Set workout suggestion
        tvWorkoutSuggestion.setText(weatherInfo.getWorkoutSuggestion());
        
        // Set last updated time
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        String lastUpdated = "Last updated: " + sdf.format(new Date(weatherInfo.getTimestamp()));
        tvLastUpdated.setText(lastUpdated);
    }
    
    /**
     * Cache weather data to Firebase
     * @param weatherInfo WeatherInfo object to cache
     */
    private void cacheWeatherData(WeatherInfo weatherInfo) {
        firebaseService.saveWeatherCache(weatherInfo, new FirebaseService.FirebaseCallback() {
            @Override
            public void onSuccess(String message) {
                // Silently cache - no need to notify user
            }
            
            @Override
            public void onFailure(String error) {
                // Log error but don't interrupt user flow
            }
        });
    }
    
    /**
     * Get weather emoji based on condition
     * @param condition Weather condition string
     * @return Emoji string
     */
    private String getWeatherEmoji(String condition) {
        if (condition == null) return "🌍";
        
        switch (condition.toLowerCase()) {
            case "clear":
            case "sunny":
                return "☀️";
            case "clouds":
                return "☁️";
            case "rain":
            case "drizzle":
                return "🌧️";
            case "snow":
                return "❄️";
            case "thunderstorm":
                return "⛈️";
            case "mist":
            case "fog":
                return "🌫️";
            default:
                return "🌍";
        }
    }
    
    /**
     * Show or hide loading indicator
     * @param show True to show, false to hide
     */
    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (btnGetWeather != null) {
            btnGetWeather.setEnabled(!show);
        }
        if (btnUseCachedData != null) {
            btnUseCachedData.setEnabled(!show);
        }
    }
}
