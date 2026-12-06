package com.offleague.focus;

import android.content.Intent;
import android.provider.Settings;
import com.facebook.react.bridge.*;

public final class FocusModule extends ReactContextBaseJavaModule {
    public FocusModule(ReactApplicationContext context) {
        super(context);
    }

    @Override public String getName() { return "FocusGuard"; }

    @ReactMethod
    public void settings(String kind) {
        var context = getReactApplicationContext();
        var action = "usage".equals(kind) ? Settings.ACTION_USAGE_ACCESS_SETTINGS : Settings.ACTION_ACCESSIBILITY_SETTINGS;
        context.startActivity(new Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    @ReactMethod
    public void permissions(Promise promise) {
        var context = getReactApplicationContext();
        var result = Arguments.createMap();
        result.putBoolean("usage", FocusState.usage(context));
        result.putBoolean("accessibility", FocusState.accessibility(context) && FocusAccessibilityService.connected());
        promise.resolve(result);
    }

    @ReactMethod
    public void begin(String id, double milliseconds, String apiUrl, String token, Promise promise) {
        UiThreadUtil.runOnUiThread(() -> {
            var context = getReactApplicationContext();
            if (!FocusState.usage(context) || !FocusState.accessibility(context) || !FocusAccessibilityService.connected()) {
                promise.reject("PERMISSIONS", "사용 정보와 접근성 권한을 켜 주세요.");
                return;
            }
            try {
                FocusState.begin(context, id, (long) milliseconds);
                FocusDelivery.attach(id, apiUrl, token);
                promise.resolve(null);
            } catch (IllegalStateException failure) {
                promise.reject("STATE", failure);
            }
        });
    }

    @ReactMethod
    public void state(Promise promise) {
        UiThreadUtil.runOnUiThread(() -> {
            var context = getReactApplicationContext();
            FocusState.refresh(context);
            var state = FocusState.data(context);
            var result = Arguments.createMap();
            result.putString("id", state.getString("id", ""));
            result.putString("status", state.getString("status", "MISSING"));
            result.putDouble("elapsedMillis", state.getLong("elapsed", FocusState.elapsed(state)));
            promise.resolve(result);
        });
    }

    @ReactMethod
    public void clear(String id) {
        UiThreadUtil.runOnUiThread(() -> {
            var state = FocusState.data(getReactApplicationContext());
            if (id.equals(state.getString("id", ""))) state.edit().clear().commit();
            FocusDelivery.forget(id);
        });
    }

    @ReactMethod
    public void stop(String id, Promise promise) {
        UiThreadUtil.runOnUiThread(() -> {
            var state = FocusState.data(getReactApplicationContext());
            if (id.equals(state.getString("id", ""))) {
                state.edit().putString("status", "STOPPED").putLong("elapsed", FocusState.elapsed(state)).commit();
                FocusDelivery.send(getReactApplicationContext());
            }
            promise.resolve(null);
        });
    }
}
