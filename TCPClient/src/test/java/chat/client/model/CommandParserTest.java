package chat.client.model;

import chat.client.model.CommandParser.Kind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommandParserTest {
    private Kind kind(String input) { return CommandParser.parse(input).kind(); }

    @Test void allUsersInAnyCase() {
        assertEquals(Kind.ALL_USERS, kind("allUsers"));
        assertEquals(Kind.ALL_USERS, kind("ALLUSERS"));
        assertEquals(Kind.ALL_USERS, kind("  allusers  "));
    }

    @Test void endAndByeDisconnectInAnyCase() {
        assertEquals(Kind.DISCONNECT, kind("end"));
        assertEquals(Kind.DISCONNECT, kind("bye"));
        assertEquals(Kind.DISCONNECT, kind("  BYE "));
        assertEquals(Kind.DISCONNECT, kind("End"));
    }

    @Test void commandWordInsideALongerTextIsAnOrdinaryMessage() {
        assertEquals(Kind.MESSAGE, kind("bye for now"));
        assertEquals(Kind.MESSAGE, kind("the end"));
        assertEquals(Kind.MESSAGE, kind("allUsers please"));
    }

    @Test void emptyOrBlankInputIsIgnored() {
        assertEquals(Kind.EMPTY, kind(""));
        assertEquals(Kind.EMPTY, kind("   \n "));
        assertEquals(Kind.EMPTY, kind(null));
    }

    @Test void messageTextIsTrimmed() {
        assertEquals("hello", CommandParser.parse("  hello  ").text());
    }
}
