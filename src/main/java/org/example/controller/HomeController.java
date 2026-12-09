package org.example.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.example.Main;
import org.example.dao.DaoFactory;
import org.example.dao.GameGroupDao.MyGroup;

public class HomeController {
    @FXML private TableView<MyGroup> myGroupsTableView;
    @FXML private TableColumn<MyGroup, String> groupColumn;
    @FXML private TableColumn<MyGroup, String> gameColumn;
    @FXML private TableColumn<MyGroup, String> roleColumn;
    @FXML private Button showTerminyButton;
    @FXML private Button membersButton;

    @FXML
    void initialize() {
        groupColumn.setCellValueFactory(row -> new ReadOnlyStringWrapper(row.getValue().name()));
        gameColumn.setCellValueFactory(row -> new ReadOnlyStringWrapper(row.getValue().game()));
        roleColumn.setCellValueFactory(row ->
                new ReadOnlyStringWrapper(row.getValue().admin() ? "Správca" : "Člen"));
        showTerminyButton.disableProperty().bind(
                myGroupsTableView.getSelectionModel().selectedItemProperty().isNull());

        membersButton.disableProperty().bind(
                myGroupsTableView.getSelectionModel().selectedItemProperty().isNull());

        Integer userId = Main.getSignedInUserId();
        if (userId != null) {
            myGroupsTableView.getItems().setAll(DaoFactory.INSTANCE.getGameGroupDao().findForUser(userId));
        }
    }

    @FXML
    void showTerminy() throws Exception {
        MyGroup group = myGroupsTableView.getSelectionModel().getSelectedItem();
        Integer userId = Main.getSignedInUserId();
        if (group != null && userId != null) {
            Main.showTerminy(group.groupId(), userId, group.admin());
        }
    }

    @FXML
    void showMembers() throws Exception {
        MyGroup group = myGroupsTableView.getSelectionModel().getSelectedItem();
        Integer userId = Main.getSignedInUserId();
        if (group != null && userId != null) {
            Main.showMembers(group.groupId(), group.name(), userId);
        }
    }

    @FXML
    void groupSearchButtonOnAction() throws Exception {
        Main.showScreen("groupsearch.fxml");
    }

    @FXML
    void openNewGroup() throws Exception {
        Main.showScreen("newgroup.fxml");
    }

    @FXML
    private void logout() throws Exception {
        Main.showScreen("login.fxml");
        Main.setSignedInUserId(null);
    }
}
