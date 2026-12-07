// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear;

import org.ankiquest.wear.anki.FlashcardApp;
import org.ankiquest.wear.anki.ProviderCheck;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** package -> signer digests; authority -> holding package. */
class FakeInstalledApps implements ProviderCheck.InstalledApps {
    final Map<String, Set<String>> signers = new HashMap<>();
    final Map<String, String> authorities = new HashMap<>();

    void install(FlashcardApp app, String digest) {
        signers.put(app.packageName, Collections.singleton(digest));
        authorities.put(app.authority, app.packageName);
    }

    void uninstall(FlashcardApp app) {
        signers.remove(app.packageName);
        authorities.remove(app.authority);
    }

    @Override
    public Set<String> signerDigests(String packageName) {
        Set<String> digests = signers.get(packageName);
        return digests == null ? Collections.emptySet() : digests;
    }

    @Override
    public String authorityHolder(String authority) {
        return authorities.get(authority);
    }
}
