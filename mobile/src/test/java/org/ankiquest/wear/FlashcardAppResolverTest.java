// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.ankiquest.wear.anki.FlashcardApp;
import org.ankiquest.wear.anki.FlashcardAppResolver;
import org.ankiquest.wear.anki.FlashcardAppState;
import org.ankiquest.wear.anki.PinStore;
import org.ankiquest.wear.anki.ProviderCheck;
import org.ankiquest.wear.anki.StoredChoice;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class FlashcardAppResolverTest {

    private static final FlashcardApp ANKIDROID = FlashcardApp.ANKIDROID;
    private static final FlashcardApp ANKIQUEST = FlashcardApp.ANKIQUEST;

    private static class FakePins implements PinStore {
        StoredChoice choice = StoredChoice.NONE;

        @Override
        public StoredChoice load() {
            return choice;
        }

        @Override
        public void save(StoredChoice choice) {
            this.choice = choice;
        }
    }

    private final FakeInstalledApps installed = new FakeInstalledApps();
    private final FakePins pins = new FakePins();
    private final FlashcardAppResolver resolver =
            new FlashcardAppResolver(installed, pins, ProviderCheck.Build.RELEASE);

    private static List<FlashcardApp> only(FlashcardApp app) {
        return Collections.singletonList(app);
    }

    private static final List<FlashcardApp> BOTH = Arrays.asList(ANKIDROID, ANKIQUEST);

    @Test
    public void noneInstalled() {
        assertEquals(FlashcardAppState.NONE_INSTALLED, resolver.resolve());
        assertEquals(StoredChoice.NONE, pins.choice);
    }

    @Test
    public void ankiDroidWithItsReleaseKeyIsUsedWithoutAskingOrPinning() {
        // PackageManager digests are lower-case hex.
        installed.install(ANKIDROID, ProviderCheck.ANKIDROID_RELEASE_KEY.toLowerCase(Locale.ROOT));

        assertEquals(FlashcardAppState.ready(ANKIDROID, only(ANKIDROID)), resolver.resolve());
        assertEquals(StoredChoice.NONE, pins.choice);
    }

    @Test
    public void ankiQuestOnlyNeedsAnExplicitChoice() {
        installed.install(ANKIQUEST, "aq");

        assertEquals(FlashcardAppState.needsChoice(only(ANKIQUEST)), resolver.resolve());
        assertEquals(StoredChoice.NONE, pins.choice);

        assertTrue(resolver.choose(ANKIQUEST));
        assertEquals(FlashcardAppState.ready(ANKIQUEST, only(ANKIQUEST)), resolver.resolve());
    }

    @Test
    public void bothInstalledDefaultsToAnkiDroidUntilAnkiQuestIsChosen() {
        installed.install(ANKIDROID, ProviderCheck.ANKIDROID_RELEASE_KEY);
        installed.install(ANKIQUEST, "aq");

        assertEquals(FlashcardAppState.ready(ANKIDROID, BOTH), resolver.resolve());

        assertTrue(resolver.choose(ANKIQUEST));
        assertEquals(FlashcardAppState.ready(ANKIQUEST, BOTH), resolver.resolve());
    }

    @Test
    public void chosenAppUninstalledFallsBackToTheDefault() {
        installed.install(ANKIDROID, ProviderCheck.ANKIDROID_RELEASE_KEY);
        installed.install(ANKIQUEST, "aq");
        resolver.choose(ANKIQUEST);

        installed.uninstall(ANKIQUEST);

        assertEquals(FlashcardAppState.ready(ANKIDROID, only(ANKIDROID)), resolver.resolve());
    }

    @Test
    public void changedCertificateResetsTheChoiceAndAsksAgain() {
        installed.install(ANKIDROID, ProviderCheck.ANKIDROID_RELEASE_KEY);
        installed.install(ANKIQUEST, "aq");
        resolver.choose(ANKIQUEST);

        installed.install(ANKIQUEST, "evil");

        assertEquals(FlashcardAppState.needsChoice(BOTH), resolver.resolve());
        assertEquals(StoredChoice.REVOKED, pins.choice);

        // Asking again is sticky until the user picks.
        assertEquals(FlashcardAppState.needsChoice(BOTH), resolver.resolve());
    }

    @Test
    public void ankiDroidWithAnUnknownKeyIsNotUsed() {
        installed.install(ANKIDROID, ProviderCheck.ANKIDROID_RELEASE_KEY);
        resolver.resolve();

        installed.install(ANKIDROID, "evil");

        assertEquals(FlashcardAppState.UNVERIFIED, resolver.resolve());
        assertFalse(resolver.choose(ANKIDROID));
    }

    @Test
    public void debuggableBuildUsesASelfBuiltAnkiDroid() {
        installed.install(ANKIDROID, "self-built");
        FlashcardAppResolver debug = new FlashcardAppResolver(installed, pins, ProviderCheck.Build.DEBUGGABLE);

        assertEquals(FlashcardAppState.ready(ANKIDROID, only(ANKIDROID)), debug.resolve());
    }

    @Test
    public void choosingAnkiDroidAgainDropsTheAnkiQuestPin() {
        installed.install(ANKIDROID, ProviderCheck.ANKIDROID_RELEASE_KEY);
        installed.install(ANKIQUEST, "aq");
        resolver.choose(ANKIQUEST);

        assertTrue(resolver.choose(ANKIDROID));

        assertEquals(StoredChoice.NONE, pins.choice);
        assertEquals(FlashcardAppState.ready(ANKIDROID, BOTH), resolver.resolve());
    }

    @Test
    public void authorityHeldByAnUnexpectedPackageIsRejected() {
        installed.signers.put(ANKIDROID.packageName, Collections.singleton(ProviderCheck.ANKIDROID_RELEASE_KEY));
        installed.authorities.put(ANKIDROID.authority, "com.example.squatter");

        assertEquals(FlashcardAppState.UNVERIFIED, resolver.resolve());
        assertFalse(resolver.choose(ANKIDROID));
    }

    @Test
    public void squattedAuthorityRevokesAnExistingPin() {
        installed.install(ANKIDROID, ProviderCheck.ANKIDROID_RELEASE_KEY);
        installed.install(ANKIQUEST, "aq");
        resolver.choose(ANKIQUEST);

        installed.authorities.put(ANKIQUEST.authority, "com.example.squatter");

        assertEquals(FlashcardAppState.needsChoice(only(ANKIDROID)), resolver.resolve());
    }
}
