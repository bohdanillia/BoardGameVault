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
}
