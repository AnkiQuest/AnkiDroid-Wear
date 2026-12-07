// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear.anki;

import java.util.Collections;
import java.util.Set;

/**
 * Closed list of apps that serve AnkiDroid's FlashCardsContract. AnkiWear
 * never talks to any other app that declares a provider. AnkiQuest is an
 * AnkiDroid fork with the same provider code under its own identity.
 */
public enum FlashcardApp {
    ANKIDROID(
            "com.ichi2.anki",
            "com.ichi2.anki.flashcards",
            "com.ichi2.anki.permission.READ_WRITE_DATABASE",
            ProviderCheck.ANKIDROID_KEYS),
    ANKIQUEST(
            "org.ankiquest.ankidroid",
            "org.ankiquest.ankidroid.flashcards",
            "org.ankiquest.ankidroid.permission.READ_WRITE_DATABASE",
            Collections.emptySet());

    /** Used without asking when it passes the release-key check; every other app is opt-in. */
    public static final FlashcardApp DEFAULT = ANKIDROID;

    public final String packageName;
    public final String authority;
    public final String permission;

    /** Release keys built into AnkiWear; empty when the key is pinned when the user chooses the app. */
    public final Set<String> builtInKeys;

    FlashcardApp(String packageName, String authority, String permission, Set<String> builtInKeys) {
        this.packageName = packageName;
        this.authority = authority;
        this.permission = permission;
        this.builtInKeys = builtInKeys;
    }

    /** Whether the signing key is pinned when the user chooses the app, instead of built in. */
    public boolean pinnedOnChoice() {
        return builtInKeys.isEmpty();
    }
}
