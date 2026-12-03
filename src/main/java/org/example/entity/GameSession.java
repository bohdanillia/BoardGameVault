package org.example.entity;

import java.time.LocalDateTime;

public record GameSession(int id, int groupId, int venueId, LocalDateTime startsAt, Integer winnerId) {
}
