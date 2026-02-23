package com.bank.app.controller;

import com.bank.app.repos.UserRepo;
import com.bank.app.model.User;
import com.bank.app.utils.PasswordUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private UserRepo userRepo = new UserRepo();

    @FXML
    protected void onLoginButtonClick() {
        String username = usernameField.getText();
        String rawPassword = passwordField.getText();

        if (username.isEmpty() || rawPassword.isEmpty()) {
            errorLabel.setText("Please fill in all fields.");
            return;
        }

        User user = userRepo.getUserByUsername(username);

        if (user == null) {
            errorLabel.setText("User does not exist.");
            return;
        }

        if ("BANNED".equalsIgnoreCase(user.getStatus())) {
            errorLabel.setText("ACCOUNT FROZEN: Please contact Admin.");
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            return;
        }

        if (PasswordUtils.checkPassword(rawPassword, user.getPassword())) {
            loadDashboard(user);
        } else {
            errorLabel.setText("Incorrect password.");
        }
    }

    private void loadDashboard(User user) {
        try {
            String fxmlFile;

            if ("ADMIN".equals(user.getRole())) {
                fxmlFile = "/view/AdminDashboard.fxml";
            } else {
                fxmlFile = "/view/ClientDashboard.fxml";
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            if ("ADMIN".equals(user.getRole())) {
                AdminController adminController = loader.getController();
                adminController.setAdmin(user);
            } else {
                ClientController clientController = loader.getController();
                clientController.setUser(user);
            }

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(user.getRole() + " Dashboard");
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("System Error: Could not load dashboard.");
        }
    }
}