package org.example.dao;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameSessionDaoTest {
    @Test
    void readsSessionAtMedickaFromPostgres() {
        var dao = new GameSessionDao(PostgresTestFixture.JDBC);
        var session = dao.findDetailsByGroupId(1).stream()
                .filter(item -> item.address().equals("Medická 6, Košice, SK"))
                .findFirst()
                .orElseThrow();

        assertEquals(3L, session.playerCount());
        assertEquals(4, session.maxPlayers());
    }

    @Test
    void savesSessionsWithExistingAndNewVenues() {
        var jdbc = PostgresTestFixture.JDBC;
        var dao = new GameSessionDao(jdbc);
        var startsAt = LocalDateTime.of(2026, 12, 24, 18, 0);
        String venueName = "Test venue";
        int existingSessionId = dao.create(1, 3, startsAt);
        Integer newSessionId = null;
        try {
            assertEquals(3, jdbc.queryForObject(
                    "SELECT venue_id FROM game_session WHERE id = ?", Integer.class, existingSessionId));
            newSessionId = dao.createWithNewVenue(1, startsAt, venueName, "Test 1", "Košice", "SK");
            assertEquals(venueName, jdbc.queryForObject("""
                    SELECT v.name FROM game_session s JOIN venue v ON v.id = s.venue_id WHERE s.id = ?
                    """, String.class, newSessionId));
        } finally {
            jdbc.update("DELETE FROM game_session WHERE id IN (?, ?)", existingSessionId, newSessionId);
            jdbc.update("DELETE FROM venue WHERE name = ?", venueName);
        }
    }

    @Test
    void rollsBackNewVenueWhenSessionCannotBeSaved() {
        var jdbc = PostgresTestFixture.JDBC;
        var dao = new GameSessionDao(jdbc);
        var startsAt = LocalDateTime.of(2026, 12, 24, 18, 0);
        String venueName = "Rolled back test venue";

        assertThrows(DataIntegrityViolationException.class,
                () -> dao.createWithNewVenue(-1, startsAt, venueName, "Test 2", "Košice", "SK"));
        assertEquals(0, jdbc.queryForObject(
                "SELECT count(*) FROM venue WHERE name = ?", Integer.class, venueName));
    }
}
