package org.example.dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

public enum DaoFactory {
    INSTANCE;

    private HikariDataSource dataSource;
    private JdbcTemplate jdbcTemplate;
    private boolean testing;

    public synchronized JdbcTemplate getJdbcTemplate() {
        if (jdbcTemplate == null) {
            var environment = System.getenv();
            var host = environment.getOrDefault("BOARDGAME_DB_HOST", "127.0.0.1");
            var port = environment.getOrDefault("BOARDGAME_DB_PORT", "5433");
            var database = testing ? "boardgamevault_test" : "boardgamevault";

            var config = new HikariConfig();
            config.setJdbcUrl("jdbc:postgresql://%s:%s/%s".formatted(host, port, database));
            config.setUsername(environment.getOrDefault("BOARDGAME_DB_USER", "boardgame"));
            config.setPassword(environment.getOrDefault("BOARDGAME_DB_PASSWORD", "boardgame_dev"));
            config.setMaximumPoolSize(5);

            dataSource = new HikariDataSource(config);
            jdbcTemplate = new JdbcTemplate(dataSource);
        }
        return jdbcTemplate;
    }

    public synchronized void setTesting() {
        close();
        testing = true;
    }

    public synchronized void close() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
            jdbcTemplate = null;
        }
    }
}
