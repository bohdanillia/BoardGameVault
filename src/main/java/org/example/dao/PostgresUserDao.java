package org.example.dao;

import org.example.entity.User;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.RowMapper;

import java.util.Optional;

public class PostgresUserDao implements UserDao {
    private final JdbcOperations jdbc;

    public PostgresUserDao(JdbcOperations jdbc){
        this.jdbc = jdbc;
    }

    //найде юзера за емейлом і поверне опшинал за допомогою стріму
    @Override
    public Optional<User> findByEmail(String email) {
        String sql = """
        SELECT id, email, name, password_hash FROM "user" WHERE email = ?
        """;
        RowMapper<User> mapper = (row, rowNumber) -> new User(
                row.getInt("id"),
                row.getString("email"),
                row.getString("name"),
                row.getString("password_hash")
        );
        return jdbc.query(sql, mapper, email).stream().findFirst();
    }

    @Override
    public void createUser(String name, String email, String passwordHash){
        String sql = """
                INSERT INTO "user" (name, email, password_hash)
                VALUES (?, ?, ?)
                """;
        jdbc.update(sql, name, email, passwordHash);
    }
}
