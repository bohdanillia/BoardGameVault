package org.example.controller;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.Main;
import org.example.dao.DaoFactory;
import org.example.dao.GameSessionDao;
import org.example.dao.GameSessionDao.SessionDetails;
import org.example.dao.SessionPlayerDao;

public class TerminyController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd. MM. yyyy HH:mm");

    private final GameSessionDao sessionDao = new GameSessionDao(DaoFactory.INSTANCE.getJdbcTemplate());
    private final SessionPlayerDao sessionPlayerDao = new SessionPlayerDao(DaoFactory.INSTANCE.getJdbcTemplate());
    private int groupId;
    private int userId;

    @FXML private Label title;
    @FXML private TableView<SessionDetails> sessionsTable;
    @FXML private TableColumn<SessionDetails, String> dateColumn;
    @FXML private TableColumn<SessionDetails, String> addressColumn;
    @FXML private TableColumn<SessionDetails, String> playersColumn;
    @FXML private Button signUpButton;
    @FXML private Button withdrawButton;
    @FXML private HBox adminActions;

    @FXML
    private void initialize() {
        dateColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().startsAt().format(DATE_FORMAT)));
        addressColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().address()));
        playersColumn.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().playerCount() + " / " + row.getValue().maxPlayers()));

        var noSelection = sessionsTable.getSelectionModel().selectedItemProperty().isNull();
        signUpButton.disableProperty().bind(noSelection);
        withdrawButton.disableProperty().bind(noSelection);
    }

    public void showGroup(int groupId, int userId, boolean admin) {
        this.groupId = groupId;
        this.userId = userId;
        var sessions = sessionDao.findDetailsByGroupId(groupId);
        String groupName = sessions.isEmpty() ? "skupina " + groupId : sessions.getFirst().groupName();
        title.setText("Termíny – " + groupName);
        adminActions.setVisible(admin);
        adminActions.setManaged(admin);
        sessionsTable.getItems().setAll(sessions);
    }

    @FXML
    private void signUp() {
        var session = sessionsTable.getSelectionModel().getSelectedItem();
        if (session == null) {
            return;
        }
        boolean signedUp = sessionPlayerDao.signUp(session.id(), userId);
        reloadSessions(session.id());
        if (!signedUp) {
            boolean alreadySignedUp = sessionPlayerDao.findBySessionId(session.id()).stream()
                    .anyMatch(player -> player.userId() == userId);
            String message = alreadySignedUp
                    ? "Na tento termín už ste prihlásený."
                    : "Na prihlásenie musíte byť členom skupiny a na termíne musí byť voľné miesto.";
            new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
        }
    }

    @FXML
    private void withdraw() {
        var session = sessionsTable.getSelectionModel().getSelectedItem();
        if (session == null) {
            return;
        }
        boolean withdrawn = sessionPlayerDao.withdraw(session.id(), userId);
        reloadSessions(session.id());
        if (!withdrawn) {
            new Alert(Alert.AlertType.INFORMATION, "Na tento termín nie ste prihlásený.").showAndWait();
        }
    }

    private void reloadSessions(int selectedSessionId) {
        var sessions = sessionDao.findDetailsByGroupId(groupId);
        sessionsTable.getItems().setAll(sessions);
        sessions.stream().filter(session -> session.id() == selectedSessionId).findFirst()
                .ifPresent(sessionsTable.getSelectionModel()::select);
    }

    @FXML
    private void openNewSession() throws IOException {
        var loader = new FXMLLoader(Main.class.getResource("/fxml/newsession.fxml"));
        Stage window = new Stage();
        window.setTitle("Nový termín");
        window.initOwner(sessionsTable.getScene().getWindow());
        window.initModality(Modality.WINDOW_MODAL);
        window.setScene(new Scene(loader.load()));
        window.showAndWait();
    }

    @FXML
    private void goBack() throws Exception {
        Main.showScreen("home.fxml");
    }
}
