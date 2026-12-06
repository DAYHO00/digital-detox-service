package com.example.detox.common;

import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class Store {
    private final JdbcTemplate sql;

    public Store(JdbcTemplate sql) {
        this.sql = sql;
    }

    public JdbcTemplate sql() {
        return sql;
    }

    public long insert(String query, Object... args) {
        var keys = new GeneratedKeyHolder();
        sql.update(connection -> {
            var statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < args.length; i++) statement.setObject(i + 1, args[i]);
            return statement;
        }, keys);
        return keys.getKey().longValue();
    }

    public List<Map<String, Object>> rows(String query, Object... args) {
        return sql.queryForList(query, args);
    }

    public void lockUser(long user) {
        sql.queryForObject("SELECT id FROM users WHERE id = ? FOR UPDATE", Long.class, user);
    }

    public long seconds(long user, LocalDateTime from, LocalDateTime to) {
        return sql.queryForObject("""
                SELECT COALESCE(SUM(TIMESTAMPDIFF(SECOND, GREATEST(started_at, ?),
                  LEAST(finished_at, ?))), 0)
                FROM session_results WHERE user_id = ? AND finished_at > ? AND started_at < ?
                """, Long.class, from, to, user, from, to);
    }
}
