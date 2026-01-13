package com.universityerp.data;

import com.universityerp.model.Instructor;
import java.sql.*;

public class InstructorDAO {
    public boolean addInstructorProfile(Instructor instructor) throws SQLException {
        String sql = "INSERT INTO instructors (user_id, department) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, instructor.getId());
            stmt.setString(2, instructor.getDepartment());
            return stmt.executeUpdate() > 0;
        }
    }
}