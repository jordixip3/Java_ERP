package com.antigravity.erp.dao;

import com.antigravity.erp.model.Purchase;
import com.antigravity.erp.model.PurchaseItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PurchaseDAO {

    /**
     * Saves a purchase and its items in a transaction.
     */
    public void savePurchase(Purchase purchase, List<PurchaseItem> items) throws SQLException {
        Connection conn = null;
        PreparedStatement purchaseStmt = null;
        PreparedStatement itemStmt = null;
        PreparedStatement updateStockStmt = null;

        String insertPurchaseSql = "INSERT INTO purchases (customer_id, purchase_date, total_amount) VALUES (?, ?, ?)";
        String insertItemSql = "INSERT INTO purchase_items (purchase_id, product_id, quantity, price_at_purchase) VALUES (?, ?, ?, ?)";
        String updateStockSql = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE id = ?";

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start Transaction

            // 1. Insert Purchase
            purchaseStmt = conn.prepareStatement(insertPurchaseSql, Statement.RETURN_GENERATED_KEYS);
            purchaseStmt.setInt(1, purchase.getCustomerId());
            purchaseStmt.setTimestamp(2, purchase.getPurchaseDate());
            purchaseStmt.setBigDecimal(3, purchase.getTotalAmount());
            purchaseStmt.executeUpdate();

            int purchaseId;
            try (ResultSet generatedKeys = purchaseStmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    purchaseId = generatedKeys.getInt(1);
                    purchase.setId(purchaseId);
                } else {
                    throw new SQLException("Creating purchase failed, no ID obtained.");
                }
            }

            // 2. Insert Items and Update Stock
            itemStmt = conn.prepareStatement(insertItemSql);
            updateStockStmt = conn.prepareStatement(updateStockSql);

            for (PurchaseItem item : items) {
                // Link item to purchase
                itemStmt.setInt(1, purchaseId);
                itemStmt.setInt(2, item.getProductId());
                itemStmt.setInt(3, item.getQuantity());
                itemStmt.setBigDecimal(4, item.getPriceAtPurchase());
                itemStmt.addBatch();

                // Update Stock
                updateStockStmt.setInt(1, item.getQuantity());
                updateStockStmt.setInt(2, item.getProductId());
                updateStockStmt.addBatch();
            }

            itemStmt.executeBatch();
            updateStockStmt.executeBatch();

            conn.commit(); // Commit Transaction

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
            if (purchaseStmt != null)
                purchaseStmt.close();
            if (itemStmt != null)
                itemStmt.close();
            if (updateStockStmt != null)
                updateStockStmt.close();
        }
    }

    public List<Purchase> getAllPurchases() throws SQLException {
        List<Purchase> purchases = new ArrayList<>();
        String sql = "SELECT * FROM purchases ORDER BY purchase_date DESC";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                purchases.add(new Purchase(
                        rs.getInt("id"),
                        rs.getInt("customer_id"),
                        rs.getTimestamp("purchase_date"),
                        rs.getBigDecimal("total_amount")));
            }
        }
        return purchases;
    }
}
