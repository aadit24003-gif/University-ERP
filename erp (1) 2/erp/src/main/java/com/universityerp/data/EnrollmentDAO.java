package com.universityerp.data;

import com.universityerp.model.Enrollment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {

    public boolean addEnrollment(Enrollment enrollment) throws SQLException {
        String sql = "INSERT INTO enrollments (studentid, sectionid, status) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollment.getStudentId());
            stmt.setInt(2, enrollment.getSectionId());
            stmt.setString(3, enrollment.getStatus());
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Enrollment> getEnrollmentsByStudentId(int studentId) throws SQLException {
        String sql = "SELECT enrollid, studentid, sectionid, status FROM enrollments WHERE studentid = ?";
        List<Enrollment> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Enrollment(rs.getInt("enrollid"), rs.getInt("studentid"), rs.getInt("sectionid"), rs.getString("status")));
                }
            }
        }
        return list;
    }

    public boolean updateEnrollmentStatus(int enrollmentId, String newStatus) throws SQLException {
        String sql = "UPDATE enrollments SET status = ? WHERE enrollid = ?";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, enrollmentId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean isEnrolled(int studentId, int sectionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE studentid = ? AND sectionid = ? AND status = 'active'";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public int getEnrollmentCountForSection(int sectionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE sectionid = ? AND status = 'active'";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    
    public List<String[]> getEnrolledStudents(int sectionId) throws SQLException {
        String sql = "SELECT e.enrollid, u.username, s.roll_no " +
                     "FROM erpdb.enrollments e " +
                     "JOIN erpdb.students s ON e.studentid = s.user_id " +
                     "JOIN authdb.usersauth u ON s.user_id = u.userid " +
                     "WHERE e.sectionid = ? AND e.status = 'active'";
        List<String[]> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        String.valueOf(rs.getInt("enrollid")),
                        rs.getString("username"),
                        rs.getString("roll_no")
                    });
                }
            }
        }
        return list;
    }

    // --- NEW: Fetch full schedule details for the Student Dashboard ---
    // Returns: {SectionID, CourseCode, Title, Schedule, Location, Status}
    public List<String[]> getStudentRegisteredSections(int studentId) throws SQLException {
        String sql = "SELECT s.sectionid, s.coursecode, c.title, s.schedule, s.location, e.status " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.sectionid = s.sectionid " +
                     "JOIN courses c ON s.coursecode = c.code " +
                     "WHERE e.studentid = ? AND e.status = 'active'";
        
        List<String[]> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        String.valueOf(rs.getInt("sectionid")),
                        rs.getString("coursecode"),
                        rs.getString("title"),
                        rs.getString("schedule"),
                        rs.getString("location"),
                        rs.getString("status")
                    });
                }
            }
        }
        return list;
    }
   
   // UPDATED: Now returns raw average score, NOT letter grade
   public List<String[]> getStudentGradesForTranscript(int studentId) throws Exception {

    List<String[]> list = new ArrayList<>();
    Connection conn = DatabaseConnection.getConnection("erp");

    String q = """
        SELECT c.title, c.code, c.credits, 
               AVG(g.score) as finalScore
        FROM grades g
        JOIN enrollments e ON g.enrollmentid = e.enrollid
        JOIN sections s ON e.sectionid = s.sectionid
        JOIN courses c ON s.coursecode = c.code
        WHERE e.studentid = ?
        GROUP BY c.title, c.code, c.credits
        ORDER BY c.code;
    """;

    PreparedStatement ps = conn.prepareStatement(q);
    ps.setInt(1, studentId);

    ResultSet rs = ps.executeQuery();
    while (rs.next()) {
        list.add(new String[]{
            rs.getString("title"),
            rs.getString("code"),
            rs.getString("credits"),
            String.valueOf(rs.getDouble("finalScore")) // Raw score
        });
    }

    return list;
}
}