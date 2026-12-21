// SPDX-License-Identifier: GPL-2.0-or-later

package org.ankiquest.wear;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Source contract for the fields crossing the phone and watch module boundary. */
public class ReviewSourceWireTest {
    private static String phone() throws IOException {
        return Files.readString(Path.of("src/main/java/org/ankiquest/wear/WearMessageListenerService.java"));
    }

    private static String watch() throws IOException {
        return Files.readString(Path.of("../wear/src/main/java/org/ankiquest/wear/ReviewFragment.java"));
    }

    private static String between(String source, String start, String end) {
        int first = source.indexOf(start);
        assertTrue("missing " + start, first >= 0);
        int last = source.indexOf(end, first + start.length());
        assertTrue("missing " + end, last > first);
        return source.substring(first, last);
    }

    @Test
    public void phoneTagsEachSentCardWithItsSourceApp() throws IOException {
        String send = between(phone(), "private void sendCardToWear", "public void onMessageReceived");
        assertTrue("card JSON must carry the app that supplied its IDs",
                send.contains("message.put(CommonIdentifiers.REVIEW_SOURCE_APP"));
    }

    @Test
    public void watchEchoesSourceOfDisplayedCardInAnswer() throws IOException {
        String receive = between(watch(), "case CommonIdentifiers.P2W_RESPOND_CARD:",
                "case CommonIdentifiers.P2W_NO_MORE_CARDS:");
        String answer = between(watch(), "private void answerCard", "public void onViewCreated");
        assertTrue("watch must save the app from the incoming card",
                receive.contains("js.optString(CommonIdentifiers.REVIEW_SOURCE_APP"));
        assertTrue("watch must send the stored app back with the answer",
                answer.contains("json.put(CommonIdentifiers.REVIEW_SOURCE_APP"));
    }

    @Test
    public void phoneChecksAnswerSourceBeforeProviderWrite() throws IOException {
        String answer = between(phone(), "CommonIdentifiers.W2P_RESPOND_CARD_EASE",
                "CommonIdentifiers.W2P_REQUEST_SETTINGS");
        int check = answer.indexOf("ReviewSource.matches(");
        int write = answer.indexOf("cr.update(");
        assertTrue("an absent or mismatched app must be rejected before the provider write",
                check >= 0 && write > check);
    }
}
