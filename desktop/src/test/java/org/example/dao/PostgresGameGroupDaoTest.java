package org.example.dao;

import java.time.LocalDateTime;
import org.example.GameCategory;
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
        var gameGroupDao = new PostgresGameGroupDao(jdbc);
        var gameSessionDao = new PostgresGameSessionDao(jdbc);
        int groupId = gameGroupDao.create(GROUP);
        var tomorrow = LocalDateTime.now().plusDays(1).withNano(0);
        try {
            gameSessionDao.create(groupId, 1, tomorrow);
            gameSessionDao.create(groupId, 3, tomorrow.plusHours(1));
            gameSessionDao.create(groupId, 3, tomorrow.plusHours(2));
            var matches = gameGroupDao.search(1, "koš", "SK", "medická").stream()
                    .filter(group -> group.groupId() == groupId).toList();
            assertEquals(1, matches.size());
            assertEquals(tomorrow.plusHours(1), matches.getFirst().nextSession());
            assertTrue(gameGroupDao.search(null, "", "CZ", "").stream().noneMatch(group -> group.groupId() == groupId));
            assertTrue(gameGroupDao.search(2, "", "", "").stream().noneMatch(group -> group.groupId() == groupId));
        } finally {
            jdbc.update("DELETE FROM game_group WHERE id = ?", groupId);
        }
    }

    @Test
    void showsGroupsWithoutUpcomingSessionsOnlyInUnfilteredSearch() {
        var jdbc = PostgresTestFixture.JDBC;
        var gameGroupDao = new PostgresGameGroupDao(jdbc);
        int groupId = gameGroupDao.create(GROUP);
        try {
            var result = gameGroupDao.search(null, "", "", "").stream()
                    .filter(group -> group.groupId() == groupId).findFirst().orElseThrow();
            assertNull(result.nextSession());
            assertNull(result.address());
            new PostgresGameSessionDao(jdbc).create(groupId, 3, LocalDateTime.now().minusDays(2));
            var group = gameGroupDao.search(null, "", "", "").stream()
                    .filter(item -> item.groupId() == groupId)
                    .findFirst()
                    .orElseThrow();

            assertNull(group.nextSession());
            var results = gameGroupDao.search(null, "", "", "Medická");
            boolean groupIsMissing = results.stream()
                    .noneMatch(item -> item.groupId() == groupId);

            assertTrue(groupIsMissing);
        } finally {
            jdbc.update("DELETE FROM game_group WHERE id = ?", groupId);
        }
    }

    @Test
    void createsAdminTogetherWithGroupAndRollsBackOnFailure() {
        var jdbc = PostgresTestFixture.JDBC;
        var gameGroupDao = new PostgresGameGroupDao(jdbc);
        var memberDao = new PostgresMemberDao(jdbc);
        var service = new GroupCreationService(jdbc.getDataSource(), gameGroupDao, memberDao);
        var invalid = new GameGroup(0, GROUP.name(), "Catan", 1, 5, 2);
        try {
            assertThrows(IllegalArgumentException.class, () -> service.createGroup(1, invalid));
            assertThrows(DataIntegrityViolationException.class, () -> service.createGroup(-1, GROUP));
            assertTrue(gameGroupDao.findAll().stream().noneMatch(group -> group.name().equals(GROUP.name())));

            service.createGroup(1, GROUP);
            assertTrue(gameGroupDao.findForUser(1).stream()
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
