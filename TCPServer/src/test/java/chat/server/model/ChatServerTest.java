package chat.server.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Starts a real ChatServer on a free port and talks to it with plain sockets. No JavaFX involved. */
class ChatServerTest {
    private RecordingListener listener;
    private ChatServer server;

    @BeforeEach
    void startServer() throws Exception {
        listener = new RecordingListener();
        server = new ChatServer("127.0.0.1", 0, listener);
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    private TestClient connect(String joinLine) throws Exception {
        TestClient client = new TestClient(server.port());
        client.send(joinLine);
        return client;
    }

    @Test
    void namedClientIsWelcomedAndReadOnlyClientIsToldSo() throws Exception {
        try (TestClient alice = connect("JOIN alice"); TestClient guest = connect("JOIN")) {
            assertEquals("WELCOME alice", alice.read());
            assertEquals("READONLY", guest.read());
            assertTrue(RecordingListener.await(() -> listener.events.contains("joined:alice")));
            assertTrue(RecordingListener.await(() -> listener.events.contains("joined:read-only")));
        }
    }

    @Test
    void messageReachesEveryoneIncludingTheSenderAndReadOnlyClients() throws Exception {
        try (TestClient alice = connect("JOIN alice"); TestClient bob = connect("JOIN bob"); TestClient guest = connect("JOIN")) {
            alice.read(); bob.read(); guest.read();
            alice.send("MSG hi everyone");
            for (TestClient c : new TestClient[] {alice, bob, guest}) {
                String line = c.read();
                assertTrue(line.matches("CHAT \\[\\d\\d:\\d\\d:\\d\\d\\] alice: hi everyone"), line);
            }
        }
    }

    @Test
    void usersAnswerGoesOnlyToTheRequesterAndExcludesReadOnlyClients() throws Exception {
        try (TestClient alice = connect("JOIN alice"); TestClient bob = connect("JOIN bob"); TestClient guest = connect("JOIN")) {
            alice.read(); bob.read(); guest.read();
            assertTrue(RecordingListener.await(() -> server.registry().size() == 3));
            bob.send("USERS");
            String answer = bob.read();
            assertTrue(answer.equals("USERS alice,bob") || answer.equals("USERS bob,alice"), answer);
            assertNull(alice.read(), "alice must not receive bob's answer");
            assertNull(guest.read(), "the read-only client must not receive it either");
        }
    }

    @Test
    void readOnlyClientCannotSendOrAskForUsers() throws Exception {
        try (TestClient alice = connect("JOIN alice"); TestClient guest = connect("JOIN")) {
            alice.read(); guest.read();
            guest.send("MSG sneaky");
            assertEquals("ERROR Read-only mode: you cannot send messages.", guest.read());
            guest.send("USERS");
            assertEquals("ERROR Read-only mode: the user list is not available.", guest.read());
            assertNull(alice.read(), "nothing may be broadcast");
        }
    }

    @Test
    void protocolWordsInsideChatTextAreJustText() throws Exception {
        try (TestClient alice = connect("JOIN alice")) {
            alice.read();
            alice.send("MSG USERS");
            assertTrue(alice.read().endsWith("alice: USERS"));
        }
    }

    @Test
    void byeIsAcknowledgedAndTheClientIsRemoved() throws Exception {
        try (TestClient alice = connect("JOIN alice"); TestClient bob = connect("JOIN bob")) {
            alice.read(); bob.read();
            bob.send("BYE");
            assertEquals("BYE", bob.read());
            assertTrue(bob.isClosedByServer());
            assertTrue(RecordingListener.await(() -> listener.events.contains("left:bob")));
            assertEquals(1, server.registry().size());
        }
    }

    @Test
    void abruptDisconnectIsTreatedAsALeave() throws Exception {
        TestClient alice = connect("JOIN alice");
        alice.read();
        alice.closeAbruptly();
        assertTrue(RecordingListener.await(() -> listener.events.contains("left:alice")));
        assertTrue(RecordingListener.await(() -> server.registry().size() == 0));
    }

    @Test
    void wrongFirstLineIsRefusedAndTheConnectionClosed() throws Exception {
        try (TestClient c = connect("MSG hello")) {
            assertEquals("ERROR Expected JOIN as the first message.", c.read());
            assertTrue(c.isClosedByServer());
        }
    }

    @Test
    void unknownCommandGetsAnErrorAndTheSessionContinues() throws Exception {
        try (TestClient alice = connect("JOIN alice")) {
            alice.read();
            alice.send("DANCE");
            assertEquals("ERROR Unknown command.", alice.read());
            alice.send("MSG still here");
            assertTrue(alice.read().endsWith("alice: still here"));
        }
    }

    @Test
    void startingASecondServerOnTheSamePortGivesAReadableError() {
        ChatServer second = new ChatServer("127.0.0.1", server.port(), new RecordingListener());
        java.io.IOException e = org.junit.jupiter.api.Assertions.assertThrows(java.io.IOException.class, second::start);
        assertTrue(e.getMessage().contains("already in use"), e.getMessage());
    }

    @Test
    void invalidUsernamesAreRefused() throws Exception {
        for (String bad : new String[] {"a,b", "fake: sender", "x".repeat(21), "tab\tname"}) {
            try (TestClient c = connect("JOIN " + bad)) {
                String reply = c.read();
                assertTrue(reply != null && reply.startsWith("ERROR Invalid username"), bad + " -> " + reply);
                assertTrue(c.isClosedByServer());
            }
        }
        assertEquals(0, server.registry().size());
    }

    @Test
    void aLineLongerThanTheLimitClosesTheConnection() throws Exception {
        try (TestClient alice = connect("JOIN alice")) {
            alice.read();
            alice.send("MSG " + "x".repeat(Protocol.MAX_LINE_LENGTH + 10));
            assertEquals("ERROR Line too long.", alice.read());
            assertTrue(alice.isClosedByServer());
            assertTrue(RecordingListener.await(() -> listener.events.contains("left:alice")));
        }
    }

    @Test
    void windowsLineEndingsAreAccepted() throws Exception {
        try (TestClient alice = connect("JOIN alice")) {
            alice.read();
            alice.send("MSG hello\r");
            assertTrue(alice.read().endsWith("alice: hello"));
        }
    }

    @Test
    void aConnectionThatNeverJoinsIsDropped() throws Exception {
        server.setHandshakeTimeoutMs(300);
        try (TestClient silent = new TestClient(server.port())) {
            assertEquals("ERROR No JOIN received in time.", silent.read());
            assertTrue(silent.isClosedByServer());
        }
    }

    @Test
    void clientsAreServedOnVirtualThreads() throws Exception {
        try (TestClient alice = connect("JOIN alice")) {
            alice.read();
            assertTrue(RecordingListener.await(() -> !listener.handlerThreadsWereVirtual.isEmpty()));
            assertTrue(listener.handlerThreadsWereVirtual.get(0));
        }
    }

    @Test
    void duplicateUsernamesAreBothAccepted() throws Exception {
        // Decision A5: no special handling. This test records the behaviour.
        try (TestClient first = connect("JOIN alice"); TestClient second = connect("JOIN alice")) {
            assertEquals("WELCOME alice", first.read());
            assertEquals("WELCOME alice", second.read());
            assertTrue(RecordingListener.await(() -> server.registry().usernames().size() == 2));
        }
    }
}
