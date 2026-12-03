package org.example.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.Main;
import org.example.dao.DaoFactory;
import org.example.entity.GameGroupSearchResult;

import java.time.format.DateTimeFormatter;

public class GroupSearchController {

    @FXML private TextField addressTextField;
    @FXML private TableView<GameGroupSearchResult> mygroupsTableView;
    @FXML private Button showTerminyButton;
    @FXML private TableColumn<GameGroupSearchResult, String> groupColumn;
    @FXML private TableColumn<GameGroupSearchResult, String> gameColumn;
    @FXML private TableColumn<GameGroupSearchResult, String> nextSessionColumn;
    @FXML private TableColumn<GameGroupSearchResult, String> addressColumn;

    @FXML
    void initialize() {
        var dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        groupColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().groupName()));
        gameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().game()));
        nextSessionColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(cell.getValue().nextSession().format(dateFormat)));
        addressColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().address()));

        // кнопка зобразити терміни неактивна поки групу не вибрано
        showTerminyButton.disableProperty().bind(mygroupsTableView.getSelectionModel().selectedItemProperty().isNull());
        // завантажуємо результати пошуку під час відкриття екрана
        searchButtonOnAction();
    }

    @FXML
    void searchButtonOnAction() {
        String address = addressTextField.getText();
        var results = DaoFactory.INSTANCE.getGameGroupDao().search(address);
        mygroupsTableView.getItems().setAll(results);
    }

    @FXML
    void showTerminy() throws Exception {
        GameGroupSearchResult group = mygroupsTableView.getSelectionModel().getSelectedItem();
        if (group != null) {
            Main.showTerminy(group.groupId(), false);
        }
    }

    @FXML
    void backButtonOnAction() throws Exception {
        Main.showScreen("home.fxml");
    }
}
