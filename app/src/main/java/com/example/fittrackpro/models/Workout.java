package com.example.fittrackpro.models;

/**
 * Model class representing a Workout entry
 * Member 1 - Workout Tracking Module
 */
public class Workout {
    private String id;
    private String workoutName;
    private int sets;
    private int reps;
    private double caloriesBurned;
    private long timestamp;
    private String userId;

    /**
     * Default constructor required for Firebase
     */
    public Workout() {
    }

    /**
     * Constructor with all parameters
     * @param workoutName Name of the workout (e.g., "Push-ups", "Running")
     * @param sets Number of sets performed
     * @param reps Number of repetitions per set
     * @param caloriesBurned Estimated calories burned during the workout
     */
    public Workout(String workoutName, int sets, int reps, double caloriesBurned) {
        this.workoutName = workoutName;
        this.sets = sets;
        this.reps = reps;
        this.caloriesBurned = caloriesBurned;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getWorkoutName() {
        return workoutName;
    }

    public void setWorkoutName(String workoutName) {
        this.workoutName = workoutName;
    }

    public int getSets() {
        return sets;
    }

    public void setSets(int sets) {
        this.sets = sets;
    }

    public int getReps() {
        return reps;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }

    public double getCaloriesBurned() {
        return caloriesBurned;
    }

    public void setCaloriesBurned(double caloriesBurned) {
        this.caloriesBurned = caloriesBurned;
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
        return "Workout{" +
                "workoutName='" + workoutName + '\'' +
                ", sets=" + sets +
                ", reps=" + reps +
                ", caloriesBurned=" + caloriesBurned +
                '}';
    }
}
