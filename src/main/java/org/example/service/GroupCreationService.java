package org.example.service;

import org.example.dao.GameGroupDao;
import org.example.dao.MemberDao;
import org.example.entity.GameGroup;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;

public class GroupCreationService {
    private final GameGroupDao groupDao;
    private final MemberDao memberDao;
    private final TransactionTemplate transaction;

    public GroupCreationService(DataSource dataSource, GameGroupDao groupDao, MemberDao memberDao) {
        this.groupDao = groupDao;
        this.memberDao = memberDao;
        transaction = new TransactionTemplate(new DataSourceTransactionManager(dataSource));
    }

    public void createGroup(int userId, GameGroup group) {
        if (group.minPlayers() < 1 || group.maxPlayers() < group.minPlayers()) {
            throw new IllegalArgumentException("Minimum musí byť kladné a maximum nesmie byť menšie ako minimum.");
        }

        // TransactionTemplate reference: https://docs.spring.io/spring-framework/reference/data-access/transaction/programmatic.html
        transaction.executeWithoutResult(status -> {
            int groupId = groupDao.create(group);
            memberDao.addAdmin(userId, groupId);
        });
    }
}
