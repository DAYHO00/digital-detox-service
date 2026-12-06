package com.offleague.focus;

import android.accessibilityservice.AccessibilityService;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.telecom.TelecomManager;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.offleague.MainActivity;
import java.util.Locale;

public final class FocusAccessibilityService extends AccessibilityService {
    private static volatile boolean connected;
    private final Handler main = new Handler(Looper.getMainLooper());
    private WindowManager windows;
    private LinearLayout overlay;
    private TextView countdown;
    private String foreground;

    static boolean connected() { return connected; }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            update();
            boolean running = "RUNNING".equals(FocusState.data(FocusAccessibilityService.this).getString("status", ""));
            main.postDelayed(this, running ? 500 : 2500);
        }
    };

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        windows = getSystemService(WindowManager.class);
        foreground = getPackageName();
        connected = true;
        main.removeCallbacks(tick);
        main.post(tick);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        boolean found = false;
        for (var window : getWindows()) {
            if (window.getType() != AccessibilityWindowInfo.TYPE_APPLICATION || !window.isActive()) continue;
            var root = window.getRoot();
            if (root != null && root.getPackageName() != null) {
                foreground = root.getPackageName().toString();
                found = true;
                break;
            }
        }
        if (!found && overlay == null && event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                && event.getPackageName() != null) {
            foreground = event.getPackageName().toString();
        }
        update();
    }

    private void update() {
        FocusState.refresh(this);
        FocusDelivery.send(this);
        var state = FocusState.data(this);
        if (!"RUNNING".equals(state.getString("status", "")) || exempt(foreground)) {
            hide();
            return;
        }
        if (overlay == null) show();
        if (countdown != null) {
            long seconds = Math.max(0, (state.getLong("target", 0) - FocusState.elapsed(state) + 999) / 1000);
            countdown.setText(String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60));
        }
    }

    private boolean exempt(String pkg) {
        if (pkg == null || pkg.equals(getPackageName()) || "com.android.systemui".equals(pkg)
                || "com.android.phone".equals(pkg) || "com.android.server.telecom".equals(pkg)
                || "com.android.incallui".equals(pkg) || "com.samsung.android.incallui".equals(pkg)) return true;
        var telecom = getSystemService(TelecomManager.class);
        return telecom != null
                && (pkg.equals(telecom.getDefaultDialerPackage()) || pkg.equals(telecom.getSystemDialerPackage()));
    }

    private void show() {
        var content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setBackgroundColor(Color.rgb(223, 242, 223));
        var title = label("집중 세션 진행 중", 22);
        countdown = label("", 54);
        content.addView(title);
        content.addView(countdown);
        content.addView(button("타이머로 돌아가기", Color.rgb(40, 113, 78), Color.WHITE, this::openTimer));
        content.addView(button("전화 열기", Color.rgb(255, 253, 245), Color.rgb(23, 62, 47), () -> {
            hide();
            try {
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (ActivityNotFoundException unavailable) {
                Toast.makeText(this, "기기에 전화 앱이 없습니다.", Toast.LENGTH_SHORT).show();
            }
        }));
        content.addView(button("긴급 해제 · 세션 중단", Color.rgb(255, 207, 185), Color.rgb(23, 62, 47), () -> {
            FocusState.finish(this, "STOPPED");
            FocusDelivery.send(this);
            openTimer();
        }));
        var params = new WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.OPAQUE);
        try {
            windows.addView(content, params);
            overlay = content;
        } catch (RuntimeException invalidWindow) {
            FocusState.finish(this, "INVALID");
            countdown = null;
        }
    }

    private TextView label(String value, int size) {
        var view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(Color.rgb(23, 62, 47));
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private Button button(String name, int background, int foreground, Runnable action) {
        var button = new Button(this);
        button.setText(name);
        button.setBackgroundTintList(ColorStateList.valueOf(background));
        button.setTextColor(foreground);
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private void openTimer() {
        hide();
        startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private void hide() {
        if (overlay != null) windows.removeViewImmediate(overlay);
        overlay = null;
        countdown = null;
    }

    @Override public void onInterrupt() {
        FocusState.finish(this, "INVALID");
        FocusDelivery.send(this);
        hide();
    }

    @Override public boolean onUnbind(Intent intent) {
        disconnect();
        return super.onUnbind(intent);
    }

    @Override public void onDestroy() {
        disconnect();
        super.onDestroy();
    }

    private void disconnect() {
        connected = false;
        main.removeCallbacks(tick);
        FocusState.finish(this, "INVALID");
        FocusDelivery.send(this);
        hide();
    }
}
