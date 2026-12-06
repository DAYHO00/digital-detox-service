package com.example.detox.group;

import com.example.detox.common.Store;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import static com.example.detox.common.Api.*;

@RestController
@RequestMapping("/api/groups")
class GroupController {
    private final Store db;

    GroupController(Store db) {
        this.db = db;
    }

    record Create(String name) {}
    record Join(String inviteCode) {}
    record Group(long id, String name, String inviteCode) {}

    @GetMapping
    List<Map<String, Object>> list(@AuthenticationPrincipal Long user) {
        return db.rows("""
                SELECT g.id, g.name, g.invite_code, g.owner_id
                FROM detox_groups g JOIN group_members m ON m.group_id = g.id
                WHERE m.user_id = ? AND m.left_at IS NULL ORDER BY g.id
                """, user);
    }

    @PostMapping
    @Transactional
    Group create(@AuthenticationPrincipal Long user, @RequestBody Create input) {
        String name = required(input.name(), 60);
        String code = UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        var time = now();
        long id = db.insert("INSERT INTO detox_groups(name, owner_id, invite_code, created_at) VALUES (?, ?, ?, ?)",
                name, user, code, time);
        db.sql().update("INSERT INTO group_members(group_id, user_id, joined_at) VALUES (?, ?, ?)", id, user, time);
        return new Group(id, name, code);
    }

    @PostMapping("/join")
    @Transactional
    Group join(@AuthenticationPrincipal Long user, @RequestBody Join input) {
        var code = required(input.inviteCode(), 24);
        Group group = db.sql().query("SELECT id, name FROM detox_groups WHERE invite_code = ? FOR UPDATE",
                (rs, row) -> new Group(rs.getLong(1), rs.getString(2), code), code).stream().findFirst()
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "초대 코드를 확인해 주세요."));
        var previous = db.rows("SELECT left_at FROM group_members WHERE group_id = ? AND user_id = ?", group.id(), user);
        if (!previous.isEmpty()) {
            if (previous.getFirst().get("left_at") == null) return group;
            throw error(HttpStatus.CONFLICT, "탈퇴한 그룹에는 다시 가입할 수 없습니다.");
        }
        db.sql().update("INSERT INTO group_members(group_id, user_id, joined_at) VALUES (?, ?, ?)", group.id(), user, now());
        db.sql().update("UPDATE detox_groups SET owner_id = ? WHERE id = ? AND owner_id IS NULL", user, group.id());
        return group;
    }

    @DeleteMapping("/{group}/membership")
    @Transactional
    void leave(@AuthenticationPrincipal Long user, @PathVariable long group) {
        var owners = db.sql().queryForList("SELECT owner_id FROM detox_groups WHERE id = ? FOR UPDATE", Long.class, group);
        requireMember(db, group, user);
        db.sql().update("UPDATE group_members SET left_at = ? WHERE group_id = ? AND user_id = ?", now(), group, user);
        if (owners.getFirst().equals(user)) {
            db.sql().update("""
                    UPDATE detox_groups SET owner_id = (SELECT user_id FROM group_members
                      WHERE group_id = ? AND left_at IS NULL ORDER BY joined_at, user_id LIMIT 1)
                    WHERE id = ?
                    """, group, group);
        }
    }

    @GetMapping("/{group}/members")
    @Transactional(readOnly = true)
    List<Map<String, Object>> members(@AuthenticationPrincipal Long user, @PathVariable long group) {
        requireMember(db, group, user);
        return db.rows("""
                SELECT u.id, u.nickname, CASE WHEN u.share_focus = TRUE AND s.id IS NOT NULL
                  AND TIMESTAMPDIFF(SECOND, s.started_at, ?) < s.goal_seconds
                  THEN GREATEST(0, TIMESTAMPDIFF(SECOND, s.started_at, ?)) ELSE NULL END AS focus_seconds
                FROM group_members m JOIN users u ON u.id = m.user_id
                LEFT JOIN active_sessions a ON a.user_id = u.id
                LEFT JOIN detox_sessions s ON s.id = a.session_id
                WHERE m.group_id = ? AND m.left_at IS NULL ORDER BY m.joined_at, u.id
                """, now(), now(), group);
    }

    public static void requireMember(Store db, long group, long user) {
        if (db.rows("SELECT user_id FROM group_members WHERE group_id = ? AND user_id = ? AND left_at IS NULL",
                group, user).isEmpty()) {
            throw error(HttpStatus.FORBIDDEN, "그룹 구성원만 조회할 수 있습니다.");
        }
    }
}
