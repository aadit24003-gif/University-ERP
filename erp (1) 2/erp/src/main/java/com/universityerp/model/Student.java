package com.universityerp.model;

public class Student extends User {
    private String firstName;
    private String lastName;
    private String email;
    private String major;
    private int year;

    public Student(int id, String username, String passwordHash, String role,
                   String firstName, String lastName, String email, String major, int year) {
        super(id, username, passwordHash, role);
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.major = major;
        this.year = year;
    }

    // Getters
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public String getEmail()     { return email; }
    public String getMajor()     { return major; }
    public int getYear()         { return year; }

    // Setters
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName)   { this.lastName = lastName; }
    public void setEmail(String email)         { this.email = email; }
    public void setMajor(String major)         { this.major = major; }
    public void setYear(int year)              { this.year = year; }

    @Override
    public String toString() {
        return "Student{" + super.toString() +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", major='" + major + '\'' +
                ", year=" + year +
                '}';
    }
}
