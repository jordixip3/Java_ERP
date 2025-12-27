package com.antigravity.erp.dao;

import java.io.IOException;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import javax.swing.JOptionPane;

public class DBConnection {
    private Connection connection;
    private String url;
    private String username;
    private String password;
    private static DBConnection instance;

    private DBConnection() {
        try {
            // Load config
            Properties prop = new Properties();
            try (InputStream input = new FileInputStream("src/main/resources/config.properties")) {
                prop.load(input);
                this.url = prop.getProperty("db.url");
                this.username = prop.getProperty("db.user");
                this.password = prop.getProperty("db.password");
            } catch (Exception ex) {
                System.out.println("Config file not found, using defaults. Error: " + ex.getMessage());
            }

            // Ensure driver is loaded
            Class.forName("com.mysql.cj.jdbc.Driver");

            // 1. Check if DB exists, create if not
            String serverUrl = url.substring(0, url.lastIndexOf("/"));
            String dbName = url.substring(url.lastIndexOf("/") + 1);

            try (Connection setupConn = DriverManager.getConnection(serverUrl, username, password);
                    Statement stmt = setupConn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName);
            }

            // 2. Connect to DB
            this.connection = DriverManager.getConnection(url, username, password);

            // 3. Initialize Tables
            initTables();

        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "MySQL Driver not found: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Database Connection Error: " + e.getMessage());
        }
    }

    private void initTables() {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS customers (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "email VARCHAR(100), " +
                    "phone VARCHAR(20), " +
                    "address TEXT)");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS products (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "description TEXT, " +
                    "price DECIMAL(10, 2) NOT NULL, " +
                    "stock_quantity INT NOT NULL DEFAULT 0, " +
                    "category VARCHAR(50))");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS purchases (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "customer_id INT, " +
                    "purchase_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "total_amount DECIMAL(10, 2), " +
                    "FOREIGN KEY (customer_id) REFERENCES customers(id))");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS purchase_items (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "purchase_id INT, " +
                    "product_id INT, " +
                    "quantity INT NOT NULL, " +
                    "price_at_purchase DECIMAL(10, 2) NOT NULL, " +
                    "FOREIGN KEY (purchase_id) REFERENCES purchases(id), " +
                    "FOREIGN KEY (product_id) REFERENCES products(id))");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DBConnection();
        }
        return instance.connection;
    }
}
