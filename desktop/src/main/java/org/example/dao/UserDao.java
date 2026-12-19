package org.example.dao;

import org.example.entity.User;

import java.util.Optional;

public interface UserDao {
    Optional<User> findByEmail(String email);
    void createUser(String name, String email, String passwordHash);
}
