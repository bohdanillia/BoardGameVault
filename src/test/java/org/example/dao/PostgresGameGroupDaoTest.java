package org.example.dao;

import java.time.LocalDateTime;
import org.example.entity.GameCategory;
import org.example.entity.GameGroup;
import org.example.service.GroupCreationService;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;

class PostgresGameGroupDaoTest {
    private static final GameGroup GROUP = new GameGroup(0, "Group DAO test", "Catan", 1, 2, 4);

    @Test
    void searchFiltersBeforePickingTheEarliestSession() {
        var jdbc = PostgresTestFixture.JDBC;
        var groups = new PostgresGameGroupDao(jdbc);
        var sessions = new PostgresGameSessionDao(jdbc);
        int groupId = groups.create(GROUP);
        var tomorrow = LocalDateTime.now().plusDays(1).withNano(0);
        try {
            sessions.create(groupId, 1, tomorrow);
            sessions.create(groupId, 3, tomorrow.plusHours(1));
            sessions.create(groupId, 3, tomorrow.plusHours(2));

            var matches = groups.search(1, "koš", "SK", "medická").stream()
                    .filter(group -> group.groupId() == groupId).toList();
            assertEquals(1, matches.size());
            assertEquals(tomorrow.plusHours(1), matches.getFirst().nextSession());
            assertTrue(groups.search(null, "", "CZ", "").stream().noneMatch(group -> group.groupId() == groupId));
            assertTrue(groups.search(2, "", "", "").stream().noneMatch(group -> group.groupId() == groupId));
        } finally {
            jdbc.update("DELETE FROM game_group WHERE id = ?", groupId);
        }
    }

    @Test
    void showsGroupsWithoutUpcomingSessionsOnlyInUnfilteredSearch() {
        var jdbc = PostgresTestFixture.JDBC;
        var groups = new PostgresGameGroupDao(jdbc);
        int groupId = groups.create(GROUP);
        try {
            var result = groups.search(null, "", "", "").stream()
                    .filter(group -> group.groupId() == groupId).findFirst().orElseThrow();
            assertNull(result.nextSession());
            assertNull(result.address());
            new PostgresGameSessionDao(jdbc).create(groupId, 3, LocalDateTime.now().minusDays(2));
            assertNull(groups.search(null, "", "", "").stream()
                    .filter(group -> group.groupId() == groupId).findFirst().orElseThrow().nextSession());
            assertTrue(groups.search(null, "", "", "Medická").stream()
                    .noneMatch(group -> group.groupId() == groupId));
        } finally {
            jdbc.update("DELETE FROM game_group WHERE id = ?", groupId);
        }
    }

    @Test
    void createsAdminTogetherWithGroupAndRollsBackOnFailure() {
        var jdbc = PostgresTestFixture.JDBC;
        var groups = new PostgresGameGroupDao(jdbc);
        var members = new PostgresMemberDao(jdbc);
        var service = new GroupCreationService(jdbc.getDataSource(), groups, members);
        var invalid = new GameGroup(0, GROUP.name(), "Catan", 1, 5, 2);
        try {
            assertThrows(IllegalArgumentException.class, () -> service.createGroup(1, invalid));
            assertThrows(DataIntegrityViolationException.class, () -> service.createGroup(-1, GROUP));
            assertTrue(groups.findAll().stream().noneMatch(group -> group.name().equals(GROUP.name())));

            service.createGroup(1, GROUP);
            assertTrue(groups.findForUser(1).stream()
                    .anyMatch(group -> group.name().equals(GROUP.name()) && group.admin()));
        } finally {
            jdbc.update("DELETE FROM game_group WHERE name = ?", GROUP.name());
        }
    }

    @Test
    void everyEnumCategoryHasADatabaseId() {
        var ids = new PostgresGameGroupDao(PostgresTestFixture.JDBC).findCategoryIdsByName();
        assertEquals(1, ids.get(GameCategory.STRATEGY.gameCategoryName()));
        assertEquals("Iné", GameCategory.OTHER.gameCategoryName());
        for (GameCategory category : GameCategory.values()) {
            assertNotNull(ids.get(category.gameCategoryName()), category.name());
        }
    }
}
