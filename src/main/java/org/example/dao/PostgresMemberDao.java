package org.example.dao;

import org.example.entity.Member;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

public class PostgresMemberDao implements MemberDao {
    private final JdbcOperations jdbc;

    public PostgresMemberDao(JdbcOperations jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Member> findByGroupId(int groupId) {
        String sql = """
                SELECT id, user_id, group_id, is_admin
                FROM member
                WHERE group_id = ?
                ORDER BY id
                """;

        RowMapper<Member> mapper = (row, rowNumber) -> new Member(
                row.getInt("id"),
                row.getInt("user_id"),
                row.getInt("group_id"),
                row.getBoolean("is_admin")
        );

        return jdbc.query(sql, mapper, groupId);
    }

    @Override
    public boolean joinGroup(int userId, int groupId) {
        String sql = """
                INSERT INTO member (user_id, group_id)
                VALUES (?, ?)
                ON CONFLICT (user_id, group_id) DO NOTHING
                """;
        int rowsChanged = jdbc.update(sql, userId, groupId);
        return rowsChanged == 1;
    }

    @Override
    public void addAdmin(int userId, int groupId) {
        jdbc.update("INSERT INTO member (user_id, group_id, is_admin) VALUES (?, ?, TRUE)", userId, groupId);
    }

    @Override
    public List<MemberDetails> findDetailsByGroupId(int groupId) {
        return jdbc.query("""
                SELECT m.user_id, u.name, m.is_admin
                FROM member m JOIN "user" u ON u.id = m.user_id
                WHERE m.group_id = ?
                ORDER BY m.is_admin DESC, u.name, m.user_id
                """, (row, number) -> new MemberDetails(
                row.getInt("user_id"), row.getString("name"), row.getBoolean("is_admin")), groupId);
    }

    @Override
    public boolean removeRegularMember(int userId, int groupId) {
        return jdbc.update("DELETE FROM member WHERE user_id = ? AND group_id = ? AND NOT is_admin",
                userId, groupId) == 1;
    }
}
