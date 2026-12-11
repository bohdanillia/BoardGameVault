package org.example.dao;

import java.time.LocalDateTime;
import java.util.List;
import org.example.entity.GameSession;

public interface GameSessionDao {
    List<GameSession> findByGroupId(int groupId);
    List<SessionDetails> findDetailsByGroupId(int groupId);
    int create(int groupId, int venueId, LocalDateTime startsAt);
    int createWithNewVenue(int groupId, LocalDateTime startsAt,
                           String name, String address, String city, String countryCode);
    boolean delete(int sessionId, int adminId);
    boolean recordWinner(int sessionId, int winnerId, int adminId);
    List<LeaderboardEntry> findLeaderboardByGroupId(int groupId);

    record SessionDetails(int id, LocalDateTime startsAt, String groupName, String address, String countryCode,
                                 long playerCount, int maxPlayers, String winnerName) {
    }

    record LeaderboardEntry(int rank, String playerName, long gamesPlayed, long wins, Integer winPercent) {
    }
}
