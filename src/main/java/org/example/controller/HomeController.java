package org.example.controller;

import javafx.fxml.FXML;
import org.example.Main;

public class HomeController {
    @FXML
    private void logout() throws Exception {
        Main.showScreen("login.fxml");
    }
}
