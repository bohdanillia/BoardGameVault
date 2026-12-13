package org.example.dao;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

public class PostgresGameSessionDao implements GameSessionDao {
    private final JdbcTemplate jdbcTemplate;

    public PostgresGameSessionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // збираєм дані для таблиці термінів, навіть якшо переможця ще нема
    @Override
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
                // з кожного рядка робим один об'єкт для таблиці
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

    @Override
    public int create(int groupId, int venueId, LocalDateTime startsAt) {
        // постгрес сам генерує і вертає ID терміну
        return jdbcTemplate.queryForObject("""
                INSERT INTO game_session (group_id, venue_id, starts_at)
                VALUES (?, ?, ?)
                RETURNING id
                """, Integer.class, groupId, venueId, startsAt);
    }

    // зберігаєм нове місце і термін в одній транзакції
    @Override
    public int createWithNewVenue(int groupId, LocalDateTime startsAt,
                                  String name, String address, String city, String countryCode) {
        var venueDao = new PostgresVenueDao(jdbcTemplate);
        // якшо термін не збережеться, нове місце теж відкотиться
        var transaction = new TransactionTemplate(new DataSourceTransactionManager(jdbcTemplate.getDataSource()));
        return transaction.execute(status -> {
            int venueId = venueDao.create(name, address, city, countryCode);
            return create(groupId, venueId, startsAt);
        });
    }

    // видаляєм термін, якшо юзер адмін цієї групи
    @Override
    public boolean delete(int sessionId, int adminId) {
        return jdbcTemplate.update("""
                DELETE FROM game_session s
                WHERE s.id = ?
                  AND EXISTS (SELECT 1 FROM member m
                              WHERE m.group_id = s.group_id AND m.user_id = ? AND m.is_admin)
                """, sessionId, adminId) == 1;
    }

    // даєм адміну записати переможця з учасників минулого терміну
    @Override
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

    // рахуєм ігри, перемоги і відсоток по минулих термінах з переможцем
    @Override
    public List<LeaderboardEntry> findLeaderboardByGroupId(int groupId) {
        return jdbcTemplate.query("""
                SELECT u.name, count(*) AS games_played,
                       count(*) FILTER (WHERE p.user_id = s.winner_id) AS wins,
                       round(100.0 * count(*) FILTER (WHERE p.user_id = s.winner_id)
                             / count(*))::integer AS win_percent
                FROM game_session s
                JOIN session_player p ON p.session_id = s.id
                JOIN "user" u ON u.id = p.user_id
                WHERE s.group_id = ? AND s.starts_at < LOCALTIMESTAMP AND s.winner_id IS NOT NULL
                GROUP BY u.id
                ORDER BY wins DESC, win_percent DESC, u.name, u.id
                """, (row, rowNumber) -> new LeaderboardEntry(
                        // рядки йдуть з нуля, а місця з одиниці
                        rowNumber + 1,
                        row.getString("name"),
                        row.getLong("games_played"),
                        row.getLong("wins"),
                        row.getInt("win_percent")),
                groupId);
    }
}
