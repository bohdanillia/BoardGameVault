package org.example.controller;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import org.example.dao.DaoFactory;
import org.example.dao.GameSessionDao;
import org.example.dao.VenueDao;
import org.example.entity.Venue;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.TransactionException;

public class NewSessionController {
    private static final VenueOption NEW_VENUE = new VenueOption(null);

    private int groupId;
    private Integer createdSessionId;

    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private ComboBox<VenueOption> venueComboBox;
    @FXML private TextField venueNameField;
    @FXML private TextField addressField;
    @FXML private TextField cityField;
    @FXML private TextField countryField;
    @FXML private GridPane newVenueForm;

    @FXML
    private void initialize() {
        CountrySuggestions.attach(countryField);
        var venueDao = new VenueDao(DaoFactory.INSTANCE.getJdbcTemplate());
        for (Venue venue : venueDao.findAll()) {
            venueComboBox.getItems().add(new VenueOption(venue));
        }
        venueComboBox.getItems().add(NEW_VENUE);

        newVenueForm.visibleProperty().bind(venueComboBox.valueProperty().isEqualTo(NEW_VENUE));
        newVenueForm.managedProperty().bind(newVenueForm.visibleProperty());
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public Integer getCreatedSessionId() {
        return createdSessionId;
    }

    @FXML
    private void save() {
        var option = venueComboBox.getValue();
        if (option == null) {
            showError("Vyberte miesto konania.");
            return;
        }

        LocalDateTime startsAt;
        try {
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

        var sessionDao = new GameSessionDao(DaoFactory.INSTANCE.getJdbcTemplate());
        try {
            if (option == NEW_VENUE) {
                String name = venueNameField.getText().strip();
                String address = addressField.getText().strip();
                String city = cityField.getText().strip();
                String country = countryField.getText().strip();
                if (name.isEmpty() || address.isEmpty() || city.isEmpty() || country.isEmpty()) {
                    showError("Vyplňte všetky údaje o novom mieste.");
                    return;
                }
                String countryCode = Arrays.stream(Locale.getISOCountries())
                        .filter(code -> Venue.countryName(code).equalsIgnoreCase(country))
                        .findFirst().orElse(null);
                if (countryCode == null) {
                    showError("Zadajte názov krajiny.");
                    return;
                }
                createdSessionId = sessionDao.createWithNewVenue(groupId, startsAt, name, address, city, countryCode);
            } else {
                createdSessionId = sessionDao.create(groupId, option.venue().id(), startsAt);
            }
        } catch (DataAccessException | TransactionException exception) {
            showError("Termín sa nepodarilo uložiť.");
            return;
        }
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

    private record VenueOption(Venue venue) {
        @Override
        public String toString() {
            if (venue == null) {
                return "+ Pridať nové miesto";
            }
            return venue.name() + " – " + venue.address() + ", " + venue.city() + ", "
                    + Venue.countryName(venue.countryCode());
        }
    }
}
