package org.example.controller;

import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyLongWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.example.dao.DaoFactory;
import org.example.dao.GameSessionDao;
import org.example.dao.GameSessionDao.LeaderboardEntry;

public class LeaderboardController {
    @FXML private TableView<LeaderboardEntry> leaderboardTable;
    @FXML private TableColumn<LeaderboardEntry, Number> rankColumn;
    @FXML private TableColumn<LeaderboardEntry, String> playerColumn;
    @FXML private TableColumn<LeaderboardEntry, Number> gamesColumn;
    @FXML private TableColumn<LeaderboardEntry, Number> winsColumn;
    @FXML private TableColumn<LeaderboardEntry, String> winPercentColumn;

    @FXML
    private void initialize() {
        rankColumn.setCellValueFactory(row -> new ReadOnlyIntegerWrapper(row.getValue().rank()));
        playerColumn.setCellValueFactory(row -> new ReadOnlyStringWrapper(row.getValue().playerName()));
        gamesColumn.setCellValueFactory(row -> new ReadOnlyLongWrapper(row.getValue().gamesPlayed()));
        winsColumn.setCellValueFactory(row -> new ReadOnlyLongWrapper(row.getValue().wins()));
        winPercentColumn.setCellValueFactory(row -> {
            Integer percent = row.getValue().winPercent();
            return new ReadOnlyStringWrapper(percent == null ? "–" : percent + " %");
        });
    }

    public void showGroup(int groupId) {
        var sessionDao = new GameSessionDao(DaoFactory.INSTANCE.getJdbcTemplate());
        leaderboardTable.getItems().setAll(sessionDao.findLeaderboardByGroupId(groupId));
    }

    @FXML
    private void goBack() {
        leaderboardTable.getScene().getWindow().hide();
    }
}
