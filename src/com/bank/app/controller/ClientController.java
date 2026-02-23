package com.bank.app.controller;

import com.bank.app.model.Account;
import com.bank.app.model.TransactionHistory;
import com.bank.app.model.User;
import com.bank.app.repos.AccountRepo;
import com.bank.app.repos.TransactionRepo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.List;

public class ClientController {

    @FXML private Label welcomeLabel;

    @FXML private TableView<Account> accountsTable;
    @FXML private TableColumn<Account, String> accountNumCol;
    @FXML private TableColumn<Account, String> balanceCol;

    @FXML private TableView<TransactionHistory> historyTable;
    @FXML private TableColumn<TransactionHistory, String> dateCol;
    @FXML private TableColumn<TransactionHistory, String> descCol;
    @FXML private TableColumn<TransactionHistory, String> amountCol;
    @FXML private TableColumn<TransactionHistory, String> typeCol;

    @FXML private TextField targetAccountField;
    @FXML private TextField amountField;
    @FXML private Label transferStatusLabel;

    private User currentUser;
    private AccountRepo accountRepo = new AccountRepo();
    private TransactionRepo transactionRepo = new TransactionRepo();

    private ObservableList<Account> accountsList = FXCollections.observableArrayList();
    private ObservableList<TransactionHistory> historyList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        accountNumCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAccountNumber()));
        balanceCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBalance() + " RON"));
        accountsTable.setItems(accountsList);

        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate().toString()));
        descCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));
        amountCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAmount() + " RON"));
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));
        historyTable.setItems(historyList);
    }

    public void setUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername());
        refreshData();
    }

    private void refreshData() {
        if (currentUser == null) return;

        List<Account> myAccounts = accountRepo.getAllAccounts(currentUser.getId());
        accountsList.setAll(myAccounts);
        List<TransactionHistory> myHistory = transactionRepo.getUserHistory(currentUser.getId());
        historyList.setAll(myHistory);
    }

    @FXML
    protected void onCreateAccount() {
        if (currentUser == null) return;
        try {
            String newAccountNum = "RO" + System.currentTimeMillis();
            accountRepo.createAccount(currentUser.getId(), newAccountNum, new BigDecimal("100"));
            refreshData();
            transferStatusLabel.setText("New account opened!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void onTransferMoney() {
        String targetAcc = targetAccountField.getText();
        String amountStr = amountField.getText();

        if (targetAcc.isEmpty() || amountStr.isEmpty()) {
            transferStatusLabel.setText("Please fill all fields");
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                transferStatusLabel.setText("Amount must be positive");
                return;
            }

            Account selectedAccount = accountsTable.getSelectionModel().getSelectedItem();
            if (selectedAccount == null) {
                if (!accountsList.isEmpty()) selectedAccount = accountsList.get(0);
                else {
                    transferStatusLabel.setText("You have no accounts!");
                    return;
                }
            }

            String result = transactionRepo.performTransfer(selectedAccount.getAccountNumber(), targetAcc, amount);

            if ("SUCCESS".equals(result)) {
                transferStatusLabel.setText("Transfer Complete!");
                transferStatusLabel.setStyle("-fx-text-fill: green;");
                targetAccountField.clear();
                amountField.clear();
                refreshData(); // Updates both Balance and History
            } else {
                transferStatusLabel.setText("Error: " + result);
                transferStatusLabel.setStyle("-fx-text-fill: red;");
            }
        } catch (NumberFormatException e) {
            transferStatusLabel.setText("Invalid amount format");
        }
    }

    @FXML
    protected void onLogout() {
        Stage stage = (Stage) welcomeLabel.getScene().getWindow();
        stage.close();
    }
}