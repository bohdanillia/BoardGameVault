package org.example.dao;

import java.time.LocalDateTime;
import java.util.List;
import org.example.model.GameSession;
import org.springframework.jdbc.core.JdbcTemplate;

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
}
