package com.yannik.anki;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** package -> signer digests; authority -> holding package. */
class FakeInstalledApps implements ProviderCheck.InstalledApps {
    final Map<String, Set<String>> signers = new HashMap<>();
    final Map<String, String> authorities = new HashMap<>();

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
