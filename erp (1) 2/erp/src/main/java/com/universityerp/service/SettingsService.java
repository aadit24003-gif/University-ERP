package com.universityerp.service;

import com.universityerp.data.SettingsDAO;
import java.sql.SQLException;

public class SettingsService {
    private SettingsDAO settingsDAO;

    public SettingsService() {
        this.settingsDAO = new SettingsDAO();
    }

    public boolean isMaintenanceOn() {
        try {
            return settingsDAO.isMaintenanceModeOn();
        } catch (SQLException e) {
            e.printStackTrace();
            return false; // Default safe
        }
    }

    public void setMaintenance(boolean isOn) throws SQLException {
        settingsDAO.setMaintenanceMode(isOn);
    }
}