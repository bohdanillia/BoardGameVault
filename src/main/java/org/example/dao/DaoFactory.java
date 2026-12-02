package org.example.dao;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

public final class DaoFactory {
    public static final DaoFactory INSTANCE = new DaoFactory();

    private final HikariDataSource pool;
    private final JdbcTemplate jdbcTemplate;

    private DaoFactory() {
        pool = new HikariDataSource();
        pool.setJdbcUrl("jdbc:postgresql://127.0.0.1:15432/boardgamevault");
        pool.setUsername("boardgame");
        pool.setPassword("boardgame_dev");
        pool.setMaximumPoolSize(5);
        jdbcTemplate = new JdbcTemplate(pool);
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void close() {
        pool.close();
    }
}
