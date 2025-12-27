package com.antigravity.erp.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Purchase {
    private int id;
    private int customerId;
    private Timestamp purchaseDate;
    private BigDecimal totalAmount;

    public Purchase() {
    }

    public Purchase(int customerId, Timestamp purchaseDate, BigDecimal totalAmount) {
        this.customerId = customerId;
        this.purchaseDate = purchaseDate;
        this.totalAmount = totalAmount;
    }

    public Purchase(int id, int customerId, Timestamp purchaseDate, BigDecimal totalAmount) {
        this.id = id;
        this.customerId = customerId;
        this.purchaseDate = purchaseDate;
        this.totalAmount = totalAmount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public Timestamp getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(Timestamp purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
