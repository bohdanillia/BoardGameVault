package org.example.dao;

import java.time.LocalDateTime;
import java.util.List;
import org.example.dao.GameSessionDao.LeaderboardEntry;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class GameSessionDaoTest {
    @Test
    void readsSessionAtMedickaFromPostgres() {
        var gameSessionDao = new PostgresGameSessionDao(PostgresTestFixture.JDBC);
        for (var session : gameSessionDao.findDetailsByGroupId(1)) {
            if (session.address().equals("Medická 6, Košice")) {
                assertEquals("SK", session.countryCode());
                assertEquals(3L, session.playerCount());
                assertEquals(4, session.maxPlayers());
                return;
            }
        }
        fail("No session at Medická 6");
    }

    // провіряєм збереження терміну на готовому і новому місці
    @Test
    void savesSessionsWithExistingAndNewVenues() {
        var jdbc = PostgresTestFixture.JDBC;
        var gameSessionDao = new PostgresGameSessionDao(jdbc);
        var startsAt = LocalDateTime.of(2026, 12, 24, 18, 0);
        String venueName = "Test venue";
        int existingSessionId = gameSessionDao.create(1, 3, startsAt);
        Integer newSessionId = null;
        try {
            assertEquals(3, jdbc.queryForObject( // перевіряєм для місця яке існує
                    "SELECT venue_id FROM game_session WHERE id = ?", Integer.class, existingSessionId));
            newSessionId = gameSessionDao.createWithNewVenue(1, startsAt, venueName, "Test 1", "Košice", "SK");
            assertEquals(venueName, jdbc.queryForObject("""
                    SELECT v.name FROM game_session s JOIN venue v ON v.id = s.venue_id WHERE s.id = ?
                    """, String.class, newSessionId));
        } finally {
            jdbc.update("DELETE FROM game_session WHERE id IN (?, ?)", existingSessionId, newSessionId);
            jdbc.update("DELETE FROM venue WHERE name = ?", venueName);
        }
    }

    // провіряєм, шо нове місце відкотиться, якшо термін не зберігся
    @Test
    void rollsBackNewVenueWhenSessionCannotBeSaved() {
        var jdbc = PostgresTestFixture.JDBC;
        var gameSessionDao = new PostgresGameSessionDao(jdbc);
        var startsAt = LocalDateTime.of(2026, 12, 24, 18, 0);
        String venueName = "Rolled back test venue";

        // групи з ID -1 нема, тому нове місце має відкотитись
        assertThrows(DataIntegrityViolationException.class,
                () -> gameSessionDao.createWithNewVenue(-1, startsAt, venueName, "Test 2", "Košice", "SK"));
        assertEquals(0, jdbc.queryForObject(
                "SELECT count(*) FROM venue WHERE name = ?", Integer.class, venueName));
    }

    // провіряєм, хто і в якому терміні може записати переможця
    @Test
    void recordsWinnerOnlyForSignedUpPlayerOfPastSession() {
        var jdbc = PostgresTestFixture.JDBC;
        var gameSessionDao = new PostgresGameSessionDao(jdbc);
        var sessionPlayerDao = new PostgresSessionPlayerDao(jdbc);
        var now = LocalDateTime.now();
        int pastSession = gameSessionDao.create(1, 3, now.minusDays(2));
        Integer futureSession = null;
        try {
            futureSession = gameSessionDao.create(1, 3, now.plusDays(2));
            jdbc.update("INSERT INTO session_player (session_id, user_id) VALUES (?, 2), (?, 4)",
                    pastSession, futureSession);

            // На минулий термін записана тільки Яна.
            assertEquals(List.of(new SessionPlayerDao.PlayerChoice(2, "Jana")),
                    sessionPlayerDao.findPlayersForPastSession(pastSession));
            // Для майбутнього терміну список кандидатів порожній.
            assertTrue(sessionPlayerDao.findPlayersForPastSession(futureSession).isEmpty());
            // Гравець 4 записаний на інший термін.
            assertFalse(gameSessionDao.recordWinner(pastSession, 4, 1));
            // Майбутній термін ще не почався.
            assertFalse(gameSessionDao.recordWinner(futureSession, 4, 1));
            // Яна пробує записати переможця, але вона не адмін.
            assertFalse(gameSessionDao.recordWinner(pastSession, 2, 2));
            // Адмін записує Яну, яка була записана на цей минулий термін.
            assertTrue(gameSessionDao.recordWinner(pastSession, 2, 1));

            String winner = null;
            for (var session : gameSessionDao.findDetailsByGroupId(1)) {
                if (session.id() == pastSession) {
                    winner = session.winnerName();
                    break;
                }
            }
            // При читанні терміну з бази переможницею є Яна.
            assertEquals("Jana", winner);
        } finally {
            jdbc.update("DELETE FROM game_session WHERE id IN (?, ?)", pastSession, futureSession);
        }
    }

    // провіряєм рейтинг до і після запису переможця
    @Test
    void leaderboardCountsOnlyPastSessionsWithRecordedWinners() {
        var jdbc = PostgresTestFixture.JDBC;
        var gameSessionDao = new PostgresGameSessionDao(jdbc);
        var now = LocalDateTime.now();
        int pastSession = gameSessionDao.create(1, 3, now.minusDays(2));
        Integer futureSession = null;
        try {
            futureSession = gameSessionDao.create(1, 3, now.plusDays(2));
            jdbc.update("INSERT INTO session_player (session_id, user_id) VALUES (?, 1), (?, 4), (?, 4)",
                    pastSession, pastSession, futureSession);
            // навіть з переможцем майбутній термін в рейтинг не йде
            jdbc.update("UPDATE game_session SET winner_id = 4 WHERE id = ?", futureSession);

            // Поки рахуємо лише попередні ігри, у яких уже є переможець.
            assertEquals(List.of(
                    new LeaderboardEntry(1, "Jana", 3, 2, 67),
                    new LeaderboardEntry(2, "Illia", 3, 1, 33),
                    new LeaderboardEntry(3, "Pavlo", 3, 0, 0)
            ), gameSessionDao.findLeaderboardByGroupId(1));

            // Адмін успішно записує Марека переможцем минулого терміну.
            assertTrue(gameSessionDao.recordWinner(pastSession, 4, 1));
            // Марек отримує гру й перемогу, а Ілля отримує ще одну гру.
            assertEquals(List.of(
                    new LeaderboardEntry(1, "Jana", 3, 2, 67),
                    new LeaderboardEntry(2, "Marek", 1, 1, 100),
                    new LeaderboardEntry(3, "Illia", 4, 1, 25),
                    new LeaderboardEntry(4, "Pavlo", 3, 0, 0)
            ), gameSessionDao.findLeaderboardByGroupId(1));
            // У другої групи немає минулих ігор із переможцем.
            assertTrue(gameSessionDao.findLeaderboardByGroupId(2).isEmpty());
        } finally {
            jdbc.update("DELETE FROM game_session WHERE id IN (?, ?)", pastSession, futureSession);
        }
    }
}
