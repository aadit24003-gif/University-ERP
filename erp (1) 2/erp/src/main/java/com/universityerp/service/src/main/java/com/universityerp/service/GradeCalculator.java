package com.universityerp.service;

import java.sql.*;

public class GradeCalculator {

    private final Connection conn;

    public GradeCalculator(Connection conn) {
        this.conn = conn;
    }

    public double computeFinal(int enrollmentId) {
        double quiz = 0, mid = 0, end = 0;

        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT component, score FROM grades WHERE enrollment_id=?"
            );
            ps.setInt(1, enrollmentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String c = rs.getString("component").toLowerCase();
                if (c.equals("quiz")) quiz = rs.getDouble("score");
                if (c.equals("mid")) mid = rs.getDouble("score");
                if (c.equals("end")) end = rs.getDouble("score");
            }

            double finalGrade = (quiz * 0.2) + (mid * 0.3) + (end * 0.5);

            PreparedStatement upd = conn.prepareStatement(
                "UPDATE grades SET final_grade=? WHERE enrollment_id=?"
            );
            upd.setDouble(1, finalGrade);
            upd.setInt(2, enrollmentId);
            upd.executeUpdate();

            return finalGrade;

        } catch (Exception e) {
            System.out.println("Error computing grade: " + e.getMessage());
            return 0;
        }
    }
}
