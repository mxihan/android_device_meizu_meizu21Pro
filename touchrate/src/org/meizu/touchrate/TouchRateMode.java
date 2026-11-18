// SPDX-License-Identifier: Apache-2.0
package org.meizu.touchrate;

import android.content.Context;
import android.net.Uri;
import android.os.SystemProperties;
import android.util.Log;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

enum TouchRateMode {
    STANDARD("120", R.string.touch_rate_standard),
    HIGH("480", R.string.touch_rate_high),
    AUTOMATIC("auto", R.string.touch_rate_auto);

    static final Uri SUMMARY_URI =
            Uri.parse("content://org.meizu.touchrate.settings/getDynamicSummary");

    private static final String TAG = "MeizuTouchRate";
    private static final String MODE_PROPERTY = "persist.sys.meizu.touch_rate_mode";
    private static final Path MODE_NODE =
            Paths.get("/sys/devices/platform/main_touch.0/touch_report_rate_mode");

    private final String value;
    final int labelResId;

    TouchRateMode(String value, int labelResId) {
        this.value = value;
        this.labelResId = labelResId;
    }

    static boolean isAvailable() {
        return Files.isReadable(MODE_NODE);
    }

    static TouchRateMode current() {
        return switch (SystemProperties.get(MODE_PROPERTY, STANDARD.value)) {
            case "480" -> HIGH;
            case "auto" -> AUTOMATIC;
            default -> STANDARD;
        };
    }

    TouchRateMode next() {
        return switch (this) {
            case STANDARD -> HIGH;
            case HIGH -> AUTOMATIC;
            case AUTOMATIC -> STANDARD;
        };
    }

    boolean select(Context context) {
        if (!isAvailable()) {
            return false;
        }

        try {
            SystemProperties.set(MODE_PROPERTY, value);
        } catch (RuntimeException e) {
            Log.w(TAG, "Could not set the touch sampling mode", e);
            return false;
        }
        context.getContentResolver().notifyChange(SUMMARY_URI, null);
        return true;
    }
}
