package org.example.dao;

import java.time.LocalDateTime;
import java.util.List;
import org.example.entity.GameSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

public class GameSessionDao {
    private final JdbcTemplate jdbcTemplate;

    public GameSessionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<GameSession> findByGroupId(int groupId) {
        return jdbcTemplate.query(
                "SELECT id, group_id, venue_id, starts_at, winner_id FROM game_session WHERE group_id = ? ORDER BY starts_at",
                (row, rowNumber) -> new GameSession(
                        row.getInt("id"),
                        row.getInt("group_id"),
                        row.getInt("venue_id"),
                        row.getObject("starts_at", LocalDateTime.class),
                        row.getObject("winner_id", Integer.class)),
                groupId);
    }

    public List<SessionDetails> findDetailsByGroupId(int groupId) {
        return jdbcTemplate.query("""
                SELECT s.id, s.starts_at, g.name AS group_name, g.max_players,
                       concat_ws(', ', v.address, v.city) AS address, v.country_code,
                       (SELECT count(*) FROM session_player p WHERE p.session_id = s.id) AS player_count,
                       winner.name AS winner_name
                FROM game_session s
                JOIN game_group g ON g.id = s.group_id
                JOIN venue v ON v.id = s.venue_id
                LEFT JOIN "user" winner ON winner.id = s.winner_id
                WHERE s.group_id = ?
                ORDER BY s.starts_at, s.id
                """,
                (row, rowNumber) -> new SessionDetails(
                        row.getInt("id"),
                        row.getObject("starts_at", LocalDateTime.class),
                        row.getString("group_name"),
                        row.getString("address"),
                        row.getString("country_code"),
                        row.getLong("player_count"),
                        row.getInt("max_players"),
                        row.getString("winner_name")),
                groupId);
    }

    public int create(int groupId, int venueId, LocalDateTime startsAt) {
        return jdbcTemplate.queryForObject("""
                INSERT INTO game_session (group_id, venue_id, starts_at)
                VALUES (?, ?, ?)
                RETURNING id
                """, Integer.class, groupId, venueId, startsAt);
    }

    public int createWithNewVenue(int groupId, LocalDateTime startsAt,
                                  String name, String address, String city, String countryCode) {
        var venueDao = new VenueDao(jdbcTemplate);
        var transaction = new TransactionTemplate(new DataSourceTransactionManager(jdbcTemplate.getDataSource()));
        return transaction.execute(status -> {
            int venueId = venueDao.create(name, address, city, countryCode);
            return create(groupId, venueId, startsAt);
        });
    }

    public boolean delete(int sessionId, int adminId) {
        return jdbcTemplate.update("""
                DELETE FROM game_session s
                WHERE s.id = ?
                  AND EXISTS (SELECT 1 FROM member m
                              WHERE m.group_id = s.group_id AND m.user_id = ? AND m.is_admin)
                """, sessionId, adminId) == 1;
    }

    public boolean recordWinner(int sessionId, int winnerId, int adminId) {
        return jdbcTemplate.update("""
                UPDATE game_session s
                SET winner_id = p.user_id
                FROM session_player p
                WHERE s.id = ? AND p.session_id = s.id AND p.user_id = ?
                  AND s.starts_at < LOCALTIMESTAMP
                  AND EXISTS (SELECT 1 FROM member m
                              WHERE m.group_id = s.group_id AND m.user_id = ? AND m.is_admin)
                """, sessionId, winnerId, adminId) == 1;
    }

    public List<LeaderboardEntry> findLeaderboardByGroupId(int groupId) {
        return jdbcTemplate.query("""
                WITH results AS (
                    SELECT p.user_id, count(*) AS games_played,
                           count(*) FILTER (WHERE p.user_id = s.winner_id) AS wins
                    FROM game_session s
                    JOIN session_player p ON p.session_id = s.id
                    WHERE s.group_id = ? AND s.starts_at < LOCALTIMESTAMP AND s.winner_id IS NOT NULL
                    GROUP BY p.user_id
                ), players AS (
                    SELECT user_id FROM member WHERE group_id = ?
                    UNION
                    SELECT user_id FROM results
                )
                SELECT u.name, COALESCE(r.games_played, 0) AS games_played, COALESCE(r.wins, 0) AS wins,
                       round(100.0 * r.wins / r.games_played)::integer AS win_percent
                FROM players p
                JOIN "user" u ON u.id = p.user_id
                LEFT JOIN results r ON r.user_id = p.user_id
                ORDER BY wins DESC, win_percent DESC NULLS LAST, u.name, u.id
                """, (row, rowNumber) -> new LeaderboardEntry(
                        rowNumber + 1,
                        row.getString("name"),
                        row.getLong("games_played"),
                        row.getLong("wins"),
                        row.getObject("win_percent", Integer.class)),
                groupId, groupId);
    }

    public record SessionDetails(int id, LocalDateTime startsAt, String groupName, String address, String countryCode,
                                 long playerCount, int maxPlayers, String winnerName) {
    }

    public record LeaderboardEntry(int rank, String playerName, long gamesPlayed, long wins, Integer winPercent) {
    }
}
