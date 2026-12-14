package org.example.dao;

import org.example.entity.Venue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class VenueDaoTest {
    @Test
    void savesAndReadsVenueWithCountryCode() {
        var jdbc = PostgresTestFixture.JDBC;
        var venueDao = new PostgresVenueDao(jdbc);
        int id = venueDao.create("Country test venue", "Test 3", "Brno", "CZ");
        try {
            assertTrue(venueDao.findAll().contains(new Venue(id, "Country test venue", "Test 3", "Brno", "CZ")));
        } finally {
            jdbc.update("DELETE FROM venue WHERE id = ?", id);
        }
    }
}
