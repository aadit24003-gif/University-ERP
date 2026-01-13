package com.universityerp.model;

public class Instructor extends User {
    private String firstName;
    private String lastName;
    private String email;
    private String department;

    public Instructor(int id, String username, String passwordHash, String role,
                      String firstName, String lastName, String email, String department) {
        super(id, username, passwordHash, role);
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.department = department;
    }

    // Getters
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public String getEmail()     { return email; }
    public String getDepartment() { return department; }

    // Setters
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName)   { this.lastName = lastName; }
    public void setEmail(String email)         { this.email = email; }
    public void setDepartment(String department) { this.department = department; }

    @Override
    public String toString() {
        return "Instructor{" + super.toString() +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", department='" + department + '\'' +
                '}';
    }
}
