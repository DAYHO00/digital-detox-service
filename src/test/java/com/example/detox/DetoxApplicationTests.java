package com.example.detox;

import com.example.detox.common.Api;
import com.example.detox.group.Seasons;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.mysql.MySQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DetoxApplicationTests {
    @LocalServerPort int port;
    @Autowired JdbcTemplate db;
    @Autowired ObjectMapper json;
    @Autowired Seasons seasons;
    private final HttpClient client = HttpClient.newHttpClient();

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry properties) {
        if (!"true".equals(System.getenv("DETOX_TEST_MYSQL"))) return;
        var mysql = new MySQLContainer("mysql:8.0");
        mysql.start();
        properties.add("spring.datasource.url", mysql::getJdbcUrl);
        properties.add("spring.datasource.username", mysql::getUsername);
        properties.add("spring.datasource.password", mysql::getPassword);
    }

    @Test
    void concurrentStartsAndDuplicateCompletionCreditOnlyOneSession() throws Exception {
        var login = register("session_user");
        String token = login.get("token").asString();
        long user = login.get("profile").get("id").asLong();
        assertEquals(400, call("POST", "/sessions", token, "{\"minutes\":1}").statusCode());
        String start = "{\"minutes\":1,\"usageAllowed\":true,\"accessibilityAllowed\":true}";
        var ready = new CountDownLatch(1);
        try (var threads = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = new java.util.ArrayList<Future<HttpResponse<String>>>();
            for (int i = 0; i < 100; i++) {
                futures.add(threads.submit(() -> {
                    ready.await();
                    return call("POST", "/sessions", token, start);
                }));
            }
            ready.countDown();
            int success = 0;
            for (var future : futures) {
                var response = future.get(30, TimeUnit.SECONDS);
                if (response.statusCode() == 200) success++;
                else assertEquals(409, response.statusCode(), response.body());
            }
            assertEquals(1, success);
        }
        long id = db.queryForObject("SELECT session_id FROM active_sessions WHERE user_id = ?", Long.class, user);
        String complete = "/sessions/" + id + "/complete";
        String verified = "{\"elapsedMillis\":60000,\"verified\":true}";
        assertEquals(409, call("POST", complete, token, verified).statusCode());
        db.update("UPDATE detox_sessions SET started_at = ? WHERE id = ?", Api.now().minusSeconds(61), id);
        for (int i = 0; i < 3; i++) {
            assertEquals("COMPLETED", ok(call("POST", complete, token, verified)).get("status").asString());
        }
        assertEquals(1L, db.queryForObject("SELECT COUNT(*) FROM session_results WHERE user_id = ?", Long.class, user));
        assertEquals(60, ok(call("GET", "/stats", token, null)).get("totalSeconds").asLong());
        assertEquals(4, ok(call("GET", "/achievements", token, null)).size());

        var foreign = register("other_user");
        assertEquals(404, call("POST", complete, foreign.get("token").asString(), verified).statusCode());
        long stopped = ok(call("POST", "/sessions", token, start)).get("id").asLong();
        assertEquals("STOPPED", ok(call("POST", "/sessions/" + stopped + "/stop", token, null)).get("status").asString());
        long invalid = ok(call("POST", "/sessions", token, start)).get("id").asLong();
        assertEquals("VERIFICATION_FAILED", ok(call("POST", "/sessions/" + invalid + "/complete", token,
                "{\"elapsedMillis\":0,\"verified\":false}")).get("status").asString());
        assertEquals(60, ok(call("GET", "/stats", token, null)).get("totalSeconds").asLong());
    }

    @Test
    void groupPrivacySharedRanksAndJoinCutoff() throws Exception {
        var owner = register("owner_user");
        var peer = register("peer_user");
        String ownerToken = owner.get("token").asString();
        String peerToken = peer.get("token").asString();
        var group = ok(call("POST", "/groups", ownerToken, "{\"name\":\"스터디\"}"));
        assertEquals(1, ok(call("GET", "/groups", ownerToken, null)).size());
        long id = group.get("id").asLong();
        String path = "/groups/" + id;
        assertEquals(403, call("GET", path + "/ranking", peerToken, null).statusCode());
        assertEquals(401, call("GET", path + "/members", null, null).statusCode());
        ok(call("POST", "/groups/join", peerToken, "{\"inviteCode\":\"" + group.get("inviteCode").asString() + "\"}"));
        var ranks = ok(call("GET", path + "/ranking", ownerToken, null));
        assertEquals(2, ranks.size());
        for (JsonNode rank : ranks) assertEquals(1, rank.get("rank").asInt());
        assertEquals(2, ok(call("GET", path + "/members", ownerToken, null)).size());
        long peerId = peer.get("profile").get("id").asLong();
        long focus = ok(call("POST", "/sessions", peerToken,
                "{\"minutes\":15,\"usageAllowed\":true,\"accessibilityAllowed\":true}")).get("id").asLong();
        assertTrue(ok(call("GET", path + "/members", ownerToken, null)).get(1).get("focus_seconds").isNull());
        ok(call("PUT", "/me", peerToken, "{\"nickname\":\"스터디원\",\"shareFocus\":true}"));
        assertTrue(ok(call("GET", path + "/members", ownerToken, null)).get(1).get("focus_seconds").isNumber());
        ok(call("POST", "/sessions/" + focus + "/stop", peerToken, null));
        assertEquals(0, ok(call("GET", path + "/seasons", ownerToken, null)).size());
        assertTrue(ok(call("GET", "/league", ownerToken, null)).isArray());
        assertEquals(200, call("DELETE", path + "/membership", ownerToken, null).statusCode());
        assertEquals(peerId,
                ok(call("GET", "/groups", peerToken, null)).get(0).get("owner_id").asLong());
        assertEquals(409, call("POST", "/groups/join", ownerToken, "{\"inviteCode\":\"" + group.get("inviteCode").asString() + "\"}").statusCode());
    }

    @Test
    void weeklyClosureSplitsTimeAndKeepsOriginalLeagueParticipants() throws Exception {
        var owner = register("season_owner");
        var peer = register("season_peer");
        long ownerId = owner.get("profile").get("id").asLong();
        long peerId = peer.get("profile").get("id").asLong();
        String token = owner.get("token").asString();
        var group = ok(call("POST", "/groups", token, "{\"name\":\"시즌 그룹\"}"));
        long id = group.get("id").asLong();
        ok(call("POST", "/groups/join", peer.get("token").asString(),
                "{\"inviteCode\":\"" + group.get("inviteCode").asString() + "\"}"));
        var week = Api.week(Api.now()).minusWeeks(2);
        var start = Api.boundary(week);
        db.update("UPDATE detox_groups SET created_at = ? WHERE id = ?", start.minusMinutes(1), id);
        db.update("UPDATE group_members SET joined_at = ? WHERE group_id = ? AND user_id = ?",
                start.minusMinutes(1), id, ownerId);
        db.update("UPDATE group_members SET joined_at = ? WHERE group_id = ? AND user_id = ?",
                start.plusSeconds(10), id, peerId);
        success(ownerId, start.minusSeconds(30), start.plusSeconds(30));
        success(peerId, start.minusSeconds(10), start.plusSeconds(50));
        db.update("UPDATE season_state SET next_week = ? WHERE id = 1", week);
        seasons.closeWeeks();
        seasons.closeWeeks();
        var history = ok(call("GET", "/groups/" + id + "/seasons", token, null));
        var weekRows = new java.util.ArrayList<JsonNode>();
        for (var row : history) if (row.get("weekStart").asString().equals(week.toString())) weekRows.add(row);
        assertEquals(2, weekRows.size(), history.toString());
        assertEquals(peerId, weekRows.getFirst().get("userId").asLong());
        assertEquals(40, weekRows.getFirst().get("seconds").asLong());
        assertEquals(30, weekRows.getLast().get("seconds").asLong());
        assertEquals(1, db.queryForObject("SELECT COUNT(*) FROM league_members WHERE group_id = ? AND week_start = ?",
                Integer.class, id, week));
        assertEquals(30, db.queryForObject("""
                SELECT total_seconds FROM group_weekly_results WHERE group_id = ? AND week_start = ?
                """, Integer.class, id, week));
        assertEquals(1, db.queryForObject("""
                SELECT COUNT(*) FROM user_achievements WHERE user_id = ? AND achievement_code = 'SEASON_WIN'
                """, Integer.class, peerId));
    }

    private void success(long user, LocalDateTime start, LocalDateTime finish) {
        db.update("""
                INSERT INTO detox_sessions(user_id, started_at, ended_at, goal_seconds, status)
                VALUES (?, ?, ?, 60, 'COMPLETED')
                """, user, start, finish);
        long id = db.queryForObject("SELECT MAX(id) FROM detox_sessions WHERE user_id = ?", Long.class, user);
        db.update("INSERT INTO session_results(session_id, user_id, started_at, finished_at) VALUES (?, ?, ?, ?)",
                id, user, start, finish);
    }

    private JsonNode register(String name) throws Exception {
        return ok(call("POST", "/auth/register", null,
                "{\"loginId\":\"" + name + "\",\"password\":\"testpass123\",\"nickname\":\"" + name + "\"}"));
    }

    private JsonNode ok(HttpResponse<String> response) {
        assertEquals(200, response.statusCode(), response.body());
        return json.readTree(response.body());
    }

    private HttpResponse<String> call(String method, String path, String token, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api" + path))
                .timeout(Duration.ofSeconds(20)).header("Content-Type", "application/json");
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return client.send(builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }
}
