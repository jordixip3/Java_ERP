package com.antigravity.erp.dao;

import com.antigravity.erp.model.Customer;
import com.antigravity.erp.model.Product;
import com.antigravity.erp.model.Purchase;
import com.antigravity.erp.model.PurchaseItem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Collections;

public class DAOIntegrationTest {

    @BeforeAll
    public static void setup() {
        // Just check if we can connect
        try (Connection conn = DBConnection.getConnection()) {
            assertNotNull(conn, "Connection should not be null");
            System.out.println("DB Connection Successful!");
        } catch (SQLException e) {
            fail("Failed to connect to DB - ensure MySQL is running and configured: " + e.getMessage());
        }
    }

    @Test
    public void testCustomerCRUD() throws SQLException {
        CustomerDAO dao = new CustomerDAO();
        Customer c = new Customer("Test User", "test@example.com", "123456", "Test Addr");

        // Create
        dao.addCustomer(c);
        assertTrue(c.getId() > 0);

        // Read
        Customer retrieved = dao.getCustomer(c.getId());
        assertNotNull(retrieved);
        assertEquals("Test User", retrieved.getName());

        // Update
        c.setName("Updated User");
        dao.updateCustomer(c);
        retrieved = dao.getCustomer(c.getId());
        assertEquals("Updated User", retrieved.getName());

        // Delete
        dao.deleteCustomer(c.getId());
        assertNull(dao.getCustomer(c.getId()));
    }

    @Test
    public void testProductAndPurchaseFlow() throws SQLException {
        ProductDAO productDAO = new ProductDAO();
        PurchaseDAO purchaseDAO = new PurchaseDAO();
        CustomerDAO customerDAO = new CustomerDAO();

        // Setup
        Customer c = new Customer("Buyer", "buyer@test.com", "111", "Addr");
        customerDAO.addCustomer(c);

        Product p = new Product("Widget", "A test widget", new BigDecimal("10.00"), 100, "Test");
        productDAO.addProduct(p);

        // Test Purchase
        Purchase purchase = new Purchase(c.getId(), new Timestamp(System.currentTimeMillis()), new BigDecimal("20.00"));
        PurchaseItem item = new PurchaseItem(0, p.getId(), 2, new BigDecimal("10.00"));

        purchaseDAO.savePurchase(purchase, Collections.singletonList(item));

        // Verify Purchase created
        assertTrue(purchase.getId() > 0);

        // Verify Stock reduced
        Product updatedP = productDAO.getProduct(p.getId());
        assertEquals(98, updatedP.getStockQuantity());

        // Cleanup
        // Note: Real integration tests should run in a transaction or cleanup
        // elegantly.
        // For this simple test, we leave data or would delete in reverse order.
    }
}
