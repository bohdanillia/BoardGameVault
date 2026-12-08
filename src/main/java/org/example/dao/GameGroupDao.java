package org.example.dao;

import org.example.entity.GameGroup;
import org.example.entity.GameGroupSearchResult;

import java.util.List;

public interface GameGroupDao {
    List<GameGroup> findAll();
    List<GameGroupSearchResult> search(Integer categoryId, String city, String country, String address);
    List<MyGroup> findForUser(int userId);
    int create(GameGroup group);

    record MyGroup(int groupId, String name, String game, boolean admin) {
    }
}
