package org.example.controller;

import java.text.Collator;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Popup;
import org.example.entity.Venue;

final class CountrySuggestions {
    static final List<String> COUNTRIES = Arrays.stream(Locale.getISOCountries())
            .map(Venue::countryName)
            .sorted(Collator.getInstance(Locale.forLanguageTag("sk")))
            .toList();

    static void attach(TextField field) {
        var suggestions = new ListView<String>();
        suggestions.setPrefHeight(75);
        var popup = new Popup();
        popup.getContent().add(suggestions);
        popup.setAutoHide(true);
        popup.setConsumeAutoHidingEvents(false);

        field.textProperty().addListener((observable, oldText, newText) -> {
            String query = newText.strip().toLowerCase(Locale.ROOT);
            if (query.isEmpty() || COUNTRIES.stream().anyMatch(query::equalsIgnoreCase)) {
                popup.hide();
                return;
            }
            var matches = COUNTRIES.stream()
                    .filter(name -> name.toLowerCase(Locale.ROOT).contains(query))
                    .toList();
            suggestions.getItems().setAll(matches);

            var bounds = field.localToScreen(field.getBoundsInLocal());
            if (matches.isEmpty() || bounds == null) {
                popup.hide();
            } else if (!popup.isShowing()) {
                suggestions.setPrefWidth(field.getWidth());
                popup.show(field, bounds.getMinX(), bounds.getMaxY());
            }
        });

        Runnable selectCountry = () -> {
            String country = suggestions.getSelectionModel().getSelectedItem();
            if (country != null) {
                field.setText(country);
                field.requestFocus();
            }
        };
        suggestions.setOnMouseClicked(event -> selectCountry.run());
        suggestions.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                selectCountry.run();
                event.consume();
            }
        });
        field.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.DOWN && popup.isShowing()) {
                suggestions.getSelectionModel().selectFirst();
                suggestions.requestFocus();
                event.consume();
            } else if (event.getCode() == KeyCode.TAB) {
                popup.hide();
            }
        });
    }
}
