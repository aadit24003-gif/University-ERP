package com.universityerp.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

public class DatabaseConnection {
    private static Properties properties = new Properties();

    static {
        // Loads config when class is first used
        // UPDATE: This now looks for the file in the SAME package (com.universityerp.data)
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IOException("db.properties file not found. Make sure it is in 'com.universityerp.data' package.");
            }
            properties.load(in);
        } catch (IOException e) {
            e.printStackTrace(); // Print the error to the console so you can see it
            throw new RuntimeException("Could not load database configuration: " + e.getMessage());
        }
    }

    public static Connection getConnection(String dbKey) throws SQLException {
        // dbKey is either "auth" or "erp"
        String url = properties.getProperty(dbKey + ".url");
        String user = properties.getProperty(dbKey + ".user");
        String pass = properties.getProperty(dbKey + ".password");
        
        if (url == null) {
            throw new SQLException("Database URL not found for key: " + dbKey);
        }
        
        return DriverManager.getConnection(url, user, pass);
    }
}