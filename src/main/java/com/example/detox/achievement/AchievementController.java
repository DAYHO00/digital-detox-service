package com.example.detox.achievement;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AchievementController {
    private final Achievements awards;

    AchievementController(Achievements awards) {
        this.awards = awards;
    }

    record Badge(String code, String name, String description, boolean earned) {}

    @GetMapping("/api/achievements")
    List<Badge> achievements(@AuthenticationPrincipal Long user) {
        var earned = awards.earned(user);
        return List.of(
                new Badge("STREAK_3", "꾸준한 집중", "3일 연속 성공", earned.contains("STREAK_3")),
                new Badge("HOUR_1", "집중의 시작", "누적 성공 1시간", earned.contains("HOUR_1")),
                new Badge("HOUR_10", "집중 습관", "누적 성공 10시간", earned.contains("HOUR_10")),
                new Badge("SEASON_WIN", "시즌 우승", "주간 그룹 순위 1위", earned.contains("SEASON_WIN")));
    }
}
