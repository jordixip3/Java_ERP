package com.antigravity.erp.view;

import com.antigravity.erp.model.Product;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class ProductDialog extends JDialog {
    private JTextField nameField;
    private JTextArea descArea;
    private JTextField priceField;
    private JSpinner stockSpinner;
    private JTextField categoryField;
    private boolean succeeded;
    private Product product;

    public ProductDialog(Frame parent, Product product) {
        super(parent, product == null ? "Add Product" : "Edit Product", true);
        this.product = (product == null) ? new Product() : product;

        initComponents();
        if (product != null)
            fillData();

        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(new JLabel("Name:"), gbc);
        nameField = new JTextField(20);
        gbc.gridx = 1;
        add(nameField, gbc);

        // Description
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("Description:"), gbc);
        descArea = new JTextArea(3, 20);
        descArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 1;
        add(descArea, gbc);

        // Price
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Price:"), gbc);
        priceField = new JTextField(20);
        gbc.gridx = 1;
        add(priceField, gbc);

        // Stock
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(new JLabel("Stock:"), gbc);
        stockSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        gbc.gridx = 1;
        add(stockSpinner, gbc);

        // Category
        gbc.gridx = 0;
        gbc.gridy = 4;
        add(new JLabel("Category:"), gbc);
        categoryField = new JTextField(20);
        gbc.gridx = 1;
        add(categoryField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            try {
                this.product.setName(nameField.getText());
                this.product.setDescription(descArea.getText());
                this.product.setPrice(new BigDecimal(priceField.getText()));
                this.product.setStockQuantity((Integer) stockSpinner.getValue());
                this.product.setCategory(categoryField.getText());
                succeeded = true;
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid number format for price or stock.");
            }
        });
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        add(buttonPanel, gbc);
    }

    private void fillData() {
        nameField.setText(product.getName());
        descArea.setText(product.getDescription());
        priceField.setText(product.getPrice() != null ? product.getPrice().toString() : "");
        stockSpinner.setValue(product.getStockQuantity());
        categoryField.setText(product.getCategory());
    }

    public boolean isSucceeded() {
        return succeeded;
    }

    public Product getProduct() {
        return product;
    }
}
