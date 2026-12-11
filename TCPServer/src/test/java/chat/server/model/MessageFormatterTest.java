package chat.server.model;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MessageFormatterTest {
    private final MessageFormatter formatter = new MessageFormatter();

    @Test
    void containsTimeUsernameAndText() {
        assertEquals("[14:02:11] alice: hi everyone", formatter.format("alice", "hi everyone", LocalTime.of(14, 2, 11)));
    }

    @Test
    void padsSingleDigitTimeParts() {
        assertEquals("[09:05:03] bob: x", formatter.format("bob", "x", LocalTime.of(9, 5, 3)));
    }

    @Test
    void keepsTextExactlyAsSent() {
        assertEquals("[00:00:00] eve: MSG USERS  é😀", formatter.format("eve", "MSG USERS  é😀", LocalTime.MIDNIGHT));
    }
}
