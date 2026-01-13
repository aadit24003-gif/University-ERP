package edu.univ.erp.service;

import java.sql.*;

public class InstructorAPI {

    private final Connection conn;
    private final GradeCalculator calculator;

    public InstructorAPI(Connection conn) {
        this.conn = conn;
        this.calculator = new GradeCalculator(conn);
    }

    public String enterScore(int instructorId, int sectionId, int enrollmentId,
                             String component, double score, boolean maintenanceOn) {
        try {
            AccessControl.requireInstructorOf(instructorId);

            if (!AccessControl.allowWrite(maintenanceOn))
                return "Read-only due to maintenance.";

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO grades(enrollment_id, component, score) VALUES(?,?,?)"
            );
            ps.setInt(1, enrollmentId);
            ps.setString(2, component);
            ps.setDouble(3, score);
            ps.executeUpdate();

            return "Score added";

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public double computeFinal(int enrollmentId) {
        return calculator.computeFinal(enrollmentId);
    }
}
