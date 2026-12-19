package org.example.entity;

public record GameGroup(int id, String name, String game, int categoryId, int minPlayers, int maxPlayers) {
}
