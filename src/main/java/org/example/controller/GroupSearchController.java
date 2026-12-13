package org.example.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.Main;
import org.example.dao.DaoFactory;
import org.example.GameCategory;
import org.example.GameGroupSearchResult;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class GroupSearchController {
    private static final String ALL_COUNTRIES = "Všetky krajiny";
    private static final String ALL_CATEGORIES = "Všetky kategórie";
    private final Map<String, Integer> categoryIds = new HashMap<>();

    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField cityTextField;
    @FXML private ComboBox<String> countryComboBox;
    @FXML private TextField addressTextField;
    @FXML private TableView<GameGroupSearchResult> mygroupsTableView;
    @FXML private Button showTerminyButton;
    @FXML private Button joinGroupButton;
    @FXML private TableColumn<GameGroupSearchResult, String> groupColumn;
    @FXML private TableColumn<GameGroupSearchResult, String> gameColumn;
    @FXML private TableColumn<GameGroupSearchResult, String> nextSessionColumn;
    @FXML private TableColumn<GameGroupSearchResult, String> addressColumn;

    @FXML
    void initialize() {
        countryComboBox.getItems().add(ALL_COUNTRIES);
        countryComboBox.getItems().addAll(Locale.getISOCountries());
        countryComboBox.getSelectionModel().selectFirst();
        categoryComboBox.getItems().add(ALL_CATEGORIES);
        var idsByName = DaoFactory.INSTANCE.getGameGroupDao().findCategoryIdsByName();
        for (GameCategory category : GameCategory.values()) {
            Integer id = idsByName.get(category.gameCategoryName());
            if (id != null) {
                String label = category.gameCategoryName();
                categoryComboBox.getItems().add(label);
                categoryIds.put(label, id);
            }
        }
        categoryComboBox.setValue(ALL_CATEGORIES);

        var dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        groupColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().groupName()));
        gameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().game()));
        nextSessionColumn.setCellValueFactory(
                cell -> {
                    var date = cell.getValue().nextSession();
                    return new ReadOnlyStringWrapper(date == null ? "–" : date.format(dateFormat));
                });
        addressColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().address() == null ? "–" : cell.getValue().address()));
        joinGroupButton.disableProperty().bind(
                mygroupsTableView.getSelectionModel().selectedItemProperty().isNull());
        // кнопка зобразити терміни неактивна поки групу не вибрано
        showTerminyButton.disableProperty().bind(mygroupsTableView.getSelectionModel().selectedItemProperty().isNull());
        // завантажуємо результати пошуку під час відкриття екрана
        searchButtonOnAction();
    }

    @FXML
    void searchButtonOnAction() {
        Integer categoryId = categoryIds.get(categoryComboBox.getValue());
        String country = countryComboBox.getValue();
        String countryCode = ALL_COUNTRIES.equals(country) ? "" : country;
        var results = DaoFactory.INSTANCE.getGameGroupDao().search(categoryId, cityTextField.getText(),
                countryCode, addressTextField.getText());
        mygroupsTableView.getItems().setAll(results);
    }

    // відкриваєм терміни вибраної групи з правами цього юзера
    @FXML
    void showTerminy() throws Exception {
        GameGroupSearchResult group = mygroupsTableView.getSelectionModel().getSelectedItem();
        Integer userId = Main.getSignedInUserId();
        if (group == null || userId == null) {
            return;
        }

        // дивимось, чи цей юзер адмін саме тут
        boolean admin = DaoFactory.INSTANCE.getMemberDao().findByGroupId(group.groupId()).stream()
                .anyMatch(member -> member.userId() == userId && member.admin());
        Main.showTerminy(group.groupId(), userId, admin);
    }

    @FXML
    void joinGroupButtonOnAction() {
        var group = mygroupsTableView.getSelectionModel().getSelectedItem();
        Integer userId = Main.getSignedInUserId();
        if (group == null || userId == null) {
            return;
        }

        boolean joined = DaoFactory.INSTANCE.getMemberDao()
                .joinGroup(userId, group.groupId());

        String message = joined
                ? "Pridali ste sa do skupiny."
                : "Už ste členom tejto skupiny.";

        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    @FXML
    void backButtonOnAction() throws Exception {
        Main.showScreen("home.fxml");
    }
}
