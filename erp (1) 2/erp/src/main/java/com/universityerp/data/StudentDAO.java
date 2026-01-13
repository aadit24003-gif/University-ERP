package com.universityerp.data;

import com.universityerp.model.Student;
import java.sql.*;

public class StudentDAO {
    public boolean addStudentProfile(Student student) throws SQLException {
        // Links user_id from Auth DB to students table
        String sql = "INSERT INTO students (user_id, roll_no, program, year) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, student.getId());
            stmt.setString(2, "S" + student.getId()); // Simple roll number generation
            stmt.setString(3, student.getMajor());
            stmt.setInt(4, student.getYear());
            return stmt.executeUpdate() > 0;
        }
    }
}