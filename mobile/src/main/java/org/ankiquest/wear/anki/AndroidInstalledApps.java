// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear.anki;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Build;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** {@link ProviderCheck.InstalledApps} backed by PackageManager. */
public class AndroidInstalledApps implements ProviderCheck.InstalledApps {

    private final Context context;

    public AndroidInstalledApps(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override
    public Set<String> signerDigests(String packageName) {
        Signature[] signatures;
        try {
            signatures = signatures(packageName);
        } catch (PackageManager.NameNotFoundException e) {
            return Collections.emptySet();
        }

        Set<String> digests = new HashSet<>();
        for (Signature signature : signatures) {
            digests.add(sha256(signature.toByteArray()));
        }
        return digests;
    }

    @Override
    public String authorityHolder(String authority) {
        ProviderInfo info = context.getPackageManager().resolveContentProvider(authority, 0);
        if (info == null) {
            return null;
        }
        return info.packageName;
    }

    /** The app's name as the launcher shows it. */
    public String label(FlashcardApp app) {
        PackageManager pm = context.getPackageManager();
        try {
            return pm.getApplicationLabel(pm.getApplicationInfo(app.packageName, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return app.packageName;
        }
    }

    /** Current signers; with key rotation, the whole lineage. */
    private Signature[] signatures(String packageName) throws PackageManager.NameNotFoundException {
        PackageManager pm = context.getPackageManager();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            @SuppressWarnings("deprecation")
            PackageInfo info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES);
            @SuppressWarnings("deprecation")
            Signature[] signatures = info.signatures;
            return signatures == null ? new Signature[0] : signatures;
        }

        PackageInfo info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES);
        SigningInfo signing = info.signingInfo;
        if (signing == null) {
            return new Signature[0];
        }
        Signature[] signatures = signing.hasMultipleSigners()
                ? signing.getApkContentsSigners()
                : signing.getSigningCertificateHistory();
        return signatures == null ? new Signature[0] : signatures;
    }

    private static String sha256(byte[] bytes) {
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }

        StringBuilder hex = new StringBuilder();
        for (byte b : md.digest(bytes)) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    /** Whether AnkiWear is a developer build (FLAG_DEBUGGABLE). */
    public static ProviderCheck.Build build(Context context) {
        if ((context.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            return ProviderCheck.Build.DEBUGGABLE;
        }
        return ProviderCheck.Build.RELEASE;
    }
}
