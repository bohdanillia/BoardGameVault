package sk.boardgamevault.web.sessions;

import java.util.Set;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SignupService {
    private final JdbcClient jdbc;

    SignupService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public boolean isMember(int groupId, String email) {
        return jdbc.sql("""
                SELECT EXISTS (
                    SELECT 1 FROM member m JOIN "user" u ON u.id = m.user_id
                    WHERE m.group_id = :groupId AND u.email = :email
                )
                """).param("groupId", groupId).param("email", email).query(Boolean.class).single();
    }

    public Set<Integer> signedUpSessions(int groupId, String email) {
        return jdbc.sql("""
                SELECT p.session_id FROM session_player p
                JOIN game_session s ON s.id = p.session_id
                JOIN "user" u ON u.id = p.user_id
                WHERE s.group_id = :groupId AND u.email = :email
                """).param("groupId", groupId).param("email", email).query(Integer.class).set();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public String signUp(int groupId, int sessionId, String email) {
        var capacity = jdbc.sql("""
                SELECT max_players FROM game_group WHERE id = :groupId FOR UPDATE
                """).param("groupId", groupId).query(Integer.class).optional();
        if (capacity.isEmpty()) {
            return "This session is unavailable.";
        }

        var session = jdbc.sql("""
                SELECT id FROM game_session
                WHERE id = :sessionId AND group_id = :groupId AND starts_at > clock_timestamp()::timestamp
                FOR KEY SHARE
                """).param("sessionId", sessionId).param("groupId", groupId).query(Integer.class).optional();
        if (session.isEmpty()) {
            return "This session is unavailable.";
        }

        var user = jdbc.sql("""
                SELECT m.user_id FROM member m JOIN "user" u ON u.id = m.user_id
                WHERE m.group_id = :groupId AND u.email = :email FOR KEY SHARE OF m
                """).param("groupId", groupId).param("email", email).query(Integer.class).optional();
        if (user.isEmpty()) {
            return "Join the group before signing up.";
        }

        if (signedUpSessions(groupId, email).contains(sessionId)) {
            return "You are already signed up.";
        }

        long players = jdbc.sql("SELECT count(*) FROM session_player WHERE session_id = :sessionId")
                .param("sessionId", sessionId).query(Long.class).single();
        if (players >= capacity.get()) {
            return "This session is full.";
        }

        jdbc.sql("INSERT INTO session_player (session_id, user_id) VALUES (:sessionId, :userId)")
                .param("sessionId", sessionId).param("userId", user.get()).update();
        return "You are signed up.";
    }

    public String withdraw(int groupId, int sessionId, String email) {
        int deleted = jdbc.sql("""
                DELETE FROM session_player p USING game_session s, "user" u
                WHERE p.session_id = s.id AND p.user_id = u.id AND u.email = :email
                  AND s.id = :sessionId AND s.group_id = :groupId AND s.starts_at > LOCALTIMESTAMP
                """).param("groupId", groupId).param("sessionId", sessionId).param("email", email).update();
        return deleted == 1 ? "Your signup was cancelled." : "No upcoming signup to cancel.";
    }
}
