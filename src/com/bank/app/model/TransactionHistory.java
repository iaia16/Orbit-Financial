package com.bank.app.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class TransactionHistory {
    private Timestamp date;
    private String description;
    private BigDecimal amount;
    private String type;

    public TransactionHistory(Timestamp date, String description, BigDecimal amount, String type) {
        this.date = date;
        this.description = description;
        this.amount = amount;
        this.type = type;
    }

    public Timestamp getDate() { return date; }
    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
    public String getType() { return type; }
}