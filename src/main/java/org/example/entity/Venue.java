package org.example.entity;

import java.util.Locale;

public record Venue(int id, String name, String address, String city, String countryCode) {
    public static String countryName(String code) {
        return Locale.of("", code).getDisplayCountry(Locale.forLanguageTag("sk"));
    }
}
