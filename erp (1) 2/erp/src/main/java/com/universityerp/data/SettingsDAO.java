package com.universityerp.data;

import java.sql.*;

public class SettingsDAO {
    
    public boolean isMaintenanceModeOn() throws SQLException {
        String sql = "SELECT setting_value FROM settings WHERE setting_key = 'maintenance'";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return "true".equalsIgnoreCase(rs.getString("setting_value"));
            }
        }
        return false; // Default to false if not found
    }

    public void setMaintenanceMode(boolean isOn) throws SQLException {
        String sql = "REPLACE INTO settings (setting_key, setting_value) VALUES ('maintenance', ?)";
        try (Connection conn = DatabaseConnection.getConnection("erp");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, isOn ? "true" : "false");
            stmt.executeUpdate();
        }
    }
}