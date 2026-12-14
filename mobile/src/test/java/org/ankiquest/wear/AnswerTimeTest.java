// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AnswerTimeTest {
    private static final long NOW = 1_700_000_000_000L;

    @Test
    public void usesTheTimeTheWatchMeasured() {
        assertEquals(4_000, AnswerTime.millis(4_000, NOW - 9_000, NOW));
    }

    @Test
    public void keepsTheWatchsTimeAfterThePhoneAppRestarted() {
        assertEquals(4_000, AnswerTime.millis(4_000, 0, NOW));
    }

    @Test
    public void measuresOnThePhoneForAnOlderWatchApp() {
        assertEquals(9_000, AnswerTime.millis(AnswerTime.UNKNOWN, NOW - 9_000, NOW));
    }

    @Test
    public void countsNoTimeWhenNeitherSideKnowsIt() {
        assertEquals(0, AnswerTime.millis(AnswerTime.UNKNOWN, 0, NOW));
    }

    @Test
    public void countsNoTimeWhenTheClockWentBack() {
        assertEquals(0, AnswerTime.millis(AnswerTime.UNKNOWN, NOW + 5_000, NOW));
    }
}
