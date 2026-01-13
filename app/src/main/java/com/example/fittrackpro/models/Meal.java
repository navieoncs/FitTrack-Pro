package com.example.fittrackpro.models;

/**
 * Model class representing a Meal entry
 * Member 2 - Diet & Calorie Module
 */
public class Meal {
    private String id;
    private String foodName;
    private double calories;
    private double protein;
    private double carbs;
    private double fat;
    private double servingSizeG;
    private long timestamp;
    private String userId;

    /**
     * Default constructor required for Firebase
     */
    public Meal() {
    }

    /**
     * Constructor with all nutritional parameters
     * @param foodName Name of the food item
     * @param calories Total calories in kcal
     * @param protein Protein content in grams
     * @param carbs Carbohydrate content in grams
     * @param fat Fat content in grams
     * @param servingSizeG Serving size in grams
     */
    public Meal(String foodName, double calories, double protein, double carbs, double fat, double servingSizeG) {
        this.foodName = foodName;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.servingSizeG = servingSizeG;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public double getCalories() {
        return calories;
    }

    public void setCalories(double calories) {
        this.calories = calories;
    }

    public double getProtein() {
        return protein;
    }

    public void setProtein(double protein) {
        this.protein = protein;
    }

    public double getCarbs() {
        return carbs;
    }

    public void setCarbs(double carbs) {
        this.carbs = carbs;
    }

    public double getFat() {
        return fat;
    }

    public void setFat(double fat) {
        this.fat = fat;
    }

    public double getServingSizeG() {
        return servingSizeG;
    }

    public void setServingSizeG(double servingSizeG) {
        this.servingSizeG = servingSizeG;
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
        return "Meal{" +
                "foodName='" + foodName + '\'' +
                ", calories=" + calories +
                ", protein=" + protein +
                ", carbs=" + carbs +
                ", fat=" + fat +
                '}';
    }
}
