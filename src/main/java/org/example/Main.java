package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private static Stage stage;

    @Override
    public void start(Stage primaryStage) throws Exception {
        stage = primaryStage;
        stage.setTitle("Login");
        showScreen("login.fxml");
        stage.show();
    }

    public static void showScreen(String file) throws Exception {
        var loader = new FXMLLoader(Main.class.getResource("/fxml/" + file));
        Parent rootPane = loader.load();
        stage.setScene(new Scene(rootPane));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
