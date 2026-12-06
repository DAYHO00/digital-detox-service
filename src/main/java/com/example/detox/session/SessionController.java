package com.example.detox.session;

import com.example.detox.achievement.Achievements;
import com.example.detox.common.Store;
import java.time.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.*;
import static com.example.detox.common.Api.*;

@RestController
@RequestMapping("/api")
class SessionController {
    private static final int MAX_MINUTES = 1440;
    private static final int GRACE_SECONDS = 600;
    private final Store db;
    private final Achievements achievements;
    private final TransactionTemplate transactions;

    SessionController(Store db, Achievements achievements, TransactionTemplate transactions) {
        this.db = db;
        this.achievements = achievements;
        this.transactions = transactions;
    }

    record Start(int minutes, boolean usageAllowed, boolean accessibilityAllowed) {}
    record End(long elapsedMillis, boolean verified) {}
    record Session(long id, Instant startedAt, Instant deadline, int goalSeconds, String status) {}
    record Active(Session session) {}
    record Stats(long todaySeconds, long weekSeconds, long totalSeconds, String grade, List<Session> history) {}

    @GetMapping("/sessions/active")
    @Transactional
    Active active(@AuthenticationPrincipal Long user) {
        db.lockUser(user);
        return new Active(current(user, now()));
    }

    @PostMapping("/sessions")
    @Transactional
    Session start(@AuthenticationPrincipal Long user, @RequestBody Start input) {
        if (!input.usageAllowed() || !input.accessibilityAllowed()
                || input.minutes() < 1 || input.minutes() > MAX_MINUTES) {
            throw error(HttpStatus.BAD_REQUEST, "권한 두 가지와 1~1440분의 목표가 필요합니다.");
        }
        db.lockUser(user);
        LocalDateTime time = now();
        if (current(user, time) != null) throw error(HttpStatus.CONFLICT, "이미 진행 중인 세션이 있습니다.");
        int goal = input.minutes() * 60;
        long id = db.insert("INSERT INTO detox_sessions(user_id, started_at, goal_seconds, status) VALUES (?, ?, ?, 'ACTIVE')",
                user, time, goal);
        db.sql().update("INSERT INTO active_sessions(user_id, session_id) VALUES (?, ?)", user, id);
        return session(id, time, goal, "ACTIVE");
    }

    @PostMapping("/sessions/{id}/complete")
    @Transactional
    Session complete(@AuthenticationPrincipal Long user, @PathVariable long id, @RequestBody End input) {
        db.lockUser(user);
        Session session = owned(user, id);
        if (!session.status().equals("ACTIVE")) return session;
        LocalDateTime time = now();
        Instant instant = time.toInstant(ZoneOffset.UTC);
        if (input.verified() && instant.isBefore(session.deadline())) {
            throw error(HttpStatus.CONFLICT, "목표 시간이 아직 지나지 않았습니다.");
        }
        boolean verified = input.verified()
                && !instant.isAfter(session.deadline().plusSeconds(GRACE_SECONDS))
                && input.elapsedMillis() >= session.goalSeconds() * 1000L
                && input.elapsedMillis() <= Duration.between(session.startedAt(), instant).toMillis() + 5000;
        if (verified) {
            var began = utc(session.startedAt()).truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
            db.sql().update("INSERT INTO session_results(session_id, user_id, started_at, finished_at) VALUES (?, ?, ?, ?)",
                    id, user, began, began.plusSeconds(session.goalSeconds()));
            achievements.sessionRecorded(user);
        }
        return end(user, session, time, verified ? "COMPLETED" : "VERIFICATION_FAILED");
    }

    @PostMapping("/sessions/{id}/stop")
    @Transactional
    Session stop(@AuthenticationPrincipal Long user, @PathVariable long id) {
        db.lockUser(user);
        Session session = owned(user, id);
        return session.status().equals("ACTIVE") ? end(user, session, now(), "STOPPED") : session;
    }

    @GetMapping("/stats")
    @Transactional
    Stats stats(@AuthenticationPrincipal Long user) {
        db.lockUser(user);
        LocalDateTime time = now();
        current(user, time);
        long total = db.sql().queryForObject("""
                SELECT COALESCE(SUM(TIMESTAMPDIFF(SECOND, started_at, finished_at)), 0)
                FROM session_results WHERE user_id = ?
                """, Long.class, user);
        String grade = total >= 60 * 3600 ? "골드" : total >= 10 * 3600 ? "실버" : "브론즈";
        var history = db.sql().query("""
                SELECT id, started_at, goal_seconds, status FROM detox_sessions
                WHERE user_id = ? ORDER BY started_at DESC, id DESC LIMIT 100
                """, (rs, row) -> session(rs.getLong(1), rs.getObject(2, LocalDateTime.class),
                rs.getInt(3), rs.getString(4)), user);
        return new Stats(db.seconds(user, boundary(today(time)), time),
                db.seconds(user, boundary(week(time)), time), total, grade, history);
    }

    private Session current(long user, LocalDateTime time) {
        var ids = db.sql().queryForList("SELECT session_id FROM active_sessions WHERE user_id = ?", Long.class, user);
        if (ids.isEmpty()) return null;
        Session session = owned(user, ids.getFirst());
        if (time.toInstant(ZoneOffset.UTC).isAfter(session.deadline().plusSeconds(GRACE_SECONDS))) {
            end(user, session, time, "VERIFICATION_FAILED");
            return null;
        }
        return session;
    }

    @Scheduled(initialDelay = 60_000, fixedDelay = 60_000)
    void expireAbandoned() {
        LocalDateTime time = now();
        var users = db.sql().queryForList("""
                SELECT a.user_id FROM active_sessions a JOIN detox_sessions s ON s.id = a.session_id
                WHERE TIMESTAMPDIFF(SECOND, s.started_at, ?) > s.goal_seconds + ?
                ORDER BY s.started_at LIMIT 100
                """, Long.class, time, GRACE_SECONDS);
        for (long user : users) {
            transactions.executeWithoutResult(transaction -> {
                db.lockUser(user);
                current(user, time);
            });
        }
    }

    private Session owned(long user, long id) {
        return db.sql().query("""
                SELECT started_at, goal_seconds, status FROM detox_sessions WHERE id = ? AND user_id = ?
                """, (rs, row) -> session(id, rs.getObject(1, LocalDateTime.class), rs.getInt(2), rs.getString(3)),
                id, user).stream().findFirst().orElseThrow(() -> error(HttpStatus.NOT_FOUND, "세션을 찾을 수 없습니다."));
    }

    private Session end(long user, Session session, LocalDateTime time, String status) {
        db.sql().update("UPDATE detox_sessions SET ended_at = ?, status = ? WHERE id = ?", time, status, session.id());
        db.sql().update("DELETE FROM active_sessions WHERE user_id = ? AND session_id = ?", user, session.id());
        return session(session.id(), utc(session.startedAt()), session.goalSeconds(), status);
    }

    private static Session session(long id, LocalDateTime start, int goal, String status) {
        return new Session(id, start.toInstant(ZoneOffset.UTC), start.plusSeconds(goal).toInstant(ZoneOffset.UTC), goal, status);
    }

    private static LocalDateTime utc(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
