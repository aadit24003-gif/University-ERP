package com.universityerp.data;

import com.universityerp.model.Course;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    public boolean addCourse(Course course) throws SQLException {
        String sql = "INSERT INTO courses (code, title, department, credits, description) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, course.getCourseCode());
            stmt.setString(2, course.getCourseName());
            stmt.setString(3, course.getDepartment());
            stmt.setInt(4, course.getCredits());
            stmt.setString(5, course.getDescription());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateCourse(Course course) throws SQLException {
        String sql = "UPDATE courses SET title=?, department=?, credits=?, description=? WHERE code=?";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, course.getCourseName());
            stmt.setString(2, course.getDepartment());
            stmt.setInt(3, course.getCredits());
            stmt.setString(4, course.getDescription());
            stmt.setString(5, course.getCourseCode());
            return stmt.executeUpdate() > 0;
        }
    }

    // --- NEW: DELETE COURSE ---
    public boolean deleteCourse(String code) throws SQLException {
        String sql = "DELETE FROM courses WHERE code=?";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Course> getAllCourses() throws SQLException {
        String sql = "SELECT * FROM courses";
        List<Course> courses = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                courses.add(new Course(
                    rs.getString("code"), rs.getString("title"), rs.getString("department"),
                    rs.getInt("credits"), rs.getString("description")
                ));
            }
        }
        return courses;
    }
    
    public Course getCourseByCode(String code) throws SQLException {
        String sql = "SELECT * FROM courses WHERE code = ?";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            try(ResultSet rs = stmt.executeQuery()){
                if(rs.next()) return new Course(rs.getString("code"), rs.getString("title"), rs.getString("department"), rs.getInt("credits"), rs.getString("description"));
            }
        }
        return null;
    }
}