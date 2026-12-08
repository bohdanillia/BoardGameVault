package org.example.controller;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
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
import org.example.entity.Venue;

public class TerminyController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd. MM. yyyy HH:mm");

    private final GameSessionDao sessionDao = new GameSessionDao(DaoFactory.INSTANCE.getJdbcTemplate());
    private final SessionPlayerDao sessionPlayerDao = new SessionPlayerDao(DaoFactory.INSTANCE.getJdbcTemplate());
    private final ObservableList<SessionDetails> sessions = FXCollections.observableArrayList();
    private int groupId;
    private int userId;
    private String groupName;

    @FXML private Label title;
    @FXML private TextField addressFilter;
    @FXML private TableView<SessionDetails> sessionsTable;
    @FXML private TableColumn<SessionDetails, String> dateColumn;
    @FXML private TableColumn<SessionDetails, String> addressColumn;
    @FXML private TableColumn<SessionDetails, String> playersColumn;
    @FXML private TableColumn<SessionDetails, String> winnerColumn;
    @FXML private Button signUpButton;
    @FXML private Button withdrawButton;
    @FXML private Button deleteSessionButton;
    @FXML private Button recordWinnerButton;
    @FXML private HBox adminActions;

    @FXML
    private void initialize() {
        dateColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().startsAt().format(DATE_FORMAT)));
        addressColumn.setCellValueFactory(row -> new SimpleStringProperty(displayAddress(row.getValue())));
        playersColumn.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().playerCount() + " / " + row.getValue().maxPlayers()));
        winnerColumn.setCellValueFactory(row -> new SimpleStringProperty(
                Objects.toString(row.getValue().winnerName(), "–")));

        var filteredSessions = new FilteredList<>(sessions);
        var sortedSessions = new SortedList<>(filteredSessions);
        sortedSessions.comparatorProperty().bind(sessionsTable.comparatorProperty());
        sessionsTable.setItems(sortedSessions);
        addressFilter.textProperty().addListener((observable, oldText, newText) -> {
            String address = newText.strip().toLowerCase(Locale.ROOT);
            filteredSessions.setPredicate(session -> displayAddress(session).toLowerCase(Locale.ROOT).contains(address));
        });

        var noSelection = sessionsTable.getSelectionModel().selectedItemProperty().isNull();
        signUpButton.disableProperty().bind(noSelection);
        withdrawButton.disableProperty().bind(noSelection);
        deleteSessionButton.disableProperty().bind(noSelection);
        recordWinnerButton.disableProperty().bind(noSelection);
    }

    private String displayAddress(SessionDetails session) {
        return session.address() + ", " + Venue.countryName(session.countryCode());
    }

    public void showGroup(int groupId, int userId, boolean admin) {
        this.groupId = groupId;
        this.userId = userId;
        sessions.setAll(sessionDao.findDetailsByGroupId(groupId));
        groupName = sessions.isEmpty() ? "skupina " + groupId : sessions.getFirst().groupName();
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
    private void deleteSession() {
        var session = sessionsTable.getSelectionModel().getSelectedItem();
        if (session == null) {
            return;
        }
        var confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Chcete zmazať termín " + session.startsAt().format(DATE_FORMAT) + " aj jeho prihlásenia?");
        confirmation.initOwner(sessionsTable.getScene().getWindow());
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        if (!sessionDao.delete(session.id(), userId)) {
            new Alert(Alert.AlertType.ERROR, "Termín sa nepodarilo zmazať.").showAndWait();
        }
        reloadSessions(session.id());
    }

    @FXML
    private void recordWinner() {
        var session = sessionsTable.getSelectionModel().getSelectedItem();
        if (session == null) {
            return;
        }
        var players = sessionPlayerDao.findPlayersForPastSession(session.id());
        if (players.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                    "Víťaza možno zapísať len pri minulom termíne s prihlásenými hráčmi.").showAndWait();
            return;
        }

        var dialog = new ChoiceDialog<>(players.getFirst(), players);
        dialog.initOwner(sessionsTable.getScene().getWindow());
        dialog.setTitle("Zapísať víťaza");
        dialog.setHeaderText("Vyberte víťaza zo zoznamu prihlásených hráčov.");
        dialog.setContentText("Hráč");
        var winner = dialog.showAndWait();
        if (winner.isEmpty()) {
            return;
        }
        if (!sessionDao.recordWinner(session.id(), winner.get().userId(), userId)) {
            new Alert(Alert.AlertType.ERROR, "Víťaza sa nepodarilo zapísať.").showAndWait();
        }
        reloadSessions(session.id());
    }

    @FXML
    private void openNewSession() throws IOException {
        var loader = new FXMLLoader(Main.class.getResource("/fxml/newsession.fxml"));
        Parent content = loader.load();
        NewSessionController controller = loader.getController();
        controller.setGroupId(groupId);
        createDialog("Nový termín", content).showAndWait();
        if (controller.getCreatedSessionId() != null) {
            reloadSessions(controller.getCreatedSessionId());
        }
    }

    @FXML
    private void openLeaderboard() throws IOException {
        var loader = new FXMLLoader(Main.class.getResource("/fxml/leaderboard.fxml"));
        Parent content = loader.load();
        LeaderboardController controller = loader.getController();
        controller.showGroup(groupId);
        createDialog("Rebríček – " + groupName, content).showAndWait();
    }

    private Stage createDialog(String title, Parent content) {
        Stage window = new Stage();
        window.setTitle(title);
        window.initOwner(sessionsTable.getScene().getWindow());
        window.initModality(Modality.WINDOW_MODAL);
        window.setScene(new Scene(content));
        return window;
    }

    @FXML
    private void goBack() throws Exception {
        Main.showScreen("home.fxml");
    }
}
