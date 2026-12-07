// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear.anki;

import java.util.Objects;

/** What the user last chose. */
public final class StoredChoice {

    public enum Kind {
        /** Nothing chosen yet: the default is used if installed. */
        NONE,

        /** A pinned-on-choice app chosen, bound to its package and signing certificate. */
        PINNED,

        /** A pin stopped matching: the user must choose again. */
        REVOKED,
    }

    public static final StoredChoice NONE = new StoredChoice(Kind.NONE, null, null, null);
    public static final StoredChoice REVOKED = new StoredChoice(Kind.REVOKED, null, null, null);

    public final Kind kind;
    public final FlashcardApp app;
    public final String packageName;
    public final String digest;

    private StoredChoice(Kind kind, FlashcardApp app, String packageName, String digest) {
        this.kind = kind;
        this.app = app;
        this.packageName = packageName;
        this.digest = digest;
    }

    public static StoredChoice pinned(FlashcardApp app, String packageName, String digest) {
        return new StoredChoice(Kind.PINNED, app, packageName, digest);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof StoredChoice)) {
            return false;
        }
        StoredChoice other = (StoredChoice) o;
        return kind == other.kind && app == other.app
                && Objects.equals(packageName, other.packageName)
                && Objects.equals(digest, other.digest);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, app, packageName, digest);
    }

    @Override
    public String toString() {
        return "StoredChoice(" + kind + ", " + app + ", " + packageName + ", " + digest + ")";
    }
}
