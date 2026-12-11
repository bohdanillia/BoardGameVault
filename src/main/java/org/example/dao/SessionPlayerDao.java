package org.example.dao;

import java.util.List;
import org.example.entity.SessionPlayer;

public interface SessionPlayerDao {
    List<SessionPlayer> findBySessionId(int sessionId);
    List<PlayerChoice> findPlayersForPastSession(int sessionId);
    boolean signUp(int sessionId, int userId);
    boolean withdraw(int sessionId, int userId);

    record PlayerChoice(int userId, String name) {
        // показуєм ID, шоб розрізняти тезок
        @Override
        public String toString() {
            return name + " (#" + userId + ")";
        }
    }
}
