// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear.anki;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Which flashcard app AnkiWear talks to, or why it talks to none. */
public final class FlashcardAppState {

    public enum Kind {
        NONE_INSTALLED,

        /** Nothing usable, and AnkiDroid's authority answered but failed {@link ProviderCheck}. */
        UNVERIFIED,

        /** Usable apps, but the user must pick one. */
        NEEDS_CHOICE,

        READY,
    }

    public static final FlashcardAppState NONE_INSTALLED =
            new FlashcardAppState(Kind.NONE_INSTALLED, null, Collections.emptyList());
    public static final FlashcardAppState UNVERIFIED =
            new FlashcardAppState(Kind.UNVERIFIED, null, Collections.emptyList());

    public final Kind kind;

    /** The app to talk to; set only when {@link Kind#READY}. */
    public final FlashcardApp app;

    /** Installed apps that pass {@link ProviderCheck}. */
    public final List<FlashcardApp> candidates;

    private FlashcardAppState(Kind kind, FlashcardApp app, List<FlashcardApp> candidates) {
        this.kind = kind;
        this.app = app;
        this.candidates = Collections.unmodifiableList(candidates);
    }

    public static FlashcardAppState needsChoice(List<FlashcardApp> candidates) {
        return new FlashcardAppState(Kind.NEEDS_CHOICE, null, candidates);
    }

    public static FlashcardAppState ready(FlashcardApp app, List<FlashcardApp> candidates) {
        return new FlashcardAppState(Kind.READY, app, candidates);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof FlashcardAppState)) {
            return false;
        }
        FlashcardAppState other = (FlashcardAppState) o;
        return kind == other.kind && app == other.app && candidates.equals(other.candidates);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, app, candidates);
    }

    @Override
    public String toString() {
        return "FlashcardAppState(" + kind + ", " + app + ", " + candidates + ")";
    }
}
