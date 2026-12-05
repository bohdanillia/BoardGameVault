package org.example.controller;

import javafx.fxml.FXML;
import org.example.Main;

public class HomeController {
    @FXML
    void groupSearchButtonOnAction() throws Exception {
        Main.showScreen("groupsearch.fxml");
    }
    @FXML
    private void logout() throws Exception {
        Main.showScreen("login.fxml");
        Main.setSignedInUserId(null);
    }
}
