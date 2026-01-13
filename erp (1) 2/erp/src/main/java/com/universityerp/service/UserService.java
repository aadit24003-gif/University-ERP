package com.universityerp.service;

import com.universityerp.data.AuthDAO;
import com.universityerp.data.InstructorDAO;
import com.universityerp.data.StudentDAO;
import com.universityerp.model.Instructor;
import com.universityerp.model.Student;
import com.universityerp.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

public class UserService {
    private AuthDAO authDAO;
    private StudentDAO studentDAO;
    private InstructorDAO instructorDAO;

    public UserService() {
        this.authDAO = new AuthDAO();
        this.studentDAO = new StudentDAO();
        this.instructorDAO = new InstructorDAO();
    }

    public User authenticate(String username, String plainTextPassword) throws SQLException {
        // Database might return "admin" even if you typed "Admin" (case-insensitive SQL)
        User user = authDAO.getUserByUsername(username);
        
        if (user != null) {
            // 1. Enforce Case Sensitivity for Username
            if (!user.getUsername().equals(username)) {
                return null; // Reject if case doesn't match exactly
            }

            // 2. Verify Password (BCrypt is already case-sensitive)
            if (BCrypt.checkpw(plainTextPassword, user.getPasswordHash())) {
                return user;
            }
        }
        return null;
    }

    public void registerUserFull(String username, String plainPassword, String role, String extraInfo) throws SQLException {
        String hashed = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        User user = new User(0, username, hashed, role);

        int newUserId = authDAO.addUser(user);
        if (newUserId == -1) throw new SQLException("Failed to create Auth user");

        if (role.equalsIgnoreCase("student")) {
            Student s = new Student(newUserId, username, hashed, role, "First", "Last", "email", extraInfo, 2024);
            studentDAO.addStudentProfile(s);
        } else if (role.equalsIgnoreCase("instructor")) {
            Instructor i = new Instructor(newUserId, username, hashed, role, "First", "Last", "email", extraInfo);
            instructorDAO.addInstructorProfile(i);
        }
    }

    public boolean changePassword(int userId, String newPlainTextPassword) throws SQLException {
        String hashed = BCrypt.hashpw(newPlainTextPassword, BCrypt.gensalt());
        return authDAO.updatePassword(userId, hashed);
    }
}