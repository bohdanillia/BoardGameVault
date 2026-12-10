package org.example.controller;

import org.example.entity.Venue;

import java.text.Collator;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

record CountryOption(String code, String name) {
    private static final Collator SLOVAK_ORDER = Collator.getInstance(Locale.forLanguageTag("sk"));
    static final List<CountryOption> COUNTRIES = Arrays.stream(Locale.getISOCountries())
            .map(code -> new CountryOption(code, Venue.countryName(code)))
            .sorted((first, second) -> SLOVAK_ORDER.compare(first.name(), second.name()))
            .toList();

    @Override
    public String toString() {
        return name;
    }
}
