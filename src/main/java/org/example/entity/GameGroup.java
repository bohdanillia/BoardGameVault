package org.example.entity;

public record GameGroup(int id, String name, String game, int categoryId, String city,
                        String countryCode, int minPlayers, int maxPlayers) {
}
