package org.example.controller;

import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.GridPane;
import org.example.dao.DaoFactory;
import org.example.dao.VenueDao;
import org.example.entity.Venue;

public class NewSessionController {
    private static final VenueOption NEW_VENUE = new VenueOption(null);

    @FXML private ComboBox<VenueOption> venueComboBox;
    @FXML private ComboBox<String> countryComboBox;
    @FXML private GridPane newVenueForm;

    @FXML
    private void initialize() {
        var venueDao = new VenueDao(DaoFactory.INSTANCE.getJdbcTemplate());
        for (Venue venue : venueDao.findAll()) {
            venueComboBox.getItems().add(new VenueOption(venue));
        }
        venueComboBox.getItems().add(NEW_VENUE);
        countryComboBox.getItems().setAll(Locale.getISOCountries());

        newVenueForm.visibleProperty().bind(venueComboBox.valueProperty().isEqualTo(NEW_VENUE));
        newVenueForm.managedProperty().bind(newVenueForm.visibleProperty());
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
            return venue.name() + " – " + venue.address() + ", " + venue.city() + ", " + venue.countryCode();
        }
    }
}
