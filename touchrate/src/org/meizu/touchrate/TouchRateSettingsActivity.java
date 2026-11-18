// SPDX-License-Identifier: Apache-2.0
package org.meizu.touchrate;

import android.app.Activity;
import android.app.AlertDialog;
import android.database.ContentObserver;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ListView;
import android.widget.Toast;

public final class TouchRateSettingsActivity extends Activity {
    private AlertDialog dialog;
    private final ContentObserver observer = new ContentObserver(new Handler(Looper.getMainLooper())) {
        @Override
        public void onChange(boolean selfChange) {
            refreshSelection();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AlertDialog.Builder builder = new AlertDialog.Builder(this).setTitle(R.string.touch_rate_title);
        if (TouchRateMode.isAvailable()) {
            TouchRateMode[] modes = TouchRateMode.values();
            String[] labels = new String[modes.length];
            for (int i = 0; i < modes.length; i++) {
                labels[i] = getString(modes[i].labelResId);
            }
            builder.setSingleChoiceItems(labels, TouchRateMode.current().ordinal(), (window, which) -> {
                if (modes[which].select(this)) {
                    window.dismiss();
                } else {
                    refreshSelection();
                    Toast.makeText(this, R.string.touch_rate_error, Toast.LENGTH_SHORT).show();
                }
            }).setNegativeButton(android.R.string.cancel, null);
        } else {
            builder.setMessage(R.string.touch_rate_unavailable).setPositiveButton(android.R.string.ok, null);
        }

        dialog = builder.create();
        dialog.setOnDismissListener(window -> finish());
        dialog.show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        getContentResolver().registerContentObserver(TouchRateMode.SUMMARY_URI, false, observer);
        refreshSelection();
    }

    @Override
    protected void onStop() {
        getContentResolver().unregisterContentObserver(observer);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            dialog.setOnDismissListener(null);
            dialog.dismiss();
        }
        super.onDestroy();
    }

    private void refreshSelection() {
        ListView choices = dialog.getListView();
        if (choices != null) {
            choices.setItemChecked(TouchRateMode.current().ordinal(), true);
        }
    }
}
