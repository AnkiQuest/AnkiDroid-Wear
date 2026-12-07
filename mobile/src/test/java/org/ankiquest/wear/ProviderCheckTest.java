// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear;

import static org.junit.Assert.assertEquals;

import org.ankiquest.wear.anki.ProviderCheck;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;

public class ProviderCheckTest {

    private static final String PACKAGE = "com.ichi2.anki";
    private static final String AUTHORITY = "com.ichi2.anki.flashcards";
    private static final String SQUATTER = "com.example.squatter";
    private static final String OTHER_KEY = "00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff";

    private final FakeInstalledApps installed = new FakeInstalledApps();

    private void installAnkiDroid(String... digests) {
        installed.signers.put(PACKAGE, new HashSet<>(Arrays.asList(digests)));
        installed.authorities.put(AUTHORITY, PACKAGE);
    }

    private ProviderCheck.Trust check(ProviderCheck.Build build) {
        return new ProviderCheck(installed, build).check(PACKAGE, AUTHORITY, ProviderCheck.ANKIDROID_KEYS);
    }

    private ProviderCheck.Trust check() {
        return check(ProviderCheck.Build.RELEASE);
    }

    @Test
    public void genuineAnkiDroidIsTrusted() {
        // PackageManager digests are lower-case hex.
        installAnkiDroid(ProviderCheck.ANKIDROID_RELEASE_KEY.toLowerCase(Locale.ROOT));

        assertEquals(ProviderCheck.Trust.TRUSTED, check());
    }

    @Test
    public void ankiDroidFromFDroidIsTrusted() {
        installAnkiDroid(ProviderCheck.ANKIDROID_FDROID_KEY.toLowerCase(Locale.ROOT));

        assertEquals(ProviderCheck.Trust.TRUSTED, check());
    }

    @Test
    public void anotherPackageHoldingTheAuthorityIsRejected() {
        installed.signers.put(SQUATTER, new HashSet<>(Arrays.asList(ProviderCheck.ANKIDROID_RELEASE_KEY)));
        installed.authorities.put(AUTHORITY, SQUATTER);

        assertEquals(ProviderCheck.Trust.WRONG_HOLDER, check());
        assertEquals(ProviderCheck.Trust.WRONG_HOLDER, check(ProviderCheck.Build.DEBUGGABLE));
    }

    @Test
    public void ankiDroidPackageWithAnUnknownKeyIsRejected() {
        installAnkiDroid(OTHER_KEY);

        assertEquals(ProviderCheck.Trust.UNKNOWN_KEY, check());
    }

    @Test
    public void unknownKeyIsAcceptedByADebuggableBuild() {
        installAnkiDroid(OTHER_KEY);

        assertEquals(ProviderCheck.Trust.TRUSTED, check(ProviderCheck.Build.DEBUGGABLE));
    }

    @Test
    public void rotatedKeyMatchesThroughTheCertificateHistory() {
        installAnkiDroid(ProviderCheck.ANKIDROID_RELEASE_KEY, OTHER_KEY);

        assertEquals(ProviderCheck.Trust.TRUSTED, check());
    }

    @Test
    public void notInstalled() {
        assertEquals(ProviderCheck.Trust.NOT_INSTALLED, check());
        assertEquals(ProviderCheck.Trust.NOT_INSTALLED, check(ProviderCheck.Build.DEBUGGABLE));
    }
}
