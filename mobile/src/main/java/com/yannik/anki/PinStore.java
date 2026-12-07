package com.yannik.anki;

/** Persistence seam for the user's choice of flashcard app. */
public interface PinStore {
    StoredChoice load();

    void save(StoredChoice choice);
}
