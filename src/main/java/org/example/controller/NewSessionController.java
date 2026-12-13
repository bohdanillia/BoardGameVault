package org.example.controller;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import org.example.dao.DaoFactory;
import org.example.entity.Venue;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.TransactionException;

public class NewSessionController {
    private static final String NEW_VENUE = "+ Pridať nové miesto";

    private int groupId;
    private boolean saved;
    private List<Venue> venues;

    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private ComboBox<String> venueComboBox;
    @FXML private TextField venueNameField;
    @FXML private TextField addressField;
    @FXML private TextField cityField;
    @FXML private ComboBox<String> countryComboBox;
    @FXML private GridPane newVenueForm;

    // підтягуєм місця і настроюєм поля для нового місця
    @FXML
    private void initialize() {
        countryComboBox.getItems().setAll(Locale.getISOCountries());
        var venueDao = DaoFactory.INSTANCE.getVenueDao();
        // порядок той самий, шоб по індексу знайти місце
        venues = venueDao.findAll();
        for (Venue venue : venues) {
            venueComboBox.getItems().add(venue.name() + " – " + venue.address() + ", " + venue.city() + ", "
                    + venue.countryCode());
        }
        venueComboBox.getItems().add(NEW_VENUE);

        // поля з'являються тільки якшо додаєм нове місце
        newVenueForm.visibleProperty().bind(venueComboBox.valueProperty().isEqualTo(NEW_VENUE));
        newVenueForm.managedProperty().bind(newVenueForm.visibleProperty());
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public boolean isSaved() {
        return saved;
    }

    // провіряєм форму і зберігаєм термін на готовому або новому місці
    @FXML
    private void save() {
        int index = venueComboBox.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showError("Vyberte miesto konania.");
            return;
        }

        LocalDateTime startsAt;
        try {
            // шоб підхопило і дату, яку вписали вручну
            datePicker.commitValue();
            if (datePicker.getValue() == null) {
                showError("Vyberte dátum.");
                return;
            }
            startsAt = LocalDateTime.of(datePicker.getValue(), LocalTime.parse(timeField.getText().strip()));
        } catch (DateTimeParseException exception) {
            showError("Zadajte platný dátum a čas vo formáte HH:mm.");
            return;
        }

        var sessionDao = DaoFactory.INSTANCE.getGameSessionDao();
        try {
            if (NEW_VENUE.equals(venueComboBox.getValue())) {
                String name = venueNameField.getText().strip();
                String address = addressField.getText().strip();
                String city = cityField.getText().strip();
                String country = countryComboBox.getValue();
                if (name.isEmpty() || address.isEmpty() || city.isEmpty() || country == null) {
                    showError("Vyplňte všetky údaje o novom mieste.");
                    return;
                }
                // зберігаєм місце і термін разом
                sessionDao.createWithNewVenue(groupId, startsAt, name, address, city, country);
            } else {
                // для готового місця берем його ID
                sessionDao.create(groupId, venues.get(index).id(), startsAt);
            }
        } catch (DataAccessException | TransactionException exception) {
            showError("Termín sa nepodarilo uložiť.");
            return;
        }
        saved = true;
        cancel();
    }

    private void showError(String message) {
        var alert = new Alert(Alert.AlertType.ERROR, message);
        alert.initOwner(venueComboBox.getScene().getWindow());
        alert.showAndWait();
    }

    @FXML
    private void cancel() {
        venueComboBox.getScene().getWindow().hide();
    }
}
