package org.example.controller;

import javafx.fxml.FXML;
import org.example.Main;

public class LoginController {

    @FXML
    public void login() throws Exception {
        Main.showScreen("home.fxml");
    }
}
