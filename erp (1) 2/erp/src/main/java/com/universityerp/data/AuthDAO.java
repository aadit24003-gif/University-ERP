package com.universityerp.data;

import com.universityerp.model.User;
import java.sql.*;

public class AuthDAO {

    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT userid, username, passwordhash, role FROM usersauth WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection("auth");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("userid"),
                        rs.getString("username"),
                        rs.getString("passwordhash"),
                        rs.getString("role")
                    );
                }
            }
        }
        return null;
    }

    // CRITICAL CHANGE: Returns int (the new User ID), not boolean
    public int addUser(User user) throws SQLException {
        String sql = "INSERT INTO usersauth (username, passwordhash, role) VALUES (?, ?, ?)";
        // Request Generated Keys
        try (Connection conn = DatabaseConnection.getConnection("auth");
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getRole());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1); // Return the new ID
                    }
                }
            }
            return -1; // Failed
        }
    }

    public boolean updatePassword(int userId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE usersauth SET passwordhash = ? WHERE userid = ?";
        try (Connection conn = DatabaseConnection.getConnection("auth");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newPasswordHash);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }
}