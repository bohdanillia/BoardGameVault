package org.example.service;

import org.example.dao.DaoFactory;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

public class GroupMembershipService {
    private final DaoFactory dao;
    private final TransactionTemplate transaction;

    public GroupMembershipService(DaoFactory dao) {
        this.dao = dao;
        transaction = new TransactionTemplate(new DataSourceTransactionManager(dao.getJdbcTemplate().getDataSource()));
    }
    // for update транзакція, добре коли багато юзерів юзають одну датабазу, блокує рядки
    public void removeMember(int groupId, int actorId, int memberId) {
        transaction.executeWithoutResult(status -> {
            var jdbc = dao.getJdbcTemplate();
            jdbc.queryForList("SELECT id FROM game_group WHERE id = ?", Integer.class, groupId);
            var members = dao.getMemberDao();
            if (actorId != memberId && members.findByGroupId(groupId).stream()
                    .noneMatch(member -> member.userId() == actorId && member.admin())) {
                throw new IllegalArgumentException("Členov môže odstraňovať iba správca.");
            }
                if (!members.removeRegularMember(memberId, groupId)) {
                throw new IllegalArgumentException("Používateľ nie je členom tejto skupiny alebo je jej správcom.");
                }
            //видаляє юзера з термінів, коли той вийшов або його видалили з групи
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
        if (!dao.getGameGroupDao().deleteAsAdmin(groupId, userId)) {
            throw new IllegalArgumentException("Skupinu môže zmazať iba jej správca.");
        }
    }
}
