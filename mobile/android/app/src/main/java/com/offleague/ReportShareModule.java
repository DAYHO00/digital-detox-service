package com.offleague;

import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.view.View;
import androidx.core.content.FileProvider;
import com.facebook.react.bridge.Promise;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.ReactMethod;
import com.facebook.react.bridge.UIManager;
import com.facebook.react.bridge.UiThreadUtil;
import com.facebook.react.uimanager.UIManagerHelper;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public final class ReportShareModule extends ReactContextBaseJavaModule {
    public ReportShareModule(ReactApplicationContext context) {
        super(context);
    }

    @Override public String getName() {
        return "ReportShare";
    }

    @ReactMethod
    public void share(int tag, Promise promise) {
        ReactApplicationContext context = getReactApplicationContext();
        UiThreadUtil.runOnUiThread(() -> {
            try {
                UIManager manager = UIManagerHelper.getUIManagerForReactTag(context, tag);
                View report = manager == null ? null : manager.resolveView(tag);
                if (report == null || report.getWidth() <= 0 || report.getHeight() <= 0) {
                    throw new IllegalStateException("Report layout is unavailable");
                }
                Bitmap bitmap = Bitmap.createBitmap(report.getWidth(), report.getHeight(), Bitmap.Config.ARGB_8888);
                report.draw(new Canvas(bitmap));
                context.runOnNativeModulesQueueThread(() -> writeImage(bitmap, promise));
            } catch (RuntimeException error) {
                promise.reject("REPORT_CAPTURE_FAILED", error);
            }
        });
    }

    private void writeImage(Bitmap bitmap, Promise promise) {
        ReactApplicationContext context = getReactApplicationContext();
        try {
            File folder = new File(context.getCacheDir(), "shared-reports");
            if (!folder.mkdirs() && !folder.isDirectory()) {
                throw new IOException("Cannot create report cache");
            }
            long cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1);
            File[] expired = folder.listFiles(file -> file.lastModified() < cutoff);
            if (expired != null) {
                for (File file : expired) file.delete();
            }
            File image = File.createTempFile("off-league-report-", ".png", folder);
            try (FileOutputStream output = new FileOutputStream(image)) {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                    throw new IOException("Cannot encode report");
                }
            } catch (IOException error) {
                image.delete();
                throw error;
            }
            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".reports", image);
            UiThreadUtil.runOnUiThread(() -> openChooser(uri, promise));
        } catch (IOException | RuntimeException error) {
            promise.reject("REPORT_IMAGE_FAILED", error);
        } finally {
            bitmap.recycle();
        }
    }

    private void openChooser(Uri uri, Promise promise) {
        try {
            Activity activity = getCurrentActivity();
            if (activity == null || activity.isFinishing()) {
                throw new IllegalStateException("Share activity is unavailable");
            }
            Intent send = new Intent(Intent.ACTION_SEND)
                    .setType("image/png")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            send.setClipData(ClipData.newRawUri("OFF LEAGUE", uri));
            activity.startActivity(Intent.createChooser(send, null));
            promise.resolve(null);
        } catch (RuntimeException error) {
            promise.reject("REPORT_SHARE_FAILED", error);
        }
    }
}
