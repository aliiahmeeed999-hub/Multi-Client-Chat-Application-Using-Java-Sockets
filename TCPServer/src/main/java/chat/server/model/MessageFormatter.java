package chat.server.model;

import java.time.LocalTime;

/** Builds the text shown to every client for a chat message: time, sender username and text (S2). */
public class MessageFormatter {
    public String format(String sender, String text, LocalTime time) {
        return "[" + Protocol.TIME.format(time) + "] " + sender + ": " + text;
    }
}
