// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear.anki;

import android.content.Context;
import android.net.Uri;

/** Entry point for the rest of the app: which flashcard app to call, and its provider URIs. */
public final class FlashcardApps {

    private FlashcardApps() {
    }

    public static FlashcardAppResolver resolver(Context context) {
        return new FlashcardAppResolver(
                new AndroidInstalledApps(context),
                new PrefsPinStore(context),
                AndroidInstalledApps.build(context));
    }

    /** The current state; checks the provider's package and signing key. */
    public static FlashcardAppState resolve(Context context) {
        return resolver(context).resolve();
    }

    /**
     * A FlashCardsContract URI, which names AnkiDroid's authority, moved to
     * {@code app}'s authority. Path and query stay as they are.
     */
    public static Uri uri(FlashcardApp app, Uri contractUri) {
        return contractUri.buildUpon().authority(app.authority).build();
    }
}
