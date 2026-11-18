// SPDX-License-Identifier: Apache-2.0
package org.meizu.touchrate;

import android.database.ContentObserver;
import android.graphics.drawable.Icon;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

public final class TouchRateTileService extends TileService {
    private final ContentObserver observer = new ContentObserver(new Handler(Looper.getMainLooper())) {
        @Override
        public void onChange(boolean selfChange) {
            refreshTile();
        }
    };
    private boolean listening;

    @Override
    public void onStartListening() {
        super.onStartListening();
        if (!listening) {
            getContentResolver().registerContentObserver(TouchRateMode.SUMMARY_URI, false, observer);
            listening = true;
        }
        refreshTile();
    }

    @Override
    public void onStopListening() {
        stopObserving();
        super.onStopListening();
    }

    @Override
    public void onClick() {
        super.onClick();
        TouchRateMode nextMode = TouchRateMode.current().next();
        if (!nextMode.select(this)) {
            Toast.makeText(this, R.string.touch_rate_error, Toast.LENGTH_SHORT).show();
        } else if (nextMode == TouchRateMode.AUTOMATIC) {
            String rate = getString(TouchRateMode.HIGH.labelResId);
            Toast.makeText(this, getString(R.string.touch_rate_auto_enabled, rate),
                    Toast.LENGTH_SHORT).show();
        }
        refreshTile();
    }

    @Override
    public void onDestroy() {
        stopObserving();
        super.onDestroy();
    }

    private void stopObserving() {
        if (listening) {
            getContentResolver().unregisterContentObserver(observer);
            listening = false;
        }
    }

    private void refreshTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }

        tile.setLabel(getString(R.string.touch_rate_title));
        if (TouchRateMode.isAvailable()) {
            TouchRateMode mode = TouchRateMode.current();
            tile.setState(mode == TouchRateMode.STANDARD ? Tile.STATE_INACTIVE : Tile.STATE_ACTIVE);
            tile.setSubtitle(getString(mode.labelResId));
            tile.setIcon(Icon.createWithResource(this, mode == TouchRateMode.AUTOMATIC
                    ? R.drawable.ic_touch_rate_game : R.drawable.ic_touch_rate));
        } else {
            tile.setIcon(Icon.createWithResource(this, R.drawable.ic_touch_rate));
            tile.setState(Tile.STATE_UNAVAILABLE);
            tile.setSubtitle(null);
        }
        tile.updateTile();
    }
}
