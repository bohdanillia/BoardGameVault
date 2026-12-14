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
    private final PostgresGameGroupDao gameGroupDao = new PostgresGameGroupDao(PostgresTestFixture.JDBC);
    private final PostgresMemberDao memberDao = new PostgresMemberDao(PostgresTestFixture.JDBC);
    private final PostgresGameSessionDao gameSessionDao = new PostgresGameSessionDao(PostgresTestFixture.JDBC);
    private final PostgresSessionPlayerDao sessionPlayerDao = new PostgresSessionPlayerDao(PostgresTestFixture.JDBC);

    private int groupId;
    private int sessionId;

    @BeforeEach
    void createFutureSession() {
        groupId = gameGroupDao.create(new GameGroup(0, "Capacity test", "Catan", 1, 2, 2));
        sessionId = gameSessionDao.create(groupId, 3, LocalDateTime.now().plusDays(1));
    }

    @AfterEach
    void deleteGroup() {
        PostgresTestFixture.JDBC.update("DELETE FROM game_group WHERE id = ?", groupId);
    }

    @Test
    void signupRequiresMembershipAndRejectsDuplicates() {
        // без членства запис не проходить
        assertFalse(sessionPlayerDao.signUp(sessionId, 1));

        memberDao.joinGroup(1, groupId);

        // другий раз той самий юзер не запишеться
        assertTrue(sessionPlayerDao.signUp(sessionId, 1));
        assertFalse(sessionPlayerDao.signUp(sessionId, 1));
    }

    @Test
    void withdrawalFreesAPlaceInFullSession() {
        memberDao.joinGroup(1, groupId);
        memberDao.joinGroup(2, groupId);
        memberDao.joinGroup(3, groupId);
        assertTrue(sessionPlayerDao.signUp(sessionId, 1));
        assertTrue(sessionPlayerDao.signUp(sessionId, 2));

        // третій не влізе, поки хтось не відпишеться
        assertFalse(sessionPlayerDao.signUp(sessionId, 3));
        assertEquals(2, sessionPlayerDao.findBySessionId(sessionId).size());

        // один вийшов, звільнилось місце
        assertTrue(sessionPlayerDao.withdraw(sessionId, 1));
        assertTrue(sessionPlayerDao.signUp(sessionId, 3));
    }

    @Test
    void pastSessionRejectsSignupAndWithdrawal() {
        int pastSession = gameSessionDao.create(groupId, 3, LocalDateTime.now().minusDays(1));
        memberDao.joinGroup(1, groupId);
        memberDao.joinGroup(2, groupId);
        //вставляємо ід минулої сессії у таблицю, перевірка щоб неможна було приєднатися або вийти
        PostgresTestFixture.JDBC.update(
                "INSERT INTO session_player (session_id, user_id) VALUES (?, 1)", pastSession);

        assertFalse(sessionPlayerDao.signUp(pastSession, 2));
        assertFalse(sessionPlayerDao.withdraw(pastSession, 1));
    }
}
