package org.example.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

final class PostgresTestFixture {
    // один тестовий постгрес на всі ці тести
    static final JdbcTemplate JDBC = startPostgres();

    private PostgresTestFixture() {
    }

    // запускаєм тестову базу з нашою схемою і демоданими
    private static JdbcTemplate startPostgres() {
        PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18")
                .withInitScript("sql/schema.sql");
        postgres.start();

        // підключаємось по адресі, яку дав контейнер
        return new JdbcTemplate(new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword()));
    }
}
