package com.pramod.inventory.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:sqlite:inventory.db"; // creates inventory.db in project root

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}
