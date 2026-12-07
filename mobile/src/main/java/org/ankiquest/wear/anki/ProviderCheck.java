// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear.anki;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Checks, before every provider call, that the authority belongs to the
 * expected package and that the package is signed with a known key. An
 * app squatting AnkiDroid's authority while AnkiDroid is missing never
 * receives AnkiWear's calls.
 */
public class ProviderCheck {

    /**
     * SHA-256 of AnkiDroid's release signing certificate (Google Play and
     * GitHub releases, CN=Nicolas Raoul, O=http://nrw.free.fr), as
     * {@code apksigner verify --print-certs} prints it.
     */
    public static final String ANKIDROID_RELEASE_KEY =
            "2071534F0F4B5E54AE952DD275D70DA6E3459EE69909D2AB1B4843C4C5B21A45";

    /**
     * SHA-256 of the certificate F-Droid signs its AnkiDroid builds with.
     * F-Droid builds AnkiDroid itself and signs it with its own per-app key.
     */
    public static final String ANKIDROID_FDROID_KEY =
            "24A3D4756C62DD69C86DF69AA7FA327B2A6BF55F55C4A1749F99BD1DA75906BB";

    /** Every key a released AnkiDroid is signed with. */
    public static final Set<String> ANKIDROID_KEYS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(ANKIDROID_RELEASE_KEY, ANKIDROID_FDROID_KEY)));

    /** Platform seam: what PackageManager says about installed apps. */
    public interface InstalledApps {
        /** SHA-256 hex digests of the package's signing certificates; empty if not installed. */
        Set<String> signerDigests(String packageName);

        /** Package that currently holds the provider authority, or null. */
        String authorityHolder(String authority);
    }

    /** How AnkiWear itself was built. */
    public enum Build {
        RELEASE,

        /** Developer build: also trusts a self-built provider app signed with another key. */
        DEBUGGABLE,
    }

    /** Whether a provider app may be called, and if not, why. */
    public enum Trust {
        TRUSTED,
        NOT_INSTALLED,

        /** Another package holds the authority. */
        WRONG_HOLDER,

        /** The expected package, but not signed with a known key. */
        UNKNOWN_KEY,
    }

    private final InstalledApps installed;
    private final Build build;

    public ProviderCheck(InstalledApps installed, Build build) {
        this.installed = installed;
        this.build = build;
    }

    /** Checks {@code packageName} against release {@code keys} built into AnkiWear. */
    public Trust check(String packageName, String authority, Set<String> keys) {
        Trust trust = verify(packageName, authority, keys);

        // A self-built provider app is fine in a developer build of AnkiWear.
        if (trust == Trust.UNKNOWN_KEY && build == Build.DEBUGGABLE) {
            return Trust.TRUSTED;
        }
        return trust;
    }

    /** Checks {@code packageName} against the {@code key} pinned when the user chose it. */
    public Trust pinned(String packageName, String authority, String key) {
        return verify(packageName, authority, Collections.singleton(key));
    }

    /** Checks only that {@code packageName} is installed and holds {@code authority}: before a pin exists. */
    public Trust holder(String packageName, String authority) {
        String holder = installed.authorityHolder(authority);
        if (holder == null) {
            return Trust.NOT_INSTALLED;
        }
        if (!holder.equals(packageName)) {
            return Trust.WRONG_HOLDER;
        }
        if (installed.signerDigests(packageName).isEmpty()) {
            return Trust.NOT_INSTALLED;
        }
        return Trust.TRUSTED;
    }

    private Trust verify(String packageName, String authority, Set<String> keys) {
        Trust held = holder(packageName, authority);
        if (held != Trust.TRUSTED) {
            return held;
        }

        // Any signer in the lineage matches, so a rotated key keeps working.
        for (String digest : installed.signerDigests(packageName)) {
            for (String key : keys) {
                if (key.equalsIgnoreCase(digest)) {
                    return Trust.TRUSTED;
                }
            }
        }
        return Trust.UNKNOWN_KEY;
    }
}
