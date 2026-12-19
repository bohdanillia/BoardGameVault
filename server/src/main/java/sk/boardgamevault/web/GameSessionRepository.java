package sk.boardgamevault.web;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface GameSessionRepository extends Repository<GameSession, Integer> {
    @Query("""
            select session from GameSession session
            join fetch session.venue
            where session.groupId = :groupId and session.startsAt > local datetime
            order by session.startsAt, session.id
            """)
    List<GameSession> findUpcomingByGroupId(int groupId);
}
