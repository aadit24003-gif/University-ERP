package com.universityerp.model;

public class Grade {
    private int gradeId;
    private int enrollmentId; // Links to Enrollment
    private String component; // e.g., "Quiz 1", "Midterm"
    private double score;     // The score obtained
    private double maxScore;  // Max possible score (optional but useful)

    public Grade(int gradeId, int enrollmentId, String component, double score) {
        this.gradeId = gradeId;
        this.enrollmentId = enrollmentId;
        this.component = component;
        this.score = score;
    }

    // Getters and Setters
    public int getGradeId() { return gradeId; }
    public int getEnrollmentId() { return enrollmentId; }
    public String getComponent() { return component; }
    public double getScore() { return score; }
    
    public void setScore(double score) { this.score = score; }

    @Override
    public String toString() {
        return component + ": " + score;
    }
}