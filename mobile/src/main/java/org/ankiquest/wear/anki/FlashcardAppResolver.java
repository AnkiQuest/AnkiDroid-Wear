// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear.anki;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Decides which flashcard app to talk to.
 *
 * <pre>
 *   stored pin valid? --yes--> READY(pinned)
 *        | no (uninstalled -> NONE, cert/authority changed -> REVOKED)
 *        v
 *   REVOKED? --yes--> NEEDS_CHOICE
 *        | no
 *        v
 *   AnkiDroid with its release key? --yes--> READY(AnkiDroid)
 *        | no
 *        v
 *   NEEDS_CHOICE, UNVERIFIED or NONE_INSTALLED
 * </pre>
 */
public class FlashcardAppResolver {

    private final ProviderCheck.InstalledApps installed;
    private final PinStore pins;
    private final ProviderCheck check;

    public FlashcardAppResolver(ProviderCheck.InstalledApps installed, PinStore pins, ProviderCheck.Build build) {
        this.installed = installed;
        this.pins = pins;
        this.check = new ProviderCheck(installed, build);
    }

    public FlashcardAppState resolve() {
        List<FlashcardApp> candidates = candidates();
        StoredChoice choice = checkPin(pins.load(), candidates);

        // A valid pin wins.
        if (choice.kind == StoredChoice.Kind.PINNED) {
            return FlashcardAppState.ready(choice.app, candidates);
        }

        if (candidates.isEmpty()) {
            return noneUsable();
        }

        // A broken pin asks again instead of switching silently.
        if (choice.kind == StoredChoice.Kind.REVOKED) {
            return FlashcardAppState.needsChoice(candidates);
        }

        // No choice yet: only the default is used without asking; its key is built in.
        if (!candidates.contains(FlashcardApp.DEFAULT)) {
            return FlashcardAppState.needsChoice(candidates);
        }
        return FlashcardAppState.ready(FlashcardApp.DEFAULT, candidates);
    }

    /** User picked {@code app} from the list; pins its current certificate unless the key is built in. */
    public boolean choose(FlashcardApp app) {
        if (!candidates().contains(app)) {
            return false;
        }

        // Back to the default: no pin, the release-key check runs on every call.
        if (app == FlashcardApp.DEFAULT) {
            pins.save(StoredChoice.NONE);
            return true;
        }
        return pin(app);
    }

    /** Installed apps that pass {@link ProviderCheck}. */
    private List<FlashcardApp> candidates() {
        List<FlashcardApp> result = new ArrayList<>();
        for (FlashcardApp app : FlashcardApp.values()) {
            if (trust(app) == ProviderCheck.Trust.TRUSTED) {
                result.add(app);
            }
        }
        return result;
    }

    /** A built-in key is checked here; a pinned key only once chosen, in {@link #checkPin}. */
    private ProviderCheck.Trust trust(FlashcardApp app) {
        if (app.pinnedOnChoice()) {
            return check.holder(app.packageName, app.authority);
        }
        return check.check(app.packageName, app.authority, app.builtInKeys);
    }

    /** Says "could not be verified" rather than "not installed" when AnkiDroid's authority answered. */
    private FlashcardAppState noneUsable() {
        if (trust(FlashcardApp.DEFAULT) == ProviderCheck.Trust.NOT_INSTALLED) {
            return FlashcardAppState.NONE_INSTALLED;
        }
        return FlashcardAppState.UNVERIFIED;
    }

    /** Validates the stored choice; persists the downgrade when it no longer holds. */
    private StoredChoice checkPin(StoredChoice choice, List<FlashcardApp> candidates) {
        if (choice.kind != StoredChoice.Kind.PINNED) {
            return choice;
        }

        // Uninstalled: forget it, the default takes over.
        if (installed.signerDigests(choice.app.packageName).isEmpty()) {
            pins.save(StoredChoice.NONE);
            return StoredChoice.NONE;
        }

        // Different certificate or package, or authority squatted: ask again.
        boolean valid = candidates.contains(choice.app)
                && choice.packageName.equals(choice.app.packageName)
                && check.pinned(choice.packageName, choice.app.authority, choice.digest)
                == ProviderCheck.Trust.TRUSTED;
        if (!valid) {
            pins.save(StoredChoice.REVOKED);
            return StoredChoice.REVOKED;
        }
        return choice;
    }

    private boolean pin(FlashcardApp app) {
        Set<String> digests = installed.signerDigests(app.packageName);
        if (digests.isEmpty()) {
            return false;
        }
        pins.save(StoredChoice.pinned(app, app.packageName, Collections.min(digests)));
        return true;
    }
}
