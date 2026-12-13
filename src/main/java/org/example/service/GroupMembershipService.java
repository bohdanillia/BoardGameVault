package org.example.service;

import org.example.dao.GameGroupDao;
import org.example.dao.MemberDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

public class GroupMembershipService {
    private final JdbcTemplate jdbc;
    private final GameGroupDao groups;
    private final MemberDao members;
    private final TransactionTemplate transaction;

    public GroupMembershipService(JdbcTemplate jdbc, GameGroupDao groups, MemberDao members) {
        this.jdbc = jdbc;
        this.groups = groups;
        this.members = members;
        transaction = new TransactionTemplate(new DataSourceTransactionManager(jdbc.getDataSource()));
    }
    public void removeMember(int groupId, int actorId, int memberId) {
        transaction.executeWithoutResult(status -> {
            //щоб це було помилок коли звичайний юзер виходить сам
            if (actorId != memberId && members.findByGroupId(groupId).stream()
                    .noneMatch(member -> member.userId() == actorId && member.admin())) {
                throw new IllegalArgumentException("Členov môže odstraňovať iba správca.");
            }
            if (!members.removeRegularMember(memberId, groupId)) {
                throw new IllegalArgumentException("Používateľ nie je členom tejto skupiny alebo je jej správcom.");
            }
            jdbc.update("""
                    DELETE FROM session_player
                    WHERE user_id = ?
                      AND session_id IN (
                          SELECT id FROM game_session
                          WHERE group_id = ? AND starts_at > LOCALTIMESTAMP
                      )
                    """, memberId, groupId);
        });
    }

    public void deleteGroup(int groupId, int userId) {
        if (!groups.deleteAsAdmin(groupId, userId)) {
            throw new IllegalArgumentException("Skupinu môže zmazať iba jej správca.");
        }
    }
}
