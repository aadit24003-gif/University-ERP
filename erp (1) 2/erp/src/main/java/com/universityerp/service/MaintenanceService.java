package edu.univ.erp.service;

import java.sql.*;

public class MaintenanceService {

    private final Connection conn;

    public MaintenanceService(Connection conn) {
        this.conn = conn;
    }

    public boolean isOn() {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT value FROM settings WHERE `key`='maintenance'"
            );
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("value").equalsIgnoreCase("true");
            }
        } catch (Exception e) {
            System.out.println("Maintenance check error: " + e.getMessage());
        }
        return false;
    }

    public void toggle() {
        boolean now = isOn();
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE settings SET value=? WHERE `key`='maintenance'"
            );
            ps.setString(1, now ? "false" : "true");
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error toggling maintenance: " + e.getMessage());
        }
    }
}

