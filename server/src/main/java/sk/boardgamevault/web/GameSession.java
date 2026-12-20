package sk.boardgamevault.web;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_session")
public class GameSession {
    @Id
    private Integer id;
    private Integer groupId;
    private LocalDateTime startsAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venue_id")
    private Venue venue;

    protected GameSession() {
    }

    public Integer getId() { return id; }
    public LocalDateTime getStartsAt() { return startsAt; }
    public Venue getVenue() { return venue; }
}
