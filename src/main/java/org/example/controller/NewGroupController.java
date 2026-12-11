package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import org.example.Main;
import org.example.dao.DaoFactory;
import org.example.entity.GameCategory;
import org.example.entity.GameGroup;
import org.example.service.GroupCreationService;
import org.springframework.dao.DataAccessException;

import java.util.HashMap;
import java.util.Map;

public class NewGroupController {
    private final DaoFactory daoFactory = DaoFactory.INSTANCE;
    private final GroupCreationService groupService = new GroupCreationService(
            daoFactory.getJdbcTemplate().getDataSource(), daoFactory.getGameGroupDao(), daoFactory.getMemberDao());
    private final Map<String, Integer> categoryIds = new HashMap<>();

    @FXML private TextField nameTextField;
    @FXML private TextField gameTextField;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField minPlayersTextField;
    @FXML private TextField maxPlayersTextField;

    @FXML
    void initialize() {
        var idsByName = daoFactory.getGameGroupDao().findCategoryIdsByName();
        for (GameCategory category : GameCategory.values()) {
            String name = category.gameCategoryName();
            Integer id = idsByName.get(name);
            if (id != null) {
                categoryComboBox.getItems().add(name);
                categoryIds.put(name, id);
            }
        }
    }

    @FXML
    void createGroup() throws Exception {
        Integer userId = Main.getSignedInUserId();
        if (userId == null) {
            showError("Najprv sa prihláste.");
            return;
        }

        try {
            GameGroup group = readForm();
            groupService.createGroup(userId, group);
        } catch (NumberFormatException ex) {
            showError("Počet hráčov zadajte ako celé číslo.");
            return;
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        } catch (DataAccessException ex) {
            showError("Skupinu sa nepodarilo uložiť.");
            return;
        }

        back();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    private GameGroup readForm() {
        String name = nameTextField.getText().strip();
        String game = gameTextField.getText().strip();
        Integer categoryId = categoryIds.get(categoryComboBox.getValue());

        if (name.isEmpty() || game.isEmpty() || categoryId == null) {
            throw new IllegalArgumentException("Vyplňte názov, hru a vyberte kategóriu.");
        }
        if (name.length() > 255 || game.length() > 255) {
            throw new IllegalArgumentException("Názov a hra môžu mať najviac 255 znakov.");
        }

        int min = Integer.parseInt(minPlayersTextField.getText().strip());
        int max = Integer.parseInt(maxPlayersTextField.getText().strip());
        // постгрес приділе ід при збереженні
        return new GameGroup(0, name, game, categoryId, min, max);
    }

    @FXML
    void back() throws Exception {
        Main.showScreen("home.fxml");
    }
}
