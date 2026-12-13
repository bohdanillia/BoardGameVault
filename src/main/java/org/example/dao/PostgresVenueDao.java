package org.example.dao;

import java.util.List;
import org.example.entity.Venue;
import org.springframework.jdbc.core.JdbcTemplate;

public class PostgresVenueDao implements VenueDao {
    private final JdbcTemplate jdbcTemplate;

    public PostgresVenueDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Venue> findAll() {
        // з кожного рядка бази робим одне місце
        return jdbcTemplate.query(
                "SELECT id, name, address, city, country_code FROM venue ORDER BY id",
                (row, rowNumber) -> new Venue(
                        row.getInt("id"),
                        row.getString("name"),
                        row.getString("address"),
                        row.getString("city"),
                        row.getString("country_code")));
    }

    @Override
    public int create(String name, String address, String city, String countryCode) {
        // ID нового місця потім піде в термін
        return jdbcTemplate.queryForObject("""
                INSERT INTO venue (name, address, city, country_code)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """, Integer.class, name, address, city, countryCode);
    }
}
