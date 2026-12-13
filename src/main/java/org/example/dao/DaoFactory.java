package org.example.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

public final class DaoFactory {
    // одна фабрика на всю апку
    public static final DaoFactory INSTANCE = new DaoFactory();

    private final HikariDataSource pool;
    private final JdbcTemplate jdbcTemplate;
    private final UserDao userDao;
    private final GameGroupDao gameGroupDao;
    private final MemberDao memberDao;
    private final VenueDao venueDao;
    private final GameSessionDao gameSessionDao;
    private final SessionPlayerDao sessionPlayerDao;

    // налаштовуєм один пул підключень для всіх DAO
    private DaoFactory() {
        // шоб не відкривати нове підключення на кожен запит
        pool = new HikariDataSource();
        pool.setJdbcUrl("jdbc:postgresql://127.0.0.1:15432/boardgamevault");
        pool.setUsername("boardgame");
        pool.setPassword("boardgame_dev");
        pool.setMaximumPoolSize(5);
        // JdbcTemplate бере підключення з пула
        jdbcTemplate = new JdbcTemplate(pool);
        userDao = new PostgresUserDao(jdbcTemplate);
        gameGroupDao = new PostgresGameGroupDao(jdbcTemplate);
        memberDao = new PostgresMemberDao(jdbcTemplate);
        venueDao = new PostgresVenueDao(jdbcTemplate);
        gameSessionDao = new PostgresGameSessionDao(jdbcTemplate);
        sessionPlayerDao = new PostgresSessionPlayerDao(jdbcTemplate);
    }

    public UserDao getUserDao() {
        return userDao;
    }

    public GameGroupDao getGameGroupDao() {
        return gameGroupDao;
    }

    public MemberDao getMemberDao() {
        return memberDao;
    }

    public VenueDao getVenueDao() {
        return venueDao;
    }

    public GameSessionDao getGameSessionDao() {
        return gameSessionDao;
    }

    public SessionPlayerDao getSessionPlayerDao() {
        return sessionPlayerDao;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void close() {
        pool.close();
    }
}
