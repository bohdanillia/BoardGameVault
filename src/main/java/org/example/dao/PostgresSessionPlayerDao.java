package org.example.dao;

import java.util.List;
import org.example.entity.SessionPlayer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

public class PostgresSessionPlayerDao implements SessionPlayerDao {
    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transaction;

    public PostgresSessionPlayerDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        transaction = new TransactionTemplate(new DataSourceTransactionManager(jdbcTemplate.getDataSource()));
        transaction.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
    }

    @Override
    public List<SessionPlayer> findBySessionId(int sessionId) {
        return jdbcTemplate.query(
                "SELECT id, session_id, user_id FROM session_player WHERE session_id = ? ORDER BY id",
                (row, rowNumber) -> new SessionPlayer(
                        row.getInt("id"),
                        row.getInt("session_id"),
                        row.getInt("user_id")),
                sessionId);
    }

    @Override
    public List<PlayerChoice> findPlayersForPastSession(int sessionId) {
        return jdbcTemplate.query("""
                SELECT u.id, u.name
                FROM session_player p
                JOIN "user" u ON u.id = p.user_id
                JOIN game_session s ON s.id = p.session_id
                WHERE s.id = ? AND s.starts_at < LOCALTIMESTAMP
                ORDER BY u.name, u.id
                """, (row, rowNumber) -> new PlayerChoice(row.getInt("id"), row.getString("name")), sessionId);
    }

    @Override
    public boolean signUp(int sessionId, int userId) {
        return Boolean.TRUE.equals(transaction.execute(status -> {
            // Signup and member removal take turns for the same group.
            jdbcTemplate.queryForList("""
                    SELECT g.id FROM game_group g
                    JOIN game_session s ON s.group_id = g.id
                    WHERE s.id = ? FOR UPDATE OF g
                    """, Integer.class, sessionId);

            return jdbcTemplate.update("""
                    INSERT INTO session_player (session_id, user_id)
                    SELECT s.id, m.user_id
                    FROM game_session s
                    JOIN game_group g ON g.id = s.group_id
                    JOIN member m ON m.group_id = g.id
                    WHERE s.id = ? AND m.user_id = ?
                      AND s.starts_at > LOCALTIMESTAMP
                      AND (SELECT count(*) FROM session_player p WHERE p.session_id = s.id) < g.max_players
                    ON CONFLICT (session_id, user_id) DO NOTHING
                    """, sessionId, userId) == 1;
        }));
    }

    @Override
    public boolean withdraw(int sessionId, int userId) {
        return jdbcTemplate.update("""
                DELETE FROM session_player
                WHERE session_id = ? AND user_id = ?
                  AND session_id IN (SELECT id FROM game_session WHERE starts_at > LOCALTIMESTAMP)
                """, sessionId, userId) == 1;
    }
}
