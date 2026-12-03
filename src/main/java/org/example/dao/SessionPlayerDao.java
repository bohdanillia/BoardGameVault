package org.example.dao;

import java.util.List;
import org.example.entity.SessionPlayer;
import org.springframework.jdbc.core.JdbcTemplate;

public class SessionPlayerDao {
    private final JdbcTemplate jdbcTemplate;

    public SessionPlayerDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<SessionPlayer> findBySessionId(int sessionId) {
        return jdbcTemplate.query(
                "SELECT id, session_id, user_id FROM session_player WHERE session_id = ? ORDER BY id",
                (row, rowNumber) -> new SessionPlayer(
                        row.getInt("id"),
                        row.getInt("session_id"),
                        row.getInt("user_id")),
                sessionId);
    }
}
