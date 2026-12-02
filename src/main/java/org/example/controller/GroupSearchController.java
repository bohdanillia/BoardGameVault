package org.example.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.Main;

import java.util.List;
import java.util.Locale;

public class GroupSearchController {
    private static final String ALL_CATEGORIES = "Všetky kategórie";
    private static final List<GroupResult> SAMPLE_RESULTS = List.of(
            new GroupResult(1, "Catan Košice", "Catan", "Strategická", "Košice", "SK", "17.12.2026 18:00", "Medická 6"),
            new GroupResult(2, "Klub Kocka", "Carcassonne", "Rodinná", "Košice", "SK", "18.12.2026 17:00", "Herná 12")
    );

    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField cityTextField;
    @FXML private TextField countryTextField;
    @FXML private TextField addressTextField;
    @FXML private TableView<GroupResult> mygroupsTableView;
    @FXML private Button showTerminyButton;
    @FXML private TableColumn<GroupResult, String> groupColumn;
    @FXML private TableColumn<GroupResult, String> gameColumn;
    @FXML private TableColumn<GroupResult, String> nextSessionColumn;
    @FXML private TableColumn<GroupResult, String> addressColumn;

    @FXML
    void initialize() {
        categoryComboBox.getItems().setAll(ALL_CATEGORIES, "Strategická", "Rodinná");
        categoryComboBox.setValue(ALL_CATEGORIES);

        //вказуємо яке значення взяти з рядка семпл сету для кожної колонки
        //джавафх застосовує ці правила до кожного рядка таблиці
        groupColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().name()));
        gameColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().game()));
        nextSessionColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().nextSession()));
        addressColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().address()));

        //показуємо всі зразки груп під час відкриття екрана.
        mygroupsTableView.getItems().setAll(SAMPLE_RESULTS);
        showTerminyButton.disableProperty().bind(mygroupsTableView.getSelectionModel().selectedItemProperty().isNull());
    }

    @FXML
    void searchButtonOnAction() {
        String category = categoryComboBox.getValue();
        String city = cityTextField.getText().strip();
        String country = countryTextField.getText().strip();
        String address = addressTextField.getText().strip();

        //очищаємо попередні результати перед тим, як додати нові.
        mygroupsTableView.getItems().clear();

        for (GroupResult group : SAMPLE_RESULTS) {
            boolean categoryMatches = ALL_CATEGORIES.equals(category) || group.category().equals(category);
            boolean cityMatches = containsIgnoreCase(group.city(), city);
            boolean countryMatches = country.isEmpty() || group.country().equalsIgnoreCase(country);
            boolean addressMatches = containsIgnoreCase(group.address(), address);

            if (categoryMatches && cityMatches && countryMatches && addressMatches) {
                mygroupsTableView.getItems().add(group);
            }
        }
    }

    @FXML
    void showTerminy() throws Exception {
        GroupResult group = mygroupsTableView.getSelectionModel().getSelectedItem();
        if (group != null) {
            Main.showTerminy(group.id(), false);
        }
    }

    @FXML
    void backButtonOnAction() throws Exception {
        Main.showScreen("home.fxml");
    }

    //забезпечує однакове порівняння незалежно від мови системи
    private static boolean containsIgnoreCase(String value, String search) {
        return value.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT));
    }
    private record GroupResult(int id, String name, String game, String category, String city,
                               String country, String nextSession, String address) {
}
}
