package org.example.controller;

import javafx.fxml.FXML;
import org.example.Main;

public class HomeController {
    @FXML
    private void openTerminyDemo() throws Exception {
        Main.showTerminy(1, false);
    }

    @FXML
    private void logout() throws Exception {
        Main.showScreen("login.fxml");
    }
}
