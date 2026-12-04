package com.cybercrime.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central place that opens a JDBC connection to the MySQL database.
 *
 * IMPORTANT - EDIT THESE THREE CONSTANTS to match your local MySQL setup
 * before running the application.
 */
public class DBConnection {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/cybercrime_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "your_mysql_password";

    private static Connection connection;

    private DBConnection() {
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Loads the driver (only required for very old JDBC versions,
                // kept here for compatibility / clarity)
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                    "MySQL JDBC driver not found. Add mysql-connector-j-x.x.x.jar to the build path.", e);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Could not connect to database. Check DB_URL / DB_USER / DB_PASSWORD in DBConnection.java", e);
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
