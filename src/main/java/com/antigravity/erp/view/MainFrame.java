package com.antigravity.erp.view;

import com.antigravity.erp.dao.DBConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Antigravity ERP System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Check DB Connection
        try {
            DBConnection.getConnection();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to connect to Database: " + e.getMessage(), "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        JTabbedPane tabbedPane = new JTabbedPane();

        // Placeholder panels for now, will implement actual panels next
        tabbedPane.addTab("Dashboard", new DashboardPanel());
        tabbedPane.addTab("Customers", new CustomerPanel());
        tabbedPane.addTab("Products & Inventory", new ProductPanel());
        tabbedPane.addTab("Purchases", new PurchasePanel());

        add(tabbedPane);
    }
}
