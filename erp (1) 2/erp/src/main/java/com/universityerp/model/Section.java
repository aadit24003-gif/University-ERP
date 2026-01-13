package com.universityerp.model;

public class Section {
    private int sectionId;           // Unique ID for this section
    private String courseCode;       // Links to Course (e.g. "CS101")
    private String term;             // e.g. "Fall 2024"
    private String instructorUsername; // Assigned instructor's username
    private String schedule;         // e.g. "Mon/Wed 10:00-11:15"
    private String location;         // e.g. "Room 205"
    private int capacity;            // Max students

    public Section(int sectionId, String courseCode, String term,
                   String instructorUsername, String schedule,
                   String location, int capacity) {
        this.sectionId = sectionId;
        this.courseCode = courseCode;
        this.term = term;
        this.instructorUsername = instructorUsername;
        this.schedule = schedule;
        this.location = location;
        this.capacity = capacity;
    }

    // Getters
    public int getSectionId() { return sectionId; }
    public String getCourseCode() { return courseCode; }
    public String getTerm() { return term; }
    public String getInstructorUsername() { return instructorUsername; }
    public String getSchedule() { return schedule; }
    public String getLocation() { return location; }
    public int getCapacity() { return capacity; }

    // Setters
    public void setSectionId(int sectionId) { this.sectionId = sectionId; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public void setTerm(String term) { this.term = term; }
    public void setInstructorUsername(String instructorUsername) { this.instructorUsername = instructorUsername; }
    public void setSchedule(String schedule) { this.schedule = schedule; }
    public void setLocation(String location) { this.location = location; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    @Override
    public String toString() {
        return "Section{sectionId=" + sectionId +
                ", courseCode='" + courseCode + '\'' +
                ", term='" + term + '\'' +
                ", instructorUsername='" + instructorUsername + '\'' +
                ", schedule='" + schedule + '\'' +
                ", location='" + location + '\'' +
                ", capacity=" + capacity +
                '}';
    }
}
