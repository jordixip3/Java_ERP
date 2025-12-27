package com.antigravity.erp.view;

import com.antigravity.erp.dao.CustomerDAO;
import com.antigravity.erp.dao.ProductDAO;
import com.antigravity.erp.dao.PurchaseDAO;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class DashboardPanel extends JPanel {
    private JLabel totalCustomersLabel;
    private JLabel totalProductsLabel;
    private JLabel totalPurchasesLabel;

    public DashboardPanel() {
        setLayout(new GridLayout(1, 3, 20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        totalCustomersLabel = createStatCard("Total Customers");
        totalProductsLabel = createStatCard("Total Products");
        totalPurchasesLabel = createStatCard("Total Purchases");

        add(totalCustomersLabel);
        add(totalProductsLabel);
        add(totalPurchasesLabel);

        refreshStats();
    }

    private JLabel createStatCard(String title) {
        JLabel label = new JLabel(title + ": Loading...", SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        return label;
    }

    public void refreshStats() {
        // Run in background to avoid blocking UI
        new Thread(() -> {
            try {
                CustomerDAO customerDAO = new CustomerDAO();
                ProductDAO productDAO = new ProductDAO();
                PurchaseDAO purchaseDAO = new PurchaseDAO();

                int custCount = customerDAO.getAllCustomers().size();
                int prodCount = productDAO.getAllProducts().size();
                int purchCount = purchaseDAO.getAllPurchases().size();

                SwingUtilities.invokeLater(() -> {
                    totalCustomersLabel
                            .setText("<html><center>Total Customers<br><h1>" + custCount + "</h1></center></html>");
                    totalProductsLabel
                            .setText("<html><center>Total Products<br><h1>" + prodCount + "</h1></center></html>");
                    totalPurchasesLabel
                            .setText("<html><center>Total Purchases<br><h1>" + purchCount + "</h1></center></html>");
                });
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
