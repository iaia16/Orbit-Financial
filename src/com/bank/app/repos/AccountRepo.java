package com.bank.app.repos;

import com.bank.app.model.Account;
import com.bank.app.utils.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountRepo {

    public void createAccount(int userId, String accountNumber, BigDecimal initialBalance) throws SQLException {
        String sql = "INSERT INTO accounts (user_id, account_number, balance) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, accountNumber);
            stmt.setBigDecimal(3, initialBalance);
            stmt.executeUpdate();
        }
    }

    public List<Account> getAllAccounts(int userId) {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                accounts.add(new Account(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("account_number"),
                        rs.getBigDecimal("balance")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return accounts;
    }

    public BigDecimal getTotalReserves() {
        String sql = "SELECT SUM(balance) FROM accounts";
        BigDecimal total = BigDecimal.ZERO;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                total = rs.getBigDecimal(1);
                if (total == null) total = BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }

    public void deleteAccountsByUserId(int userId) throws SQLException {
        String sql = "DELETE FROM accounts WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }
}