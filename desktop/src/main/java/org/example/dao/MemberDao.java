package org.example.dao;

import org.example.entity.Member;

import java.util.List;

public interface MemberDao {
    List<Member> findByGroupId(int groupId);
    boolean joinGroup(int userId, int groupId);
    void addAdmin(int userId, int groupId);

    List<MemberDetails> findDetailsByGroupId(int groupId);

    boolean removeRegularMember(int userId, int groupId);

    record MemberDetails(int userId, String name, boolean admin) {
    }
}
