package com.universityerp.data;

import com.universityerp.model.Grade;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GradeDAO {

    public boolean addGrade(Grade grade) throws SQLException {
        String sql = "INSERT INTO grades (enrollmentid, component, score) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, grade.getEnrollmentId());
            stmt.setString(2, grade.getComponent());
            stmt.setDouble(3, grade.getScore());
            return stmt.executeUpdate() > 0;
        }
    }

    // --- NEW: Get all scores for a section (For Instructor Stats) ---
    public List<Double> getScoresBySection(int sectionId) throws SQLException {
        String sql = "SELECT g.score FROM grades g " +
                     "JOIN enrollments e ON g.enrollmentid = e.enrollid " +
                     "WHERE e.sectionid = ?";
        List<Double> scores = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    scores.add(rs.getDouble("score"));
                }
            }
        }
        return scores;
    }

    // --- NEW: Get full transcript data (For Student Export) ---
    // Returns: {CourseCode, Title, Term, Component, Score}
    public List<String[]> getTranscriptData(int studentId) throws SQLException {
        String sql = "SELECT c.code, c.title, s.term, g.component, g.score " +
                     "FROM grades g " +
                     "JOIN enrollments e ON g.enrollmentid = e.enrollid " +
                     "JOIN sections s ON e.sectionid = s.sectionid " +
                     "JOIN courses c ON s.coursecode = c.code " +
                     "WHERE e.studentid = ? " +
                     "ORDER BY s.term, c.code";
        
        List<String[]> transcript = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transcript.add(new String[]{
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getString("term"),
                        rs.getString("component"),
                        String.valueOf(rs.getDouble("score"))
                    });
                }
            }
        }
        return transcript;
    }
}
