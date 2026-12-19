package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.Main;
import org.example.dao.DaoFactory;
import org.example.service.AuthService;

public class LoginController {
    private final AuthService authService = new AuthService(DaoFactory.INSTANCE.getUserDao());

    @FXML private TextField emailTextField;
    @FXML private PasswordField passwordField;

    @FXML
    public void login() throws Exception {
        var user = authService.login(emailTextField.getText(), passwordField.getText());
        if (user.isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Nesprávny e-mail alebo heslo.").showAndWait();
            return;
        }

        Main.setSignedInUserId(user.get().id());
        Main.showScreen("home.fxml");
    }

    @FXML
    void openRegistration() throws Exception {
        Main.showScreen("registration.fxml");
    }
}
