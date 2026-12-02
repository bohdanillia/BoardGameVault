package org.example.controller;

import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import org.example.Main;

public class TerminyController {
    @FXML private Label title;
    @FXML private TableView<DemoSession> sessionsTable;
    @FXML private TableColumn<DemoSession, String> dateColumn;
    @FXML private TableColumn<DemoSession, String> addressColumn;
    @FXML private TableColumn<DemoSession, String> playersColumn;
    @FXML private HBox adminActions;

    public void showGroup(int groupId, boolean admin) {
        boolean demoGroup = groupId == 1;
        title.setText(demoGroup ? "Termíny – Catan Košice" : "Termíny – skupina " + groupId);
        adminActions.setVisible(admin);
        adminActions.setManaged(admin);

        dateColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().date()));
        addressColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().address()));
        playersColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().players()));

        List<DemoSession> sessions = List.of();
        if (demoGroup) {
            sessions = List.of(
                    new DemoSession("29. 10. 2026 18:00", "Herná 12, Košice, SK", "3 / 4"),
                    new DemoSession("12. 11. 2026 18:00", "Sadová 4, Košice, SK", "3 / 4"),
                    new DemoSession("17. 12. 2026 18:00", "Medická 6, Košice, SK", "2 / 4"));
        }
        sessionsTable.getItems().setAll(sessions);
    }

    @FXML
    private void goBack() throws Exception {
        Main.showScreen("home.fxml");
    }

    private record DemoSession(String date, String address, String players) {
    }
}
