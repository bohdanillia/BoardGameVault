package org.example.dao;

import org.example.entity.GameGroup;

import java.util.List;

public interface GameGroupDao {
    List<GameGroup> findAll();
}
