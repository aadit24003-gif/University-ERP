package com.universityerp.model;

public class Course {
    private String courseCode;   // e.g. "CS101"
    private String courseName;   // e.g. "Intro to Computer Science"
    private String department;   // e.g. "Computer Science"
    private int credits;         // Credit hours
    private String description;  // Optional course description

    public Course(String courseCode, String courseName, String department,
                  int credits, String description) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.department = department;
        this.credits = credits;
        this.description = description;
    }

    // Getters
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public String getDepartment() { return department; }
    public int getCredits()       { return credits; }
    public String getDescription(){ return description; }

    // Setters
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public void setDepartment(String department) { this.department = department; }
    public void setCredits(int credits)          { this.credits = credits; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "Course{courseCode='" + courseCode + '\'' +
                ", courseName='" + courseName + '\'' +
                ", department='" + department + '\'' +
                ", credits=" + credits +
                ", description='" + description + '\'' +
                '}';
    }
}
