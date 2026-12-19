package sk.boardgamevault.web;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.Repository;

interface GameGroupRepository extends Repository<GameGroup, Integer> {
    List<GameGroup> findByNameContainingIgnoreCaseOrGameContainingIgnoreCaseOrderByNameAscIdAsc(
            String name, String game);

    Optional<GameGroup> findById(Integer id);
}
