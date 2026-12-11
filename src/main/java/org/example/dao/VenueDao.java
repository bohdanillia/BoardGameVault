package org.example.dao;

import java.util.List;
import org.example.entity.Venue;

public interface VenueDao {
    List<Venue> findAll();
    int create(String name, String address, String city, String countryCode);
}
