package org.example.controller;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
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

public class TerminyController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd. MM. yyyy HH:mm");

    private final GameSessionDao sessionDao = DaoFactory.INSTANCE.getGameSessionDao();
    private final SessionPlayerDao sessionPlayerDao = DaoFactory.INSTANCE.getSessionPlayerDao();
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

    // настроюєм таблицю, фільтр і кнопки
    @FXML
    private void initialize() {
        // шо показуєм в кожній колонці
        dateColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().startsAt().format(DATE_FORMAT)));
        addressColumn.setCellValueFactory(row -> new SimpleStringProperty(displayAddress(row.getValue())));
        playersColumn.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().playerCount() + " / " + row.getValue().maxPlayers()));
        winnerColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().winnerName()));

        // фільтруєм прямо в таблиці, без нового запиту в базу
        var filteredSessions = new FilteredList<>(sessions);
        sessionsTable.setItems(filteredSessions);
        addressFilter.textProperty().addListener((observable, oldText, newText) -> {
            String address = newText.strip().toLowerCase(Locale.ROOT);
            filteredSessions.setPredicate(session -> displayAddress(session).toLowerCase(Locale.ROOT).contains(address));
        });

        // поки не вибрав термін, кнопки сірі
        var noSelection = sessionsTable.getSelectionModel().selectedItemProperty().isNull();
        signUpButton.disableProperty().bind(noSelection);
        withdrawButton.disableProperty().bind(noSelection);
        deleteSessionButton.disableProperty().bind(noSelection);
        recordWinnerButton.disableProperty().bind(noSelection);
    }

    private String displayAddress(SessionDetails session) {
        return session.address() + ", " + session.countryCode();
    }

    // підтягуєм терміни групи і показуєм кнопки по ролі
    public void showGroup(int groupId, int userId, boolean admin) {
        this.groupId = groupId;
        this.userId = userId;
        reloadSessions();
        groupName = sessions.isEmpty() ? "skupina " + groupId : sessions.getFirst().groupName();
        title.setText("Termíny – " + groupName);
        // ховаєм адмінські кнопки разом з місцем під них
        adminActions.setVisible(admin);
        adminActions.setManaged(admin);
    }

    // пробуєм записати юзера, обновляєм таблицю і показуєм меседж, якшо не вийшло
    @FXML
    private void signUp() {
        var session = sessionsTable.getSelectionModel().getSelectedItem();
        boolean signedUp = sessionPlayerDao.signUp(session.id(), userId);
        reloadSessions();
        // якшо вже записаний, показуєм окремий меседж
        if (!signedUp) {
            String message = "Na prihlásenie musíte byť členom skupiny a na budúcom termíne musí byť voľné miesto.";
            for (var player : sessionPlayerDao.findBySessionId(session.id())) {
                if (player.userId() == userId) {
                    message = "Na tento termín už ste prihlásený.";
                    break;
                }
            }
            new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
        }
    }

    // пробуєм відписати юзера і обновляєм кількість гравців
    @FXML
    private void withdraw() {
        var session = sessionsTable.getSelectionModel().getSelectedItem();
        boolean withdrawn = sessionPlayerDao.withdraw(session.id(), userId);
        reloadSessions();
        if (!withdrawn) {
            new Alert(Alert.AlertType.INFORMATION, "Odhlásiť sa môžete iba z budúceho termínu, na ktorý ste prihlásený.").showAndWait();
        }
    }

    private void reloadSessions() {
        sessions.setAll(sessionDao.findDetailsByGroupId(groupId));
    }

    // питаєм підтвердження, тоді видаляєм вибраний термін
    @FXML
    private void deleteSession() {
        var session = sessionsTable.getSelectionModel().getSelectedItem();
        var confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Chcete zmazať termín " + session.startsAt().format(DATE_FORMAT) + " aj jeho prihlásenia?");
        confirmation.initOwner(sessionsTable.getScene().getWindow());
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        if (!sessionDao.delete(session.id(), userId)) {
            new Alert(Alert.AlertType.ERROR, "Termín sa nepodarilo zmazať.").showAndWait();
        }
        reloadSessions();
    }

    // даєм вибрати переможця з тих, хто був записаний на минулий термін
    @FXML
    private void recordWinner() {
        var session = sessionsTable.getSelectionModel().getSelectedItem();
        var players = sessionPlayerDao.findPlayersForPastSession(session.id());
        if (players.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION,
                    "Víťaza možno zapísať len pri minulom termíne s prihlásenými hráčmi.").showAndWait();
            return;
        }

        // перший гравець вибраний по дефолту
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
        reloadSessions();
    }

    // відкриваєм форму нового терміну для цієї групи
    @FXML
    private void openNewSession() throws IOException {
        var loader = new FXMLLoader(Main.class.getResource("/fxml/newsession.fxml"));
        Parent content = loader.load();
        NewSessionController controller = loader.getController();
        controller.setGroupId(groupId);
        // чекаєм поки закриють форму і обновляєм тільки після збереження
        createDialog("Nový termín", content).showAndWait();
        if (controller.isSaved()) {
            reloadSessions();
        }
    }

    // відкриваєм рейтинг саме цієї групи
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
        // поки діалог відкритий, на терміни не клікнеш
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
