package org.example.dao;

import org.example.entity.GameCategory;

import java.util.List;

public interface GameCategoryDao {
    List<GameCategory> findAll();
}
