package org.example.controller;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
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
    private final ObservableList<SessionDetails> sessions = FXCollections.observableArrayList();
    private int groupId;
    private int userId;

    @FXML private Label title;
    @FXML private TextField addressFilter;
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

        var filteredSessions = new FilteredList<>(sessions);
        var sortedSessions = new SortedList<>(filteredSessions);
        sortedSessions.comparatorProperty().bind(sessionsTable.comparatorProperty());
        sessionsTable.setItems(sortedSessions);
        addressFilter.textProperty().addListener((observable, oldText, newText) -> {
            String address = newText.strip().toLowerCase(Locale.ROOT);
            filteredSessions.setPredicate(session -> session.address().toLowerCase(Locale.ROOT).contains(address));
        });

        var noSelection = sessionsTable.getSelectionModel().selectedItemProperty().isNull();
        signUpButton.disableProperty().bind(noSelection);
        withdrawButton.disableProperty().bind(noSelection);
    }

    public void showGroup(int groupId, int userId, boolean admin) {
        this.groupId = groupId;
        this.userId = userId;
        sessions.setAll(sessionDao.findDetailsByGroupId(groupId));
        String groupName = sessions.isEmpty() ? "skupina " + groupId : sessions.getFirst().groupName();
        title.setText("Termíny – " + groupName);
        adminActions.setVisible(admin);
        adminActions.setManaged(admin);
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
        sessions.setAll(sessionDao.findDetailsByGroupId(groupId));
        sessionsTable.getItems().stream().filter(session -> session.id() == selectedSessionId).findFirst()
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
        NewSessionController controller = loader.getController();
        controller.setGroupId(groupId);
        window.showAndWait();
        if (controller.getCreatedSessionId() != null) {
            reloadSessions(controller.getCreatedSessionId());
        }
    }

    @FXML
    private void goBack() throws Exception {
        Main.showScreen("home.fxml");
    }
}
