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
    private final PostgresGameGroupDao groups = new PostgresGameGroupDao(PostgresTestFixture.JDBC);
    private final PostgresMemberDao members = new PostgresMemberDao(PostgresTestFixture.JDBC);
    private final PostgresGameSessionDao sessions = new PostgresGameSessionDao(PostgresTestFixture.JDBC);
    private final PostgresSessionPlayerDao players = new PostgresSessionPlayerDao(PostgresTestFixture.JDBC);
    private final GroupMembershipService service = new GroupMembershipService(
            PostgresTestFixture.JDBC, groups, members);

    private int groupId;

    @BeforeEach
    void createGroup() {
        groupId = groups.create(new GameGroup(0, "Member DAO test", "Catan", 1, 2, 4));
        members.addAdmin(1, groupId);
        members.joinGroup(2, groupId);
    }

    @AfterEach
    void deleteGroup() {
        PostgresTestFixture.JDBC.update("DELETE FROM game_group WHERE id = ?", groupId);
    }

    @Test
    void rejectsDuplicateMembership() {
        assertFalse(members.joinGroup(2, groupId));
        assertEquals(2, members.findDetailsByGroupId(groupId).size());
    }

    @Test
    void protectsAdminAndRejectsRemovalByRegularMember() {
        members.joinGroup(3, groupId);

        assertThrows(IllegalArgumentException.class, () -> service.removeMember(groupId, 2, 3));
        assertThrows(IllegalArgumentException.class, () -> service.removeMember(groupId, 1, 1));
    }

    @Test
    void removingMemberCancelsFutureSignupAndKeepsPastSignup() {
        int future = sessions.create(groupId, 1, LocalDateTime.now().plusDays(1));
        int past = sessions.create(groupId, 1, LocalDateTime.now().minusDays(1));
        assertTrue(players.signUp(future, 2));
        PostgresTestFixture.JDBC.update(
                "INSERT INTO session_player (session_id, user_id) VALUES (?, 2)", past);

        service.removeMember(groupId, 1, 2);

        assertEquals(1, members.findByGroupId(groupId).size());
        assertTrue(players.findBySessionId(future).isEmpty());
        assertEquals(1, players.findBySessionId(past).size());
    }

    @Test
    void regularMemberCanLeaveAndCancelTheirSignup() {
        int sessionId = sessions.create(groupId, 1, LocalDateTime.now().plusDays(1));
        assertTrue(players.signUp(sessionId, 2));

        service.removeMember(groupId, 2, 2);

        assertTrue(groups.findForUser(2).stream().noneMatch(group -> group.groupId() == groupId));
        assertTrue(players.findBySessionId(sessionId).isEmpty());
    }

    @Test
    void onlyAdminCanDeleteGroupAndItsRelatedRecords() {
        int sessionId = sessions.create(groupId, 1, LocalDateTime.now().plusDays(1));
        assertTrue(players.signUp(sessionId, 2));

        assertThrows(IllegalArgumentException.class, () -> service.deleteGroup(groupId, 2));
        service.deleteGroup(groupId, 1);

        assertTrue(members.findByGroupId(groupId).isEmpty());
        assertFalse(PostgresTestFixture.JDBC.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM game_session WHERE id = ?)", Boolean.class, sessionId));
        assertTrue(players.findBySessionId(sessionId).isEmpty());
    }
}
