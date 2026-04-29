package com.example.cashman;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnector {

    private static final String URL = "jdbc:mysql://localhost:3306/treasury_db";
    private static final String USER = "root"; // 🔁 Replace with your DB username
    private static final String PASSWORD = "Phumi@20"; // 🔁 Replace with your DB password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}