// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear;

/** How long a card was on screen before it was answered. */
final class AnswerTime {
    /** The watch app sent no time: it predates {@code time_taken}. */
    static final long UNKNOWN = -1;

    private AnswerTime() {
    }

    /**
     * @param fromWatch milliseconds measured on the watch, or {@link #UNKNOWN}
     * @param sentAt    when this process sent the card to the watch, 0 if it restarted since
     */
    static long millis(long fromWatch, long sentAt, long now) {
        if (fromWatch >= 0) {
            return fromWatch;
        }
        return sentAt == 0 ? 0 : Math.max(0, now - sentAt);
    }
}
