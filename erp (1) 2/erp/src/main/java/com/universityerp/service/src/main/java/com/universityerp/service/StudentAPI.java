package edu.univ.erp.service;

import java.sql.*;
import edu.univ.erp.util.TranscriptExporter;

public class StudentAPI {

    private final Connection conn;
    private final EnrollmentValidator validator;

    public StudentAPI(Connection conn) {
        this.conn = conn;
        this.validator = new EnrollmentValidator(conn);
    }

    public String registerSection(int studentId, int sectionId, boolean maintenanceOn) {
        try {
            AccessControl.requireStudentSelf(studentId);

            if (!AccessControl.allowWrite(maintenanceOn))
                return "Maintenance ON – cannot register.";

            if (validator.isDuplicate(studentId, sectionId))
                return "Already registered.";

            if (validator.isSectionFull(sectionId))
                return "Section full.";

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO enrollments(student_id, section_id, status) VALUES(?,?,?)"
            );
            ps.setInt(1, studentId);
            ps.setInt(2, sectionId);
            ps.setString(3, "ENROLLED");
            ps.executeUpdate();

            return "Registration successful";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public String dropSection(int studentId, int sectionId, boolean maintenanceOn) {
        try {
            AccessControl.requireStudentSelf(studentId);
            if (!AccessControl.allowWrite(maintenanceOn))
                return "Maintenance ON – cannot drop.";

            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM enrollments WHERE student_id=? AND section_id=?"
            );
            ps.setInt(1, studentId);
            ps.setInt(2, sectionId);
            int rows = ps.executeUpdate();

            return rows > 0 ? "Dropped successfully" : "Not registered.";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public void exportTranscript(int studentId, String path) {
        try {
            AccessControl.requireStudentSelf(studentId);

            PreparedStatement ps = conn.prepareStatement(
                "SELECT c.code, c.title, g.final_grade " +
                "FROM grades g " +
                "JOIN enrollments e ON e.id=g.enrollment_id " +
                "JOIN sections s ON s.id=e.section_id " +
                "JOIN courses c ON c.id=s.course_id " +
                "WHERE e.student_id=?"
            );
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder("Course,Title,Final Grade\n");
            while (rs.next()) {
                sb.append(rs.getString(1)).append(",")
                  .append(rs.getString(2)).append(",")
                  .append(rs.getDouble(3)).append("\n");
            }

            TranscriptExporter.exportCsv(path, sb.toString());

        } catch (Exception e) {
            System.out.println("Transcript export error: " + e.getMessage());
        }
    }
}
