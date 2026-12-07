// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.ankiquest.wear.anki.FlashcardApp;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class FlashcardAppManifestTest {

    /** Without these, Android hides the app (package visibility) or never shows its permission dialog. */
    @Test
    public void manifestDeclaresEveryFlashcardApp() throws IOException {
        // Gradle runs unit tests from the module directory.
        String manifest = new String(
                Files.readAllBytes(Paths.get("src/main/AndroidManifest.xml")), StandardCharsets.UTF_8);

        for (FlashcardApp app : FlashcardApp.values()) {
            assertTrue(app.permission, manifest.contains("<uses-permission android:name=\"" + app.permission + "\""));
            assertTrue(app.packageName, manifest.contains("<package android:name=\"" + app.packageName + "\""));
            assertTrue(app.authority, manifest.contains("<provider android:authorities=\"" + app.authority + "\""));
        }
    }

    /** Every AnkiQuest build installs as org.ankiquest.ankidroid. */
    @Test
    public void ankiQuestIsOrgDotAnkiquest() {
        FlashcardApp app = FlashcardApp.ANKIQUEST;

        assertEquals("org.ankiquest.ankidroid", app.packageName);
        assertEquals("org.ankiquest.ankidroid.flashcards", app.authority);
        assertEquals("org.ankiquest.ankidroid.permission.READ_WRITE_DATABASE", app.permission);
    }
}
