package org.example.dao;

import org.example.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

import static org.junit.jupiter.api.Assertions.*;

class PostgresUserDaoTest {
    @Test
    void savesAHashAndChecksPasswordsAndUniqueEmails() {
        var jdbc = PostgresTestFixture.JDBC;
        var userDao = new PostgresUserDao(jdbc);
        var authService = new AuthService(userDao);
        String email = "auth-test@example.com";
        String password = "test-password";
        try {
            assertEquals(1, authService.login("illia@example.com", "demo1234").orElseThrow().id());
            assertTrue(userDao.findByEmail(email).isEmpty());
            assertThrows(IllegalArgumentException.class,
                    () -> authService.register("Test user", email, password, "different"));
            authService.register("Test user", email, password, password);
            var user = userDao.findByEmail(email).orElseThrow();
            assertEquals("Test user", user.name());
            assertNotEquals(password, user.passwordHash());
            assertEquals(user.id(), authService.login("AUTH-TEST@example.com", password).orElseThrow().id());
            assertTrue(authService.login(email, "wrong-password").isEmpty());
            assertThrows(DuplicateKeyException.class, () -> authService.register("Test user", email, password, password));
        } finally {
            jdbc.update("DELETE FROM \"user\" WHERE email = ?", email);
        }
    }
}
