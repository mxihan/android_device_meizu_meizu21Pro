// SPDX-License-Identifier: Apache-2.0
package org.meizu.touchrate;

import android.Manifest;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

public final class TouchRateSummaryProvider extends ContentProvider {
    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        getContext().enforceCallingOrSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS,
                "Reading the touch sampling summary requires a system settings client");
        if (!"getDynamicSummary".equals(method)) {
            return null;
        }

        Bundle result = new Bundle();
        result.putString("com.android.settings.summary", getContext().getString(
                TouchRateMode.isAvailable() ? TouchRateMode.current().labelResId
                        : R.string.touch_rate_unavailable));
        return result;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs,
            String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }
}
