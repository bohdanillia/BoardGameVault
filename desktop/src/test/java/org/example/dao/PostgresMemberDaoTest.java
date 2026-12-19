package org.example.dao;

import java.time.LocalDateTime;
import org.example.entity.GameGroup;
import org.example.service.GroupMembershipService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostgresMemberDaoTest {
    private final PostgresGameGroupDao gameGroupDao = new PostgresGameGroupDao(PostgresTestFixture.JDBC);
    private final PostgresMemberDao memberDao = new PostgresMemberDao(PostgresTestFixture.JDBC);
    private final PostgresGameSessionDao gameSessionDao = new PostgresGameSessionDao(PostgresTestFixture.JDBC);
    private final PostgresSessionPlayerDao sessionPlayerDao = new PostgresSessionPlayerDao(PostgresTestFixture.JDBC);
    private final GroupMembershipService service = new GroupMembershipService(
            PostgresTestFixture.JDBC, gameGroupDao, memberDao);

    private int groupId;

    @BeforeEach
    void createGroup() {
        groupId = gameGroupDao.create(new GameGroup(0, "Member DAO test", "Catan", 1, 2, 4));
        memberDao.addAdmin(1, groupId);
        memberDao.joinGroup(2, groupId);
    }

    @AfterEach
    void deleteGroup() {
        PostgresTestFixture.JDBC.update("DELETE FROM game_group WHERE id = ?", groupId);
    }

    @Test
    void rejectsDuplicateMembership() {
        assertFalse(memberDao.joinGroup(2, groupId));
        assertEquals(2, memberDao.findDetailsByGroupId(groupId).size());
    }

    @Test
    void protectsAdminAndRejectsRemovalByRegularMember() {
        memberDao.joinGroup(3, groupId);
        assertThrows(IllegalArgumentException.class, () -> service.removeMember(groupId, 2, 3));
        assertThrows(IllegalArgumentException.class, () -> service.removeMember(groupId, 1, 1));
    }

    @Test
    void removingMemberCancelsFutureSignupAndKeepsPastSignup() {
        int future = gameSessionDao.create(groupId, 1, LocalDateTime.now().plusDays(1));
        int past = gameSessionDao.create(groupId, 1, LocalDateTime.now().minusDays(1));
        assertTrue(sessionPlayerDao.signUp(future, 2));
        PostgresTestFixture.JDBC.update(
                "INSERT INTO session_player (session_id, user_id) VALUES (?, 2)", past);

        service.removeMember(groupId, 1, 2);

        assertEquals(1, memberDao.findByGroupId(groupId).size());
        assertTrue(sessionPlayerDao.findBySessionId(future).isEmpty());
        assertEquals(1, sessionPlayerDao.findBySessionId(past).size());
    }

    @Test
    void regularMemberCanLeaveAndCancelTheirSignup() {
        int sessionId = gameSessionDao.create(groupId, 1, LocalDateTime.now().plusDays(1));
        assertTrue(sessionPlayerDao.signUp(sessionId, 2));

        service.removeMember(groupId, 2, 2);
        assertTrue(gameGroupDao.findForUser(2).stream().noneMatch(group -> group.groupId() == groupId));
        assertTrue(sessionPlayerDao.findBySessionId(sessionId).isEmpty());
    }

    @Test
    void onlyAdminCanDeleteGroupAndItsRelatedRecords() {
        int sessionId = gameSessionDao.create(groupId, 1, LocalDateTime.now().plusDays(1));
        assertTrue(sessionPlayerDao.signUp(sessionId, 2));

        assertThrows(IllegalArgumentException.class, () -> service.deleteGroup(groupId, 2));
        service.deleteGroup(groupId, 1);

        assertTrue(memberDao.findByGroupId(groupId).isEmpty());
        assertFalse(PostgresTestFixture.JDBC.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM game_session WHERE id = ?)", Boolean.class, sessionId));
        assertTrue(sessionPlayerDao.findBySessionId(sessionId).isEmpty());
    }
}
