package com.offleague.focus;

import android.content.Context;
import android.os.SystemClock;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

final class FocusDelivery {
    private record Target(String id, String apiUrl, String token) {}
    private static Target target;
    private static boolean sending;
    private static long nextAttempt;

    private FocusDelivery() {}

    static synchronized void attach(String id, String apiUrl, String token) {
        target = new Target(id, apiUrl, token);
        nextAttempt = 0;
    }

    static synchronized void forget(String id) {
        if (target != null && target.id().equals(id)) target = null;
    }

    static synchronized void send(Context context) {
        if (target == null || sending || SystemClock.elapsedRealtime() < nextAttempt) return;
        var state = FocusState.data(context);
        if (!target.id().equals(state.getString("id", ""))) return;
        String status = state.getString("status", "");
        if (!"READY".equals(status) && !"INVALID".equals(status) && !"STOPPED".equals(status)) return;
        Target pending = target;
        long elapsed = state.getLong("elapsed", 0);
        sending = true;
        nextAttempt = SystemClock.elapsedRealtime() + 5000;
        new Thread(() -> {
            try {
                if (submit(pending, status, elapsed)) {
                    synchronized (FocusDelivery.class) {
                        if (target == pending) target = null;
                    }
                }
            } finally {
                synchronized (FocusDelivery.class) {
                    sending = false;
                }
            }
        }, "focus-result").start();
    }

    private static boolean submit(Target target, String status, long elapsed) {
        HttpURLConnection connection = null;
        try {
            boolean stopped = "STOPPED".equals(status);
            String action = stopped ? "/stop" : "/complete";
            var url = new URL(target.apiUrl() + "/sessions/" + target.id() + action);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", "Bearer " + target.token());
            if (!stopped) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                String payload = "{\"elapsedMillis\":" + elapsed + ",\"verified\":" + "READY".equals(status) + "}";
                try (var output = connection.getOutputStream()) {
                    output.write(payload.getBytes(StandardCharsets.UTF_8));
                }
            }
            int response = connection.getResponseCode();
            return response == 200 || response == 401 || response == 404;
        } catch (java.io.IOException failure) {
            return false;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
