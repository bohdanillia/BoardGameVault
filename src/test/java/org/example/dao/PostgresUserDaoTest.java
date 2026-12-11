package org.example.dao;

import org.example.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

import static org.junit.jupiter.api.Assertions.*;

class PostgresUserDaoTest {
    @Test
    void savesAHashAndChecksPasswordsAndUniqueEmails() {
        var jdbc = PostgresTestFixture.JDBC;
        var dao = new PostgresUserDao(jdbc);
        var auth = new AuthService(dao);
        String email = "auth-test@example.com";
        String password = "test-password";
        try {
            assertEquals(1, auth.login("illia@example.com", "demo1234").orElseThrow().id());
            assertTrue(dao.findByEmail(email).isEmpty());
            assertThrows(IllegalArgumentException.class,
                    () -> auth.register("Test user", email, password, "different"));
            auth.register("Test user", email, password, password);
            var user = dao.findByEmail(email).orElseThrow();
            assertEquals("Test user", user.name());
            assertNotEquals(password, user.passwordHash());
            assertEquals(user.id(), auth.login("AUTH-TEST@example.com", password).orElseThrow().id());
            assertTrue(auth.login(email, "wrong-password").isEmpty());
            assertThrows(DuplicateKeyException.class, () -> auth.register("Test user", email, password, password));
        } finally {
            jdbc.update("DELETE FROM \"user\" WHERE email = ?", email);
        }
    }
}
