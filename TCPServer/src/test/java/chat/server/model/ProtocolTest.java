package chat.server.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProtocolTest {
    @Test
    void splitsOnTheFirstSpaceOnly() {
        Protocol.Line line = Protocol.parse("MSG hello big world");
        assertEquals("MSG", line.command());
        assertEquals("hello big world", line.argument());
    }

    @Test
    void commandWithoutArgumentHasEmptyArgument() {
        Protocol.Line line = Protocol.parse("USERS");
        assertEquals("USERS", line.command());
        assertEquals("", line.argument());
    }

    @Test
    void buildOmitsTheSpaceWhenThereIsNoArgument() {
        assertEquals("READONLY", Protocol.build("READONLY", ""));
        assertEquals("WELCOME alice", Protocol.build("WELCOME", "alice"));
    }
}
