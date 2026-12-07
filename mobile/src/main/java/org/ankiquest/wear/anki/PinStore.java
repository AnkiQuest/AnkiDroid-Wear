// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear.anki;

/** Persistence seam for the user's choice of flashcard app. */
public interface PinStore {
    StoredChoice load();

    void save(StoredChoice choice);
}
