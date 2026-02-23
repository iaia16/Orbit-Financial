package com.bank.app.controller;

import com.bank.app.model.TransactionHistory;
import com.bank.app.model.User;
import com.bank.app.repos.AccountRepo;
import com.bank.app.repos.TransactionRepo;
import com.bank.app.repos.UserRepo;
import com.bank.app.utils.PasswordUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;

public class AdminController {

    @FXML private Label welcomeLabel;
    @FXML private Label totalReservesLabel;
    @FXML private Label statusLabel;

    @FXML private TextField newUsernameField;
    @FXML private PasswordField newPasswordField;
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, String> usernameCol;
    @FXML private TableColumn<User, String> roleCol;
    @FXML private TableColumn<User, String> statusCol;

    @FXML private TableView<TransactionHistory> transTable;
    @FXML private TableColumn<TransactionHistory, String> tDateCol;
    @FXML private TableColumn<TransactionHistory, String> tDescCol;
    @FXML private TableColumn<TransactionHistory, String> tAmountCol;
    @FXML private TableColumn<TransactionHistory, String> tTypeCol;

    private UserRepo userRepo = new UserRepo();
    private AccountRepo accountRepo = new AccountRepo();
    private TransactionRepo transactionRepo = new TransactionRepo();

    private ObservableList<User> userList = FXCollections.observableArrayList();
    private ObservableList<TransactionHistory> transList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        usernameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUsername()));
        roleCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRole()));
        statusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));

        tDateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDate().toString()));
        tDescCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescription()));
        tAmountCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAmount() + " RON"));
        tTypeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getType()));

        usersTable.setItems(userList);
        transTable.setItems(transList);
    }

    public void setAdmin(User user) {
        this.welcomeLabel.setText("Admin: " + user.getUsername());
        refreshDashboard();
    }

    private void refreshDashboard() {
        userList.setAll(userRepo.getAllUsers());

        totalReservesLabel.setText(accountRepo.getTotalReserves() + " RON");
        transList.setAll(transactionRepo.getAllTransactions());
    }


    @FXML
    protected void onCreateClient() {
        String username = newUsernameField.getText();
        String password = newPasswordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Error: Empty fields");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        if (userRepo.getUserByUsername(username) != null) {
            statusLabel.setText("Error: User exists");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            String hashedPassword = PasswordUtils.hashPassword(password);
            userRepo.createUser(username, hashedPassword, "CLIENT");

            User newUser = userRepo.getUserByUsername(username);
            String accountNum = "RO" + System.currentTimeMillis();
            accountRepo.createAccount(newUser.getId(), accountNum, new BigDecimal("100.00"));

            statusLabel.setText("Success! Client created.");
            statusLabel.setStyle("-fx-text-fill: green;");

            newUsernameField.clear();
            newPasswordField.clear();
            refreshDashboard();

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Database Error");
        }
    }

    @FXML
    protected void onBanUser() {
        User u = usersTable.getSelectionModel().getSelectedItem();
        if (u == null) return;
        if ("ADMIN".equals(u.getRole())) {
            statusLabel.setText("Cannot ban an Admin!");
            return;
        }
        try {
            userRepo.updateUserStatus(u.getUsername(), "BANNED");
            statusLabel.setText("User BANNED.");
            statusLabel.setStyle("-fx-text-fill: orange;");
            refreshDashboard();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    protected void onUnbanUser() {
        User u = usersTable.getSelectionModel().getSelectedItem();
        if (u == null) return;
        try {
            userRepo.updateUserStatus(u.getUsername(), "ACTIVE");
            statusLabel.setText("User Activated.");
            statusLabel.setStyle("-fx-text-fill: green;");
            refreshDashboard();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    protected void onDeleteUser() {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            statusLabel.setText("Select a user to delete.");
            return;
        }

        if ("ADMIN".equals(selectedUser.getRole())) {
            statusLabel.setText("Cannot delete an Admin!");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            int userId = selectedUser.getId();

            transactionRepo.deleteTransactionsByUserId(userId);
            accountRepo.deleteAccountsByUserId(userId);
            userRepo.deleteUser(selectedUser.getUsername());
            statusLabel.setText("User " + selectedUser.getUsername() + " DELETED.");
            statusLabel.setStyle("-fx-text-fill: red;");

            refreshDashboard();

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error deleting user.");
        }
    }

    @FXML
    protected void onLogout() {
        Stage stage = (Stage) welcomeLabel.getScene().getWindow();
        stage.close();
    }
}