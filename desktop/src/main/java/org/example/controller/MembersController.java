package org.example.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.Main;
import org.example.dao.DaoFactory;
import org.example.dao.MemberDao.MemberDetails;
import org.example.service.GroupMembershipService;
import org.springframework.dao.DataAccessException;

public class MembersController {
    private final DaoFactory dao = DaoFactory.INSTANCE;
    private final GroupMembershipService service = new GroupMembershipService(
            dao.getJdbcTemplate(), dao.getGameGroupDao(), dao.getMemberDao());
    private int groupId;
    private int userId;

    @FXML private Label title;
    @FXML private TableView<MemberDetails> membersTable;
    @FXML private TableColumn<MemberDetails, String> nameColumn;
    @FXML private TableColumn<MemberDetails, String> roleColumn;
    @FXML private Button removeButton;
    @FXML private Button leaveButton;
    @FXML private Button deleteButton;

    @FXML
    void initialize() {
        nameColumn.setCellValueFactory(row -> new ReadOnlyStringWrapper(row.getValue().name()));
        roleColumn.setCellValueFactory(row ->
                new ReadOnlyStringWrapper(row.getValue().admin() ? "Správca" : "Člen"));
        removeButton.setDisable(true);
        membersTable.getSelectionModel().selectedItemProperty().addListener((property, previous, selected) ->
                removeButton.setDisable(selected == null || selected.admin()));
    }

    public void showGroup(int groupId, String name, int userId) {
        this.groupId = groupId;
        this.userId = userId;
        title.setText("Členovia – " + name);
        var members = dao.getMemberDao().findDetailsByGroupId(groupId);
        var current = members.stream().filter(member -> member.userId() == userId).findFirst();
        boolean admin = current.map(MemberDetails::admin).orElse(false);
        showButton(removeButton, admin);
        showButton(deleteButton, admin);
        showButton(leaveButton, current.isPresent() && !admin);
        membersTable.getItems().setAll(members);
    }

    @FXML
    void removeMember() {
        var selected = membersTable.getSelectionModel().getSelectedItem();
        if (selected == null || !confirm("Odstrániť člena " + selected.name() + " zo skupiny?")) {
            return;
        }
        try {
            service.removeMember(groupId, userId, selected.userId());
            membersTable.getItems().setAll(dao.getMemberDao().findDetailsByGroupId(groupId));
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (DataAccessException ex) {
            showError("Člena sa nepodarilo odstrániť.");
        }
    }

    @FXML
    void leaveGroup() throws Exception {
        if (!confirm("Opustiť skupinu? Vaše budúce prihlásenia na termíny sa zrušia.")) {
            return;
        }
        try {
            service.removeMember(groupId, userId, userId);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        } catch (DataAccessException ex) {
            showError("Skupinu sa nepodarilo opustiť.");
            return;
        }
        back();
    }

    @FXML
    void deleteGroup() throws Exception {
        if (!confirm("Zmazať skupinu aj všetky jej termíny a prihlásenia?")) {
            return;
        }
        try {
            service.deleteGroup(groupId, userId);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        } catch (DataAccessException ex) {
            showError("Skupinu sa nepodarilo zmazať.");
            return;
        }
        back();
    }

    @FXML
    void back() throws Exception {
        Main.showScreen("home.fxml");
    }

    private static void showButton(Button button, boolean visible) {
        button.setVisible(visible);
        button.setManaged(visible);
    }

    private boolean confirm(String message) {
        var alert = new Alert(Alert.AlertType.CONFIRMATION, message);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
