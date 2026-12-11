package org.example.entity;

public enum GameCategory {
    STRATEGY("Strategická"),
    FAMILY("Rodinná"),
    CARD_GAMES("Kartová"),
    PARTY("Párty"),
    COOPERATIVE("Kooperatívna"),
    OTHER("Iné");

    private final String gameCategoryName;

    GameCategory(String gameCategoryName) {
        this.gameCategoryName = gameCategoryName;
    }

    public String gameCategoryName() {
        return gameCategoryName;
    }
}
