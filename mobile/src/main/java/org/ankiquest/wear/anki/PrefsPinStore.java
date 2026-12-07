// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear.anki;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * {@link PinStore} in its own SharedPreferences file: synchronous, read
 * before every provider call, and kept out of the default preferences,
 * which are sent to the watch.
 */
public class PrefsPinStore implements PinStore {

    private static final String PREFS = "flashcard_app";
    private static final String KEY_APP = "app";
    private static final String KEY_PACKAGE = "package";
    private static final String KEY_DIGEST = "sha256";
    private static final String KEY_REVOKED = "revoked";

    private final SharedPreferences prefs;

    public PrefsPinStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    @Override
    public StoredChoice load() {
        if (prefs.getBoolean(KEY_REVOKED, false)) {
            return StoredChoice.REVOKED;
        }

        String name = prefs.getString(KEY_APP, null);
        if (name == null) {
            return StoredChoice.NONE;
        }
        FlashcardApp app = null;
        for (FlashcardApp candidate : FlashcardApp.values()) {
            if (candidate.name().equals(name)) {
                app = candidate;
            }
        }
        String pkg = prefs.getString(KEY_PACKAGE, null);
        String digest = prefs.getString(KEY_DIGEST, null);
        if (app == null || pkg == null || digest == null) {
            return StoredChoice.REVOKED;
        }
        return StoredChoice.pinned(app, pkg, digest);
    }

    @Override
    public void save(StoredChoice choice) {
        SharedPreferences.Editor edit = prefs.edit().clear();
        switch (choice.kind) {
            case NONE:
                break;
            case REVOKED:
                edit.putBoolean(KEY_REVOKED, true);
                break;
            case PINNED:
                edit.putString(KEY_APP, choice.app.name())
                        .putString(KEY_PACKAGE, choice.packageName)
                        .putString(KEY_DIGEST, choice.digest);
                break;
        }
        edit.apply();
    }
}
