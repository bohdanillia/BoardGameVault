package org.example.dao;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionPlayerDaoTest {
    @Test
    void rejectsSignupWhenSessionIsFull() {
        var jdbc = PostgresTestFixture.JDBC;
        var dao = new SessionPlayerDao(jdbc);
        int groupId = jdbc.queryForObject("""
                INSERT INTO game_group (name, game, category_id, city, country_code, min_players, max_players)
                VALUES ('Capacity test', 'Catan', 1, 'Košice', 'SK', 2, 2)
                RETURNING id
                """, Integer.class);
        try {
            int sessionId = jdbc.queryForObject("""
                    INSERT INTO game_session (group_id, venue_id, starts_at)
                    VALUES (?, 3, LOCALTIMESTAMP + INTERVAL '1 day')
                    RETURNING id
                    """, Integer.class, groupId);
            assertFalse(dao.signUp(sessionId, 3));

            jdbc.update("INSERT INTO member (group_id, user_id) VALUES (?, 1), (?, 2), (?, 3)",
                    groupId, groupId, groupId);
            assertTrue(dao.signUp(sessionId, 1));
            assertFalse(dao.signUp(sessionId, 1));
            assertTrue(dao.signUp(sessionId, 2));
            assertFalse(dao.signUp(sessionId, 3));
            assertEquals(2, dao.findBySessionId(sessionId).size());

            assertTrue(dao.withdraw(sessionId, 1));
            assertTrue(dao.signUp(sessionId, 3));
        } finally {
            jdbc.update("DELETE FROM game_group WHERE id = ?", groupId);
        }
    }
}
