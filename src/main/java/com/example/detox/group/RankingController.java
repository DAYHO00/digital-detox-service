package com.example.detox.group;

import com.example.detox.common.Store;
import java.time.*;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import static com.example.detox.common.Api.*;

@RestController
@RequestMapping("/api")
class RankingController {
    private final Store db;
    private final Seasons seasons;

    RankingController(Store db, Seasons seasons) {
        this.db = db;
        this.seasons = seasons;
    }

    record LeagueRow(long id, String name, double averageSeconds, int participants, int rank) {}
    record SeasonRow(LocalDate weekStart, long userId, String nickname, long seconds, int rank) {}
    record LeagueSeasonRow(LocalDate weekStart, long groupId, String name, double averageSeconds, int rank) {}

    @GetMapping("/groups/{group}/ranking")
    @Transactional(readOnly = true)
    List<Seasons.Score> ranking(@AuthenticationPrincipal Long user, @PathVariable long group) {
        GroupController.requireMember(db, group, user);
        return seasons.ranking(group, week(now()));
    }

    @GetMapping("/groups/{group}/seasons")
    @Transactional(readOnly = true)
    List<SeasonRow> history(@AuthenticationPrincipal Long user, @PathVariable long group) {
        GroupController.requireMember(db, group, user);
        return db.sql().query("""
                SELECT w.week_start, w.user_id, u.nickname, w.seconds, w.placement
                FROM weekly_results w JOIN users u ON u.id = w.user_id WHERE w.group_id = ?
                ORDER BY w.week_start DESC, w.placement, w.user_id
                """, (rs, row) -> new SeasonRow(rs.getObject(1, LocalDate.class), rs.getLong(2),
                rs.getString(3), rs.getLong(4), rs.getInt(5)), group);
    }

    @GetMapping("/league")
    List<LeagueRow> league() {
        return seasons.league(week(now())).stream().map(row -> new LeagueRow(row.id(), row.name(),
                row.averageSeconds(), row.participants(), row.rank())).toList();
    }

    @GetMapping("/league/seasons")
    List<LeagueSeasonRow> leagueHistory() {
        return db.sql().query("""
                SELECT w.week_start, g.id, g.name, w.placement,
                       w.total_seconds * 1.0 / w.participant_count AS average_seconds
                FROM group_weekly_results w JOIN detox_groups g ON g.id = w.group_id
                ORDER BY w.week_start DESC, w.placement, w.group_id
                """, (rs, row) -> new LeagueSeasonRow(rs.getObject(1, LocalDate.class), rs.getLong(2),
                rs.getString(3), rs.getDouble(5), rs.getInt(4)));
    }
}
