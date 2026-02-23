package com.bank.app.repos;

import com.bank.app.utils.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;

public class TransactionRepo {

    public String performTransfer(String senderAccountNum, String receiverAccountNum, BigDecimal amount) {
        Connection conn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement updateStmt = null;
        PreparedStatement headerStmt = null;
        PreparedStatement entryStmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start Atomic Transaction

            String checkSql = "SELECT id, balance FROM accounts WHERE account_number = ? FOR UPDATE";
            checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, senderAccountNum);
            ResultSet rsSender = checkStmt.executeQuery();

            if (!rsSender.next()) return "Sender account not found.";
            int senderId = rsSender.getInt("id");
            BigDecimal senderBalance = rsSender.getBigDecimal("balance");

            if (senderBalance.compareTo(amount) < 0) {
                conn.rollback();
                return "Insufficient funds.";
            }
            checkStmt.close();

            checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, receiverAccountNum);
            ResultSet rsReceiver = checkStmt.executeQuery();

            if (!rsReceiver.next()) {
                conn.rollback();
                return "Receiver account not found.";
            }
            int receiverId = rsReceiver.getInt("id");

            String headerSql = "INSERT INTO transactions (description, timestamp) VALUES (?, CURRENT_TIMESTAMP)";
            headerStmt = conn.prepareStatement(headerSql, Statement.RETURN_GENERATED_KEYS);
            headerStmt.setString(1, "Transfer from " + senderAccountNum + " to " + receiverAccountNum);
            headerStmt.executeUpdate();

            ResultSet generatedKeys = headerStmt.getGeneratedKeys();
            if (!generatedKeys.next()) throw new SQLException("Failed to create transaction header.");
            int transactionId = generatedKeys.getInt(1);

            String entrySql = "INSERT INTO transaction_entries (transaction_id, account_id, amount, entry_type) VALUES (?, ?, ?, ?)";
            entryStmt = conn.prepareStatement(entrySql);

            entryStmt.setInt(1, transactionId);
            entryStmt.setInt(2, senderId);
            entryStmt.setBigDecimal(3, amount.negate());
            entryStmt.setString(4, "DEBIT");
            entryStmt.executeUpdate();

            entryStmt.setInt(1, transactionId);
            entryStmt.setInt(2, receiverId);
            entryStmt.setBigDecimal(3, amount);
            entryStmt.setString(4, "CREDIT");
            entryStmt.executeUpdate();

            String updateSql = "UPDATE accounts SET balance = balance + ? WHERE id = ?";
            updateStmt = conn.prepareStatement(updateSql);

            updateStmt.setBigDecimal(1, amount.negate());
            updateStmt.setInt(2, senderId);
            updateStmt.executeUpdate();

            updateStmt.setBigDecimal(1, amount);
            updateStmt.setInt(2, receiverId);
            updateStmt.executeUpdate();

            conn.commit();
            return "SUCCESS";

        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return "Database Error: " + e.getMessage();
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public java.util.List<com.bank.app.model.TransactionHistory> getUserHistory(int userId) {
        java.util.List<com.bank.app.model.TransactionHistory> list = new java.util.ArrayList<>();

        String sql = "SELECT t.timestamp, t.description, te.amount, te.entry_type " +
                "FROM transaction_entries te " +
                "JOIN transactions t ON te.transaction_id = t.id " +
                "JOIN accounts a ON te.account_id = a.id " +
                "WHERE a.user_id = ? " +
                "ORDER BY t.timestamp DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new com.bank.app.model.TransactionHistory(
                        rs.getTimestamp("timestamp"),
                        rs.getString("description"),
                        rs.getBigDecimal("amount"),
                        rs.getString("entry_type")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    public java.util.List<com.bank.app.model.TransactionHistory> getAllTransactions() {
        java.util.List<com.bank.app.model.TransactionHistory> list = new java.util.ArrayList<>();

        String sql = "SELECT t.timestamp, t.description, te.amount, te.entry_type " +
                "FROM transaction_entries te " +
                "JOIN transactions t ON te.transaction_id = t.id " +
                "ORDER BY t.timestamp DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new com.bank.app.model.TransactionHistory(
                        rs.getTimestamp("timestamp"),
                        rs.getString("description"),
                        rs.getBigDecimal("amount"),
                        rs.getString("entry_type")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    public void deleteTransactionsByUserId(int userId) {
        String sql = "DELETE FROM transaction_entries WHERE account_id IN (SELECT id FROM accounts WHERE user_id = ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}