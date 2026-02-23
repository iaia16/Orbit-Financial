package com.bank.app.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private int id;
    private int senderAccountId;
    private int receiverAccountId;
    private BigDecimal amount;
    private LocalDateTime timestamp;
    private String type;

    public Transaction(int id, int senderAccountId, int receiverAccountId, BigDecimal amount, LocalDateTime timestamp, String type) {
        this.id = id;
        this.senderAccountId = senderAccountId;
        this.receiverAccountId = receiverAccountId;
        this.amount = amount;
        this.timestamp = timestamp;
        this.type = type;
    }

    public int getId() { return id; }
    public int getSenderAccountId() { return senderAccountId; }
    public int getReceiverAccountId() { return receiverAccountId; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getType() { return type; }
}