package com.example.fittrackpro.models;

/**
 * Model class representing Weather Information
 * Member 3 - Weather-Based Workout Suggestion Module
 */
public class WeatherInfo {
    private String id;
    private String cityName;
    private String weatherCondition;
    private String weatherDescription;
    private double temperature;
    private double feelsLike;
    private int humidity;
    private String workoutSuggestion;
    private long timestamp;
    private String userId;

    /**
     * Default constructor required for Firebase
     */
    public WeatherInfo() {
    }

    /**
     * Constructor with essential weather parameters
     * @param cityName Name of the city
     * @param weatherCondition Main weather condition (e.g., "Clear", "Rain")
     * @param weatherDescription Detailed weather description
     * @param temperature Current temperature in Celsius
     * @param humidity Humidity percentage
     */
    public WeatherInfo(String cityName, String weatherCondition, String weatherDescription, 
                       double temperature, int humidity) {
        this.cityName = cityName;
        this.weatherCondition = weatherCondition;
        this.weatherDescription = weatherDescription;
        this.temperature = temperature;
        this.humidity = humidity;
        this.timestamp = System.currentTimeMillis();
        this.workoutSuggestion = generateWorkoutSuggestion(weatherCondition);
    }

    /**
     * Generate workout suggestion based on weather condition
     * @param condition Current weather condition
     * @return Workout suggestion string
     */
    private String generateWorkoutSuggestion(String condition) {
        if (condition == null) return "Check weather for suggestions";
        
        switch (condition.toLowerCase()) {
            case "clear":
            case "sunny":
                return "🌞 Outdoor Workout Recommended! Great day for running or cycling.";
            case "clouds":
                return "☁️ Perfect for Outdoor Exercise! Comfortable temperature.";
            case "rain":
            case "drizzle":
                return "🌧️ Indoor Workout Recommended! Try gym exercises or yoga.";
            case "snow":
                return "❄️ Indoor Cardio Recommended! Stay warm and active indoors.";
            case "thunderstorm":
                return "⚡ Stay Indoors! Perfect time for strength training.";
            default:
                return "Check conditions and plan your workout accordingly.";
        }
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getWeatherCondition() {
        return weatherCondition;
    }

    public void setWeatherCondition(String weatherCondition) {
        this.weatherCondition = weatherCondition;
        this.workoutSuggestion = generateWorkoutSuggestion(weatherCondition);
    }

    public String getWeatherDescription() {
        return weatherDescription;
    }

    public void setWeatherDescription(String weatherDescription) {
        this.weatherDescription = weatherDescription;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getFeelsLike() {
        return feelsLike;
    }

    public void setFeelsLike(double feelsLike) {
        this.feelsLike = feelsLike;
    }

    public int getHumidity() {
        return humidity;
    }

    public void setHumidity(int humidity) {
        this.humidity = humidity;
    }

    public String getWorkoutSuggestion() {
        return workoutSuggestion;
    }

    public void setWorkoutSuggestion(String workoutSuggestion) {
        this.workoutSuggestion = workoutSuggestion;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "WeatherInfo{" +
                "cityName='" + cityName + '\'' +
                ", weatherCondition='" + weatherCondition + '\'' +
                ", temperature=" + temperature +
                ", humidity=" + humidity +
                '}';
    }
}
