package org.example.dao;

import org.example.entity.GameGroup;
import org.example.model.GameGroupSearchResult;

import java.util.List;

public interface GameGroupDao {
    List<GameGroup> findAll();
    List<GameGroupSearchResult> search(String address);
}
