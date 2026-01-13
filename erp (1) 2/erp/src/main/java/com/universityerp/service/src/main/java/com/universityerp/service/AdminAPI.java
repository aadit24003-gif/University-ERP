package edu.univ.erp.service;

import java.sql.*;

public class AdminAPI {

    private final Connection authDb;
    private final Connection erpDb;

    public AdminAPI(Connection authDb, Connection erpDb) {
        this.authDb = authDb;
        this.erpDb = erpDb;
    }

    public String createUser(String username, String pass, String role) {
        try {
            AccessControl.requireAdmin();

            PreparedStatement ps = authDb.prepareStatement(
                "INSERT INTO users_auth(username, role, password_hash) VALUES(?,?,?)",
                Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, username);
            ps.setString(2, role);
            ps.setString(3, BCryptHasher.hash(pass));
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            int userId = rs.getInt(1);

            if (role.equals("STUDENT")) {
                PreparedStatement s = erpDb.prepareStatement(
                    "INSERT INTO students(user_id, roll_no, year, program) " +
                    "VALUES(?,?,?,?)"
                );
                s.setInt(1, userId);
                s.setString(2, username + "_ROLL");
                s.setInt(3, 1);
                s.setString(4, "B.Tech");
                s.executeUpdate();
            }

            if (role.equals("INSTRUCTOR")) {
                PreparedStatement i = erpDb.prepareStatement(
                    "INSERT INTO instructors(user_id, department) VALUES(?,?)"
                );
                i.setInt(1, userId);
                i.setString(2, "CSE");
                i.executeUpdate();
            }

            return "User created with ID " + userId;
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
