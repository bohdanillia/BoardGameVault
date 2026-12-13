package org.example.dao;

import java.time.LocalDateTime;
import org.example.entity.GameGroup;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionPlayerDaoTest {
    private final PostgresGameGroupDao groups = new PostgresGameGroupDao(PostgresTestFixture.JDBC);
    private final PostgresMemberDao members = new PostgresMemberDao(PostgresTestFixture.JDBC);
    private final PostgresGameSessionDao sessions = new PostgresGameSessionDao(PostgresTestFixture.JDBC);
    private final PostgresSessionPlayerDao players = new PostgresSessionPlayerDao(PostgresTestFixture.JDBC);

    private int groupId;
    private int sessionId;

    @BeforeEach
    void createFutureSession() {
        groupId = groups.create(new GameGroup(0, "Capacity test", "Catan", 1, 2, 2));
        sessionId = sessions.create(groupId, 3, LocalDateTime.now().plusDays(1));
    }

    @AfterEach
    void deleteGroup() {
        PostgresTestFixture.JDBC.update("DELETE FROM game_group WHERE id = ?", groupId);
    }

    @Test
    void signupRequiresMembershipAndRejectsDuplicates() {
        // без членства запис не проходить
        assertFalse(players.signUp(sessionId, 1));

        members.joinGroup(1, groupId);

        // другий раз той самий юзер не запишеться
        assertTrue(players.signUp(sessionId, 1));
        assertFalse(players.signUp(sessionId, 1));
    }

    @Test
    void withdrawalFreesAPlaceInFullSession() {
        members.joinGroup(1, groupId);
        members.joinGroup(2, groupId);
        members.joinGroup(3, groupId);
        assertTrue(players.signUp(sessionId, 1));
        assertTrue(players.signUp(sessionId, 2));

        // третій не влізе, поки хтось не відпишеться
        assertFalse(players.signUp(sessionId, 3));
        assertEquals(2, players.findBySessionId(sessionId).size());

        // один вийшов, звільнилось місце
        assertTrue(players.withdraw(sessionId, 1));
        assertTrue(players.signUp(sessionId, 3));
    }

    @Test
    void pastSessionRejectsSignupAndWithdrawal() {
        int pastSession = sessions.create(groupId, 3, LocalDateTime.now().minusDays(1));
        members.joinGroup(1, groupId);
        members.joinGroup(2, groupId);
        PostgresTestFixture.JDBC.update(
                "INSERT INTO session_player (session_id, user_id) VALUES (?, 1)", pastSession);

        assertFalse(players.signUp(pastSession, 2));
        assertFalse(players.withdraw(pastSession, 1));
    }
}
