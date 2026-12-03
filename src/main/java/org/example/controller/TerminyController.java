package org.example.controller;

import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import org.example.Main;
import org.example.dao.DaoFactory;
import org.example.dao.GameSessionDao;
import org.example.dao.GameSessionDao.SessionDetails;

public class TerminyController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd. MM. yyyy HH:mm");

    @FXML private Label title;
    @FXML private TableView<SessionDetails> sessionsTable;
    @FXML private TableColumn<SessionDetails, String> dateColumn;
    @FXML private TableColumn<SessionDetails, String> addressColumn;
    @FXML private TableColumn<SessionDetails, String> playersColumn;
    @FXML private HBox adminActions;

    public void showGroup(int groupId, boolean admin) {
        GameSessionDao sessionDao = new GameSessionDao(DaoFactory.INSTANCE.getJdbcTemplate());
        List<SessionDetails> sessions = sessionDao.findDetailsByGroupId(groupId);
        String groupName = sessions.isEmpty() ? "skupina " + groupId : sessions.getFirst().groupName();
        title.setText("Termíny – " + groupName);
        adminActions.setVisible(admin);
        adminActions.setManaged(admin);

        dateColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().startsAt().format(DATE_FORMAT)));
        addressColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().address()));
        playersColumn.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().playerCount() + " / " + row.getValue().maxPlayers()));
        sessionsTable.getItems().setAll(sessions);
    }

    @FXML
    private void goBack() throws Exception {
        Main.showScreen("home.fxml");
    }
}
