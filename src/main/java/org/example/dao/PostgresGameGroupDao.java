package org.example.dao;

import org.example.entity.GameGroup;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

public class PostgresGameGroupDao implements GameGroupDao {
    private final JdbcOperations jdbc;

    public PostgresGameGroupDao(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<GameGroup> findAll() {
        String sql = """
                SELECT id, name, game, category_id, city, country_code, min_players, max_players
                FROM game_group
                ORDER BY name
                """;

        RowMapper<GameGroup> mapper = (row, rowNumber) -> new GameGroup(
                row.getInt("id"),
                row.getString("name"),
                row.getString("game"),
                row.getInt("category_id"),
                row.getString("city"),
                row.getString("country_code"),
                row.getInt("min_players"),
                row.getInt("max_players")
        );

        return jdbc.query(sql, mapper);
    }
}
