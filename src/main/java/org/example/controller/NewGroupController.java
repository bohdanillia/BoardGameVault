package org.example.controller;

import javafx.fxml.FXML;
import org.example.Main;

public class NewGroupController {
    @FXML
    void back() throws Exception {
        Main.showScreen("home.fxml");
    }
}
