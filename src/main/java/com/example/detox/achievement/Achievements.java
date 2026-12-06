package com.example.detox.achievement;

import com.example.detox.common.Store;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Service;
import static com.example.detox.common.Api.today;

@Service
public class Achievements {
    private final Store db;

    public Achievements(Store db) {
        this.db = db;
    }

    Set<String> earned(long user) {
        return new HashSet<>(db.sql().queryForList(
                "SELECT achievement_code FROM user_achievements WHERE user_id = ?", String.class, user));
    }

    // Called after credit is recorded while the session transaction holds the user's row lock.
    public void sessionRecorded(long user) {
        Set<String> earned = earned(user);
        long total = db.sql().queryForObject("""
                SELECT COALESCE(SUM(TIMESTAMPDIFF(SECOND, started_at, finished_at)), 0)
                FROM session_results WHERE user_id = ?
                """, Long.class, user);
        if (!earned.contains("STREAK_3") && streak(user)) earn(user, earned, "STREAK_3");
        if (total >= 3600) earn(user, earned, "HOUR_1");
        if (total >= 36000) earn(user, earned, "HOUR_10");
    }

    public void seasonClosed(LocalDate week) {
        db.sql().update("""
                INSERT INTO user_achievements(user_id, achievement_code)
                SELECT DISTINCT w.user_id, 'SEASON_WIN' FROM weekly_results w
                LEFT JOIN user_achievements a ON a.user_id = w.user_id AND a.achievement_code = 'SEASON_WIN'
                WHERE w.week_start = ? AND w.placement = 1 AND w.seconds > 0 AND a.user_id IS NULL
                """, week);
    }

    private boolean streak(long user) {
        var days = new HashSet<LocalDate>();
        db.sql().query("SELECT started_at, finished_at FROM session_results WHERE user_id = ?", rs -> {
            var start = today(rs.getObject(1, LocalDateTime.class));
            var finish = today(rs.getObject(2, LocalDateTime.class).minusNanos(1));
            for (var date = start; !date.isAfter(finish); date = date.plusDays(1)) days.add(date);
        }, user);
        return days.stream().anyMatch(day -> days.contains(day.plusDays(1)) && days.contains(day.plusDays(2)));
    }

    private void earn(long user, Set<String> earned, String code) {
        if (earned.add(code)) db.sql().update(
                "INSERT INTO user_achievements(user_id, achievement_code) VALUES (?, ?)", user, code);
    }
}
