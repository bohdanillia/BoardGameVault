package org.example.entity;

import java.time.LocalDateTime;

public record GameGroupSearchResult(int groupId, String groupName, String game, LocalDateTime nextSession, String address) {

}
