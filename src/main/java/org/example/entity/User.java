package org.example.entity;

public record User(int id, String email, String name, String passwordHash) {
}
