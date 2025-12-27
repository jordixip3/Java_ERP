package com.antigravity.erp.view;

import com.antigravity.erp.dao.CustomerDAO;
import com.antigravity.erp.model.Customer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CustomerPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private CustomerDAO customerDAO;

    public CustomerPanel() {
        customerDAO = new CustomerDAO();
        setLayout(new BorderLayout());

        // Table
        String[] columnNames = { "ID", "Name", "Email", "Phone" };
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

        addButton.addActionListener(e -> openCustomerDialog(null));
        editButton.addActionListener(e -> editSelectedCustomer());
        deleteButton.addActionListener(e -> deleteSelectedCustomer());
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
            List<Customer> customers = customerDAO.getAllCustomers();
            for (Customer c : customers) {
                tableModel.addRow(new Object[] { c.getId(), c.getName(), c.getEmail(), c.getPhone() });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading customers: " + e.getMessage());
        }
    }

    private void openCustomerDialog(Customer customer) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        CustomerDialog dialog = new CustomerDialog((Frame) parentWindow, customer);
        dialog.setVisible(true);

        if (dialog.isSucceeded()) {
            try {
                if (customer == null) {
                    customerDAO.addCustomer(dialog.getCustomer());
                } else {
                    customerDAO.updateCustomer(dialog.getCustomer());
                }
                loadData();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void editSelectedCustomer() {
        int row = table.getSelectedRow();
        if (row != -1) {
            int id = (int) tableModel.getValueAt(row, 0);
            try {
                Customer c = customerDAO.getCustomer(id); // Reload full object
                openCustomerDialog(c);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void deleteSelectedCustomer() {
        int row = table.getSelectedRow();
        if (row != -1) {
            int id = (int) tableModel.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Are you sure?", "Delete Customer",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    customerDAO.deleteCustomer(id);
                    loadData();
                } catch (SQLException e) {
                    e.printStackTrace(); // Handle foreign key constraint issues elegantly
                    JOptionPane.showMessageDialog(this,
                            "Could not delete customer. Check if they have existing purchases.");
                }
            }
        }
    }
}
