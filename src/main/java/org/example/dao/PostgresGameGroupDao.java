package org.example.dao;

import org.example.entity.GameGroup;
import org.example.GameGroupSearchResult;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.RowMapper;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostgresGameGroupDao implements GameGroupDao {
    private final JdbcOperations jdbc;

    public PostgresGameGroupDao(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<String, Integer> findCategoryIdsByName() {
        return jdbc.query("SELECT id, name FROM game_category", rows -> {
            Map<String, Integer> ids = new HashMap<>();
            while (rows.next()) {
                ids.put(rows.getString("name"), rows.getInt("id"));
            }
            return ids;
        });
    }

    @Override
    public List<GameGroup> findAll() {
        String sql = """
                SELECT id, name, game, category_id, min_players, max_players
                FROM game_group
                ORDER BY name
                """;

        RowMapper<GameGroup> mapper = (row, rowNumber) -> new GameGroup(
                row.getInt("id"),
                row.getString("name"),
                row.getString("game"),
                row.getInt("category_id"),
                row.getInt("min_players"),
                row.getInt("max_players")
        );

        return jdbc.query(sql, mapper);
    }
    // DISTINCT ON reference: https://www.postgresql.org/docs/18/sql-select.html#SQL-DISTINCT
    @Override
    public List<GameGroupSearchResult> search(Integer categoryId, String city, String country, String address) {
        // Перший рядок для кожної групи містить її найближчий термін.
        String sql = """
            SELECT DISTINCT ON (game_group.id)
                   game_group.id, game_group.name, game_group.game,
                   game_session.starts_at, venue.address
            FROM game_group
            LEFT JOIN game_session ON game_group.id = game_session.group_id
                                  AND game_session.starts_at > LOCALTIMESTAMP
            LEFT JOIN venue ON game_session.venue_id = venue.id
            WHERE game_group.category_id = COALESCE(?, game_group.category_id)
              AND (? OR (
                   game_session.id IS NOT NULL
                   AND venue.city ILIKE ?
                   AND (? = '' OR venue.country_code = ?)
                   AND venue.address ILIKE ?
              ))
            ORDER BY game_group.id, game_session.starts_at, game_session.id
            """;

        RowMapper<GameGroupSearchResult> mapper = (row, rowNumber) ->
                new GameGroupSearchResult(
                        row.getInt("id"),
                        row.getString("name"),
                        row.getString("game"),
                        row.getObject("starts_at", LocalDateTime.class),
                        row.getString("address")
                );
        boolean noFilters = categoryId == null && city.isBlank() && country.isBlank() && address.isBlank();
        return jdbc.query(sql, mapper, categoryId, noFilters, "%" + city.strip() + "%",
                country, country, "%" + address.strip() + "%");
    }

    @Override
    public List<MyGroup> findForUser(int userId) {
        String sql = """
                SELECT game_group.id, game_group.name, game_group.game, member.is_admin
                FROM game_group
                JOIN member ON member.group_id = game_group.id
                WHERE member.user_id = ?
                ORDER BY game_group.name, game_group.id
                """;
        return jdbc.query(sql, (row, rowNumber) -> new MyGroup(
                row.getInt("id"),
                row.getString("name"),
                row.getString("game"),
                row.getBoolean("is_admin")
        ), userId);
    }

    @Override
    public int create(GameGroup group) {
        String sql = """
                INSERT INTO game_group (name, game, category_id, min_players, max_players)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;
        return jdbc.queryForObject(sql, Integer.class, group.name(), group.game(), group.categoryId(),
                group.minPlayers(), group.maxPlayers());
    }

    @Override
    public boolean deleteAsAdmin(int groupId, int userId) {
        //  повертає рядок із 1, якщо знаходить членство адміністратора та перевіряє, чи є хоча б один такий рядок
        return jdbc.update("""
                DELETE FROM game_group
                WHERE id = ? AND EXISTS (
                    SELECT 1 FROM member WHERE group_id = game_group.id AND user_id = ? AND is_admin
                )
                """, groupId, userId) == 1;
    }
}
