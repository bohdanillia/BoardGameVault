package org.example.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

final class PostgresTestFixture {
    static final JdbcTemplate JDBC = startPostgres();

    private PostgresTestFixture() {
    }

    private static JdbcTemplate startPostgres() {
        PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18")
                .withInitScript("sql/schema.sql");
        postgres.start();

        return new JdbcTemplate(new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword()));
    }
}
