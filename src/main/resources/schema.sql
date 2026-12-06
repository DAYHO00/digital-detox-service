CREATE TABLE IF NOT EXISTS users (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 login_id VARCHAR(40) NOT NULL UNIQUE,
 password_hash VARCHAR(100) NOT NULL,
 nickname VARCHAR(40) NOT NULL,
 share_focus BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE TABLE IF NOT EXISTS detox_sessions (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 user_id BIGINT NOT NULL,
 started_at DATETIME(6) NOT NULL,
 ended_at DATETIME(6),
 goal_seconds INT NOT NULL,
 status VARCHAR(24) NOT NULL,
 INDEX session_owner_time (user_id, started_at),
 FOREIGN KEY (user_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS active_sessions (
 user_id BIGINT PRIMARY KEY,
 session_id BIGINT NOT NULL UNIQUE,
 FOREIGN KEY (user_id) REFERENCES users(id),
 FOREIGN KEY (session_id) REFERENCES detox_sessions(id)
);
CREATE TABLE IF NOT EXISTS session_results (
 session_id BIGINT PRIMARY KEY,
 user_id BIGINT NOT NULL,
 started_at DATETIME(6) NOT NULL,
 finished_at DATETIME(6) NOT NULL,
 INDEX result_owner_time (user_id, started_at),
 FOREIGN KEY (session_id) REFERENCES detox_sessions(id),
 FOREIGN KEY (user_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS detox_groups (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 name VARCHAR(60) NOT NULL,
 owner_id BIGINT,
 invite_code VARCHAR(24) NOT NULL UNIQUE,
 created_at DATETIME(6) NOT NULL,
 FOREIGN KEY (owner_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS group_members (
 group_id BIGINT NOT NULL,
 user_id BIGINT NOT NULL,
 joined_at DATETIME(6) NOT NULL,
 left_at DATETIME(6),
 PRIMARY KEY (group_id, user_id),
 INDEX memberships_by_user (user_id, left_at),
 FOREIGN KEY (group_id) REFERENCES detox_groups(id),
 FOREIGN KEY (user_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS weekly_results (
 group_id BIGINT NOT NULL,
 user_id BIGINT NOT NULL,
 week_start DATE NOT NULL,
 seconds BIGINT NOT NULL,
 placement INT NOT NULL,
 PRIMARY KEY (group_id, user_id, week_start),
 INDEX wins_by_user (user_id, placement),
 FOREIGN KEY (group_id, user_id) REFERENCES group_members(group_id, user_id)
);
CREATE TABLE IF NOT EXISTS league_members (
 group_id BIGINT NOT NULL,
 user_id BIGINT NOT NULL,
 week_start DATE NOT NULL,
 PRIMARY KEY (group_id, user_id, week_start),
 FOREIGN KEY (group_id, user_id) REFERENCES group_members(group_id, user_id)
);
CREATE TABLE IF NOT EXISTS group_weekly_results (
 group_id BIGINT NOT NULL,
 week_start DATE NOT NULL,
 total_seconds BIGINT NOT NULL,
 participant_count INT NOT NULL,
 placement INT NOT NULL,
 PRIMARY KEY (group_id, week_start),
 FOREIGN KEY (group_id) REFERENCES detox_groups(id)
);
CREATE TABLE IF NOT EXISTS user_achievements (
 user_id BIGINT NOT NULL,
 achievement_code VARCHAR(40) NOT NULL,
 PRIMARY KEY (user_id, achievement_code),
 FOREIGN KEY (user_id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS season_state (
 id INT PRIMARY KEY,
 next_week DATE
);
INSERT INTO season_state(id) SELECT 1 WHERE NOT EXISTS (SELECT 1 FROM season_state WHERE id = 1);
