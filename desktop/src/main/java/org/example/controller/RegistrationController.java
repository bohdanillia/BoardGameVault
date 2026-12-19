package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.Main;
import org.example.dao.DaoFactory;
import org.example.service.AuthService;
import org.springframework.dao.DuplicateKeyException;

public class RegistrationController {
    private final AuthService authService = new AuthService(DaoFactory.INSTANCE.getUserDao());

    @FXML private TextField nameTextField;
    @FXML private TextField emailTextField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    @FXML
    void createAccount() throws Exception {
        try {
            authService.register(nameTextField.getText(), emailTextField.getText(),
                    passwordField.getText(), confirmPasswordField.getText());
        } catch (IllegalArgumentException ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            return;
        } catch (DuplicateKeyException ex) {
            new Alert(Alert.AlertType.ERROR, "Tento e-mail už je zaregistrovaný.").showAndWait();
            return;
        }

        new Alert(Alert.AlertType.INFORMATION, "Účet bol vytvorený. Teraz sa môžete prihlásiť.").showAndWait();
        openLogin();
    }

    @FXML
    void openLogin() throws Exception {
        Main.showScreen("login.fxml");
    }
}
