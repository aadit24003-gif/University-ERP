package com.universityerp.service;

import java.sql.*;

public class EnrollmentValidator {

    private final Connection conn;

    public EnrollmentValidator(Connection conn) {
        this.conn = conn;
    }

    public boolean isDuplicate(int studentId, int sectionId) throws Exception {
        PreparedStatement ps = conn.prepareStatement(
            "SELECT * FROM enrollments WHERE student_id=? AND section_id=?"
        );
        ps.setInt(1, studentId);
        ps.setInt(2, sectionId);
        return ps.executeQuery().next();
    }

    public boolean isSectionFull(int sectionId) throws Exception {
        PreparedStatement ps1 = conn.prepareStatement(
            "SELECT capacity FROM sections WHERE id=?"
        );
        ps1.setInt(1, sectionId);
        ResultSet rsCap = ps1.executeQuery();
        rsCap.next();
        int capacity = rsCap.getInt("capacity");

        PreparedStatement ps2 = conn.prepareStatement(
            "SELECT COUNT(*) AS c FROM enrollments WHERE section_id=?"
        );
        ps2.setInt(1, sectionId);
        ResultSet rsCount = ps2.executeQuery();
        rsCount.next();
        int enrolled = rsCount.getInt("c");

        return enrolled >= capacity;
    }
}
