package com.antigravity.erp.view;

import com.antigravity.erp.dao.CustomerDAO;
import com.antigravity.erp.dao.ProductDAO;
import com.antigravity.erp.dao.PurchaseDAO;
import com.antigravity.erp.model.Customer;
import com.antigravity.erp.model.Product;
import com.antigravity.erp.model.Purchase;
import com.antigravity.erp.model.PurchaseItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PurchasePanel extends JPanel {
    private JComboBox<CustomerItem> customerCombo;
    private JComboBox<ProductItem> productCombo;
    private JSpinner quantitySpinner;
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JLabel totalLabel;

    // Data lists
    private List<CartItem> cartItems = new ArrayList<>();

    private CustomerDAO customerDAO;
    private ProductDAO productDAO;
    private PurchaseDAO purchaseDAO;

    public PurchasePanel() {
        customerDAO = new CustomerDAO();
        productDAO = new ProductDAO();
        purchaseDAO = new PurchaseDAO();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Panel: Selection
        JPanel inputsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Customer Selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        inputsPanel.add(new JLabel("Customer:"), gbc);

        customerCombo = new JComboBox<>();
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        inputsPanel.add(customerCombo, gbc);

        // Product Selection
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        inputsPanel.add(new JLabel("Product:"), gbc);

        productCombo = new JComboBox<>();
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        inputsPanel.add(productCombo, gbc);

        // Quantity
        gbc.gridx = 3;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        inputsPanel.add(new JLabel("Qty:"), gbc);

        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        gbc.gridx = 4;
        inputsPanel.add(quantitySpinner, gbc);

        // Add Button
        JButton addButton = new JButton("Add to Cart");
        gbc.gridx = 5;
        inputsPanel.add(addButton, gbc);

        add(inputsPanel, BorderLayout.NORTH);

        // Center: Cart Table
        String[] columns = { "Product ID", "Product Name", "Price", "Qty", "Total" };
        cartModel = new DefaultTableModel(columns, 0);
        cartTable = new JTable(cartModel);
        add(new JScrollPane(cartTable), BorderLayout.CENTER);

        // Bottom: Total and Submit
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalLabel = new JLabel("Total: $0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JButton submitButton = new JButton("Submit Purchase");
        submitButton.setBackground(new Color(0, 120, 215));
        submitButton.setForeground(Color.WHITE);

        bottomPanel.add(totalLabel);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(submitButton);

        add(bottomPanel, BorderLayout.SOUTH);

        // Actions
        addButton.addActionListener(e -> addToCart());
        submitButton.addActionListener(e -> submitPurchase());

        loadData();
    }

    private void loadData() {
        customerCombo.removeAllItems();
        productCombo.removeAllItems();
        try {
            List<Customer> customers = customerDAO.getAllCustomers();
            for (Customer c : customers) {
                customerCombo.addItem(new CustomerItem(c));
            }

            List<Product> products = productDAO.getAllProducts();
            for (Product p : products) {
                productCombo.addItem(new ProductItem(p));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addToCart() {
        ProductItem pItem = (ProductItem) productCombo.getSelectedItem();
        if (pItem == null)
            return;

        int qty = (Integer) quantitySpinner.getValue();
        if (qty > pItem.product.getStockQuantity()) {
            JOptionPane.showMessageDialog(this, "Not enough stock! Available: " + pItem.product.getStockQuantity());
            return;
        }

        BigDecimal price = pItem.product.getPrice();
        BigDecimal lineTotal = price.multiply(new BigDecimal(qty));

        cartItems.add(new CartItem(pItem.product, qty));
        cartModel.addRow(new Object[] {
                pItem.product.getId(),
                pItem.product.getName(),
                price,
                qty,
                lineTotal
        });

        updateTotal();
    }

    private void updateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            total = total.add(item.product.getPrice().multiply(new BigDecimal(item.quantity)));
        }
        totalLabel.setText("Total: $" + total);
    }

    private void submitPurchase() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }

        CustomerItem cItem = (CustomerItem) customerCombo.getSelectedItem();
        if (cItem == null) {
            JOptionPane.showMessageDialog(this, "Select a customer!");
            return;
        }

        try {
            BigDecimal totalAmount = BigDecimal.ZERO;
            List<PurchaseItem> purchaseItems = new ArrayList<>();

            for (CartItem ci : cartItems) {
                PurchaseItem pi = new PurchaseItem();
                pi.setProductId(ci.product.getId());
                pi.setQuantity(ci.quantity);
                pi.setPriceAtPurchase(ci.product.getPrice());

                totalAmount = totalAmount.add(pi.getPriceAtPurchase().multiply(new BigDecimal(pi.getQuantity())));
                purchaseItems.add(pi);
            }

            Purchase purchase = new Purchase();
            purchase.setCustomerId(cItem.customer.getId());
            purchase.setPurchaseDate(new Timestamp(System.currentTimeMillis()));
            purchase.setTotalAmount(totalAmount);

            purchaseDAO.savePurchase(purchase, purchaseItems);

            JOptionPane.showMessageDialog(this, "Purchase Successful!");

            // Clear cart
            cartItems.clear();
            cartModel.setRowCount(0);
            updateTotal();
            loadData(); // Refresh product list (stock)

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Purchase Failed: " + e.getMessage());
        }
    }

    // Helper classes for ComboBox
    private static class CustomerItem {
        Customer customer;

        CustomerItem(Customer c) {
            this.customer = c;
        }

        @Override
        public String toString() {
            return customer.getName() + " (" + customer.getEmail() + ")";
        }
    }

    private static class ProductItem {
        Product product;

        ProductItem(Product p) {
            this.product = p;
        }

        @Override
        public String toString() {
            return product.getName() + " [Stock: " + product.getStockQuantity() + "] - $" + product.getPrice();
        }
    }

    private static class CartItem {
        Product product;
        int quantity;

        CartItem(Product p, int q) {
            this.product = p;
            this.quantity = q;
        }
    }
}
