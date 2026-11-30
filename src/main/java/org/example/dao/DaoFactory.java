package org.example.dao;

import com.mysql.cj.jdbc.MysqlDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

public enum DaoFactory {
    INSTANCE;

    private JdbcTemplate jdbcTemplate;
    private boolean testing = false;

    public void setTesting() {
        this.testing = true;
        this.jdbcTemplate = null;
    }

    public JdbcTemplate getJdbcTemplate() {
        if (jdbcTemplate == null) {
            MysqlDataSource dataSource = new MysqlDataSource();
            if (testing) {
                dataSource.setUrl("jdbc:mysql://localhost:3306/boardgamevault_test?serverTimezone=UTC");
            } else {
                dataSource.setUrl("jdbc:mysql://localhost:3306/boardgamevault?serverTimezone=UTC");
            }
            dataSource.setUser("root");
            dataSource.setPassword("root");
            jdbcTemplate = new JdbcTemplate(dataSource);
        }
        return jdbcTemplate;
    }
}