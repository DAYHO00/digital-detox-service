package com.example.detox.group;

import com.example.detox.achievement.Achievements;
import com.example.detox.common.Store;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.example.detox.common.Api.*;

@Service
public class Seasons {
    record Score(long id, String name, long seconds, int rank) {}
    record League(long id, String name, long totalSeconds, int participants, int rank) {
        double averageSeconds() { return (double) totalSeconds / participants; }
    }

    private final Store db;
    private final Achievements achievements;

    Seasons(Store db, Achievements achievements) {
        this.db = db;
        this.achievements = achievements;
    }

    List<Score> ranking(long group, LocalDate week) {
        var from = boundary(week);
        var to = boundary(week.plusWeeks(1));
        var scores = db.sql().query("""
                SELECT m.user_id, u.nickname, COALESCE(SUM(TIMESTAMPDIFF(SECOND,
                  GREATEST(r.started_at, m.joined_at, ?),
                  LEAST(r.finished_at, COALESCE(m.left_at, ?), ?))), 0) AS seconds
                FROM group_members m JOIN users u ON u.id = m.user_id
                LEFT JOIN session_results r ON r.user_id = m.user_id
                  AND r.finished_at > GREATEST(m.joined_at, ?)
                  AND r.started_at < LEAST(COALESCE(m.left_at, ?), ?)
                WHERE m.group_id = ? AND m.joined_at < ? AND (m.left_at IS NULL OR m.left_at > ?)
                GROUP BY m.user_id, u.nickname ORDER BY seconds DESC, m.user_id
                """, (rs, row) -> new Score(rs.getLong(1), rs.getString(2), rs.getLong(3), 0),
                from, to, to, from, to, to, group, to, from);
        var ranked = new ArrayList<Score>();
        int rank = 0;
        long previous = -1;
        for (Score score : scores) {
            if (previous != score.seconds()) rank = ranked.size() + 1;
            ranked.add(new Score(score.id(), score.name(), score.seconds(), rank));
            previous = score.seconds();
        }
        return ranked;
    }

    List<League> league(LocalDate week) {
        var from = boundary(week);
        var to = boundary(week.plusWeeks(1));
        var sorted = db.sql().query("""
                SELECT g.id, g.name, COALESCE(SUM(TIMESTAMPDIFF(SECOND, GREATEST(r.started_at, ?),
                  LEAST(r.finished_at, ?))), 0), COUNT(DISTINCT m.user_id)
                FROM group_members m JOIN detox_groups g ON g.id = m.group_id
                LEFT JOIN session_results r ON r.user_id = m.user_id
                  AND r.finished_at > ? AND r.started_at < ?
                WHERE m.joined_at <= ? AND (m.left_at IS NULL OR m.left_at > ?)
                GROUP BY g.id, g.name ORDER BY g.id
                """, (rs, row) -> new League(rs.getLong(1), rs.getString(2), rs.getLong(3), rs.getInt(4), 0),
                from, to, from, to, from, from);
        sorted.sort((a, b) -> compareAverage(b, a));
        var ranked = new ArrayList<League>();
        int rank = 0;
        League previous = null;
        for (League value : sorted) {
            if (previous == null || compareAverage(previous, value) != 0) rank = ranked.size() + 1;
            ranked.add(new League(value.id(), value.name(), value.totalSeconds(), value.participants(), rank));
            previous = value;
        }
        return ranked;
    }

    private static int compareAverage(League a, League b) {
        return BigDecimal.valueOf(a.totalSeconds()).multiply(BigDecimal.valueOf(b.participants()))
                .compareTo(BigDecimal.valueOf(b.totalSeconds()).multiply(BigDecimal.valueOf(a.participants())));
    }

    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void closeWeeks() {
        var state = db.sql().query("SELECT next_week FROM season_state WHERE id = 1 FOR UPDATE",
                (rs, row) -> rs.getObject(1, LocalDate.class));
        LocalDate next = state.getFirst();
        LocalDateTime earliestGroup = db.sql().queryForObject("SELECT MIN(created_at) FROM detox_groups",
                (rs, row) -> rs.getObject(1, LocalDateTime.class));
        if (next == null && earliestGroup == null) return;
        if (next == null) next = week(earliestGroup);
        var time = now();
        snapshot(week(time));
        LocalDateTime cutoff = time.minusDays(1).minusMinutes(10);
        while (!boundary(next.plusWeeks(1)).isAfter(cutoff)) {
            close(next);
            next = next.plusWeeks(1);
        }
        db.sql().update("UPDATE season_state SET next_week = ? WHERE id = 1", next);
    }

    private void close(LocalDate week) {
        snapshot(week);
        var groups = db.sql().queryForList("SELECT id FROM detox_groups WHERE created_at < ?", Long.class, boundary(week.plusWeeks(1)));
        for (long group : groups) {
            for (Score score : ranking(group, week)) {
                db.sql().update("INSERT INTO weekly_results(group_id, user_id, week_start, seconds, placement) VALUES (?, ?, ?, ?, ?)",
                        group, score.id(), week, score.seconds(), score.rank());
            }
        }
        for (League score : league(week)) {
            db.sql().update("""
                    INSERT INTO group_weekly_results(group_id, week_start, total_seconds, participant_count, placement)
                    VALUES (?, ?, ?, ?, ?)
                    """, score.id(), week, score.totalSeconds(), score.participants(), score.rank());
        }
        achievements.seasonClosed(week);
    }

    private void snapshot(LocalDate week) {
        var start = boundary(week);
        db.sql().update("""
                INSERT INTO league_members(group_id, user_id, week_start)
                SELECT m.group_id, m.user_id, ? FROM group_members m
                LEFT JOIN league_members l ON l.group_id = m.group_id AND l.user_id = m.user_id AND l.week_start = ?
                WHERE m.joined_at <= ? AND (m.left_at IS NULL OR m.left_at > ?) AND l.user_id IS NULL
                """, week, week, start, start);
    }
}
