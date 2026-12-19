package sk.boardgamevault.web;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SessionApiController {
    private final JdbcClient jdbc;

    SessionApiController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/api/groups/{groupId}/sessions")
    List<SessionDetails> listSessions(@PathVariable int groupId) {
        return jdbc.sql("""
                SELECT s.id, s.starts_at, g.name AS group_name, g.max_players,
                       concat_ws(', ', v.address, v.city) AS address, v.country_code,
                       (SELECT count(*) FROM session_player p WHERE p.session_id = s.id) AS player_count,
                       winner.name AS winner_name
                FROM game_session s
                JOIN game_group g ON g.id = s.group_id
                JOIN venue v ON v.id = s.venue_id
                LEFT JOIN "user" winner ON winner.id = s.winner_id
                WHERE s.group_id = :groupId
                ORDER BY s.starts_at, s.id
                """)
                .param("groupId", groupId)
                .query((row, rowNumber) -> new SessionDetails(
                        row.getInt("id"),
                        row.getObject("starts_at", LocalDateTime.class),
                        row.getString("group_name"),
                        row.getString("address"),
                        row.getString("country_code"),
                        row.getLong("player_count"),
                        row.getInt("max_players"),
                        row.getString("winner_name")))
                .list();
    }

    record SessionDetails(int id, LocalDateTime startsAt, String groupName, String address, String countryCode,
                          long playerCount, int maxPlayers, String winnerName) {
    }
}
