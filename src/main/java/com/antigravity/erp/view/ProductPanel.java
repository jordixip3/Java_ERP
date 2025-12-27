package com.antigravity.erp.view;

import com.antigravity.erp.dao.ProductDAO;
import com.antigravity.erp.model.Product;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ProductPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private ProductDAO productDAO;

    public ProductPanel() {
        productDAO = new ProductDAO();
        setLayout(new BorderLayout());

        // Table
        String[] columnNames = { "ID", "Name", "Category", "Price", "Stock" };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Toolbar
        JToolBar toolBar = new JToolBar();
        JButton addButton = new JButton("Add");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> openProductDialog(null));
        editButton.addActionListener(e -> editSelectedProduct());
        deleteButton.addActionListener(e -> deleteSelectedProduct());
        refreshButton.addActionListener(e -> loadData());

        toolBar.add(addButton);
        toolBar.add(editButton);
        toolBar.add(deleteButton);
        toolBar.add(refreshButton);
        add(toolBar, BorderLayout.NORTH);

        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try {
            List<Product> products = productDAO.getAllProducts();
            for (Product p : products) {
                tableModel.addRow(
                        new Object[] { p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getStockQuantity() });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading products: " + e.getMessage());
        }
    }

    private void openProductDialog(Product product) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        ProductDialog dialog = new ProductDialog((Frame) parentWindow, product);
        dialog.setVisible(true);

        if (dialog.isSucceeded()) {
            try {
                if (product == null) {
                    productDAO.addProduct(dialog.getProduct());
                } else {
                    productDAO.updateProduct(dialog.getProduct());
                }
                loadData();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void editSelectedProduct() {
        int row = table.getSelectedRow();
        if (row != -1) {
            int id = (int) tableModel.getValueAt(row, 0);
            try {
                Product p = productDAO.getProduct(id);
                openProductDialog(p);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void deleteSelectedProduct() {
        int row = table.getSelectedRow();
        if (row != -1) {
            int id = (int) tableModel.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Are you sure? This will delete the product.", "Delete Product",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    productDAO.deleteProduct(id);
                    loadData();
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Error deleting product (check if used in purchases).");
                }
            }
        }
    }
}
