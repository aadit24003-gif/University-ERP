package com.universityerp.data;

import com.universityerp.model.Section;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SectionDAO {

    public boolean addSection(Section section) throws SQLException {
        String sql = "INSERT INTO sections (coursecode, term, instructorusername, schedule, location, capacity) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, section.getCourseCode());
            stmt.setString(2, section.getTerm());
            stmt.setString(3, section.getInstructorUsername());
            stmt.setString(4, section.getSchedule());
            stmt.setString(5, section.getLocation());
            stmt.setInt(6, section.getCapacity());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateSection(Section section) throws SQLException {
        String sql = "UPDATE sections SET term=?, instructorusername=?, schedule=?, location=?, capacity=? WHERE sectionid=?";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, section.getTerm());
            stmt.setString(2, section.getInstructorUsername());
            stmt.setString(3, section.getSchedule());
            stmt.setString(4, section.getLocation());
            stmt.setInt(5, section.getCapacity());
            stmt.setInt(6, section.getSectionId());
            return stmt.executeUpdate() > 0;
        }
    }

    // --- NEW: DELETE SECTION ---
    public boolean deleteSection(int sectionId) throws SQLException {
        String sql = "DELETE FROM sections WHERE sectionid=?";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean assignInstructor(int sectionId, String instructorUsername) throws SQLException {
        String sql = "UPDATE sections SET instructorusername = ? WHERE sectionid = ?";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, instructorUsername);
            stmt.setInt(2, sectionId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<String[]> getAllSectionsWithDetails() throws SQLException {
        String sql = "SELECT s.sectionid, s.coursecode, c.title, s.instructorusername, s.schedule, s.location, s.capacity, s.term " +
                     "FROM sections s JOIN courses c ON s.coursecode = c.code ORDER BY s.coursecode";
        List<String[]> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    String.valueOf(rs.getInt("sectionid")), rs.getString("coursecode"),
                    rs.getString("title"), rs.getString("instructorusername"),
                    rs.getString("schedule"), rs.getString("location"),
                    String.valueOf(rs.getInt("capacity")), rs.getString("term")
                });
            }
        }
        return list;
    }
    
    public Section getSectionById(int sectionId) throws SQLException {
        String sql = "SELECT * FROM sections WHERE sectionid = ?";
        try (Connection conn = DatabaseConnection.getConnection("erp"); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            try(ResultSet rs = stmt.executeQuery()) { if(rs.next()) return mapResultSetToSection(rs); }
        } return null;
    }
    
    public List<Section> getSectionsByInstructor(String username) throws SQLException {
        String sql = "SELECT * FROM sections WHERE instructorusername = ?";
        List<Section> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection("erp"); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try(ResultSet rs = stmt.executeQuery()) { while(rs.next()) list.add(mapResultSetToSection(rs)); }
        } return list;
    }
    
    public List<Section> getSectionsByCourseCode(String courseCode) throws SQLException {
        String sql = "SELECT * FROM sections WHERE coursecode = ?";
        List<Section> sections = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection("erp"); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, courseCode);
            try (ResultSet rs = stmt.executeQuery()) { while (rs.next()) sections.add(mapResultSetToSection(rs)); }
        } return sections;
    }

    private Section mapResultSetToSection(ResultSet rs) throws SQLException {
        return new Section(rs.getInt("sectionid"), rs.getString("coursecode"), rs.getString("term"), rs.getString("instructorusername"), rs.getString("schedule"), rs.getString("location"), rs.getInt("capacity"));
    }
}