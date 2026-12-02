package org.example.dao;

import org.example.entity.GameCategory;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

public class PostgresGameCategoryDao implements GameCategoryDao{
    private final JdbcOperations jdbc;

    public PostgresGameCategoryDao(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<GameCategory> findAll() {
        String sql = "SELECT id, name FROM game_category ORDER BY name";

        RowMapper<GameCategory> mapper = (row, rowNumber) ->
                new GameCategory(row.getInt("id"), row.getString("name"));

        return jdbc.query(sql, mapper);
    }
}
