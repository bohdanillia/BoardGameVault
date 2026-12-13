package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.controller.TerminyController;
import org.example.controller.MembersController;
import org.example.dao.DaoFactory;

public class Main extends Application {

    private static Stage stage;
    //для запам'ятовування юзера, наприклад щоб прижднатися до групи або терміну
    private static Integer signedInUserId;

    public static Integer getSignedInUserId() {
        return signedInUserId;
    }

    public static void setSignedInUserId(Integer userId) {
        signedInUserId = userId;
    }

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

    // грузим екран термінів і передаєм в нього групу, юзера і його роль
    public static void showTerminy(int groupId, int userId, boolean admin) throws Exception {
        var loader = new FXMLLoader(Main.class.getResource("/fxml/terminy.fxml"));
        Parent root = loader.load();
        TerminyController controller = loader.getController();
        controller.showGroup(groupId, userId, admin);
        stage.setScene(new Scene(root));
    }

    public static void showMembers(int groupId, String name, int userId) throws Exception {
        var loader = new FXMLLoader(Main.class.getResource("/fxml/members.fxml"));
        Parent root = loader.load();
        MembersController controller = loader.getController();
        controller.showGroup(groupId, name, userId);
        stage.setScene(new Scene(root));
    }

    @Override
    public void stop() {
        DaoFactory.INSTANCE.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
