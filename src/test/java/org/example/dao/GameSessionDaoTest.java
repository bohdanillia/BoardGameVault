package org.example.dao;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameSessionDaoTest {
    @Test
    void readsSessionAtMedickaFromPostgres() {
        var dao = new GameSessionDao(PostgresTestFixture.JDBC);
        var session = dao.findDetailsByGroupId(1).stream()
                .filter(item -> item.address().equals("Medická 6, Košice, SK"))
                .findFirst()
                .orElseThrow();

        assertEquals(3L, session.playerCount());
        assertEquals(4, session.maxPlayers());
    }
}
