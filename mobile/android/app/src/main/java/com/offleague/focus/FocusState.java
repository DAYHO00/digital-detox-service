package com.offleague.focus;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.AppOpsManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Process;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityManager;
import java.util.UUID;

final class FocusState {
    private static final String PROCESS_RUN = UUID.randomUUID().toString();

    private FocusState() {}

    static SharedPreferences data(Context context) {
        return context.getSharedPreferences("focus", Context.MODE_PRIVATE);
    }

    static boolean usage(Context context) {
        AppOpsManager manager = context.getSystemService(AppOpsManager.class);
        return manager.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(),
                context.getPackageName()) == AppOpsManager.MODE_ALLOWED;
    }

    static boolean accessibility(Context context) {
        var manager = context.getSystemService(AccessibilityManager.class);
        var expected = new ComponentName(context, FocusAccessibilityService.class);
        for (var info : manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
            var service = info.getResolveInfo().serviceInfo;
            if (expected.equals(new ComponentName(service.packageName, service.name))) return true;
        }
        return false;
    }

    static long elapsed(SharedPreferences state) {
        return Math.max(0, SystemClock.elapsedRealtime() - state.getLong("start", 0));
    }

    static void begin(Context context, String id, long targetMillis) {
        if (!data(context).edit().clear().putString("id", id).putString("run", PROCESS_RUN)
                .putLong("start", SystemClock.elapsedRealtime()).putLong("target", targetMillis)
                .putString("status", "RUNNING").commit()) {
            throw new IllegalStateException("Could not persist focus session");
        }
    }

    static void refresh(Context context) {
        var state = data(context);
        if (!"RUNNING".equals(state.getString("status", ""))) return;
        if (!PROCESS_RUN.equals(state.getString("run", "")) || !usage(context) || !accessibility(context)
                || !FocusAccessibilityService.connected()) {
            finish(context, "INVALID");
        } else if (elapsed(state) >= state.getLong("target", Long.MAX_VALUE)) {
            finish(context, "READY");
        }
    }

    static void finish(Context context, String status) {
        var state = data(context);
        if ("RUNNING".equals(state.getString("status", ""))) {
            state.edit().putString("status", status).putLong("elapsed", elapsed(state)).commit();
        }
    }
}
