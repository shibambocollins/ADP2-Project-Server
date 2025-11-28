package za.ac.cput.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 *
 */
public class DBConnection {

    public static Connection getConnection() throws SQLException {
        String DB_URL = "jdbc:derby://localhost:1527/StudentsDB; create=true";
        String DB_USERNAME = "app";
        String DB_PASSWORD = "app";

        Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
        return conn;
    }
    
    //testing DB connection 
    /*public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("Database connected successfully!");
            }
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
    }*/

}
