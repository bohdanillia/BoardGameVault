package sk.boardgamevault.web;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "game_group")
public class GameGroup {
    @Id
    private Integer id;
    private String name;
    private String game;
    private int minPlayers;
    private int maxPlayers;

    protected GameGroup() {
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getGame() { return game; }
    public int getMinPlayers() { return minPlayers; }
    public int getMaxPlayers() { return maxPlayers; }
}
