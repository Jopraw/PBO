package id.ac.kampus.tiket.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    // Kredensial diisolasi di sini (dalam praktiknya bisa menggunakan file .properties)
    private static final String URL = "jdbc:mysql://localhost:3306/db_tiket_bus";
    private static final String USERNAME = "root";
    private static final String PASSWORD = ""; 

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}