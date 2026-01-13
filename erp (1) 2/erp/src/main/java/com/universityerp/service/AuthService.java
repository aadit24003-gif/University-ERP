package com.universityerp.service;

import java.sql.*;

public class AuthService {

    private final Connection conn;

    public AuthService(Connection conn) {
        this.conn = conn;
    }

    public int login(String username, String password) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id, password_hash, role FROM users_auth WHERE username=?"
            );
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return -1;

            String hash = rs.getString("password_hash");
            if (!BCryptHasher.verify(password, hash)) return -1;

            int uid = rs.getInt("id");
            String role = rs.getString("role");

            AccessControl.setSession(uid, role);
            return uid;

        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
            return -1;
        }
    }
}
