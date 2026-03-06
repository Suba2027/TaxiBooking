package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL      = "jdbc:mysql://localhost:3306/calltaxi";
    private static final String USER     = "root";       // your MySQL username
    private static final String PASSWORD = "root"; // your MySQL password

    private static Connection connection = null;

    // Singleton — only one connection throughout the app
    public static Connection getConnection() {
        if (connection == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");  // ← ADD THIS LINE
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Database connected successfully.");
            } catch (ClassNotFoundException e) {
                System.out.println("Driver not found: " + e.getMessage());  // JAR missing
            } catch (SQLException e) {
                System.out.println("Connection failed: " + e.getMessage()); // Wrong credentials
            }
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}