package chat.client.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests the client model against a tiny fake server written with plain sockets. No JavaFX involved. */
class ChatClientTest {
    /** The fake server: accepts one connection, answers the JOIN with a scripted reply, then lets tests drive it. */
    private static class FakeServer implements AutoCloseable {
        final ServerSocket socket;
        final BlockingQueue<String> received = new LinkedBlockingQueue<>();
        volatile PrintWriter toClient;
        volatile Socket client;
        final String joinReply;

        FakeServer(String joinReply) throws IOException {
            this.joinReply = joinReply;
            socket = new ServerSocket(0, 1, java.net.InetAddress.getLoopbackAddress());
            Thread t = new Thread(this::serve);
            t.setDaemon(true);
            t.start();
        }

        int port() { return socket.getLocalPort(); }

        private void serve() {
            try {
                client = socket.accept();
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                toClient = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8);
                String line;
                boolean first = true;
                while ((line = in.readLine()) != null) {
                    received.add(line);
                    if (first) {
                        first = false;
                        if (joinReply != null) toClient.println(joinReply);
                    }
                }
            } catch (IOException ignored) {
                // closed by the test
            }
        }

        String nextReceived() throws InterruptedException { return received.poll(2, TimeUnit.SECONDS); }

        void dropConnection() throws IOException { client.close(); }

        @Override public void close() throws IOException { socket.close(); if (client != null) client.close(); }
    }

    private static class Recorder implements ClientListener {
        final BlockingQueue<String> events = new LinkedBlockingQueue<>();
        final List<String> disconnects = Collections.synchronizedList(new ArrayList<>());
        @Override public void chatMessage(String m) { events.add("chat:" + m); }
        @Override public void userList(List<String> u) { events.add("users:" + u); }
        @Override public void serverNotice(String t) { events.add("notice:" + t); }
        @Override public void disconnected(String r) { disconnects.add(r); events.add("disconnected:" + r); }
        String next() throws InterruptedException { return events.poll(2, TimeUnit.SECONDS); }
    }

    private FakeServer server;
    private Recorder listener;
    private ChatClient client;

    @BeforeEach void setUp() { listener = new Recorder(); }

    @AfterEach void tearDown() throws IOException {
        if (client != null) client.disconnect();
        if (server != null) server.close();
    }

    private void joinAs(String username, String reply) throws Exception {
        server = new FakeServer(reply);
        client = new ChatClient("127.0.0.1", server.port(), listener);
        client.connect(username);
        client.startListening();
    }

    @Test void joinSendsTheUsernameAndFullUserIsNotReadOnly() throws Exception {
        joinAs("alice", "WELCOME alice");
        assertEquals("JOIN alice", server.nextReceived());
        assertFalse(client.isReadOnly());
        assertTrue(client.isConnected());
    }

    @Test void blankUsernameJoinsReadOnly() throws Exception {
        joinAs("  ", "READONLY");
        assertEquals("JOIN", server.nextReceived());
        assertTrue(client.isReadOnly());
    }

    @Test void sendWritesAMsgLineAndLineBreaksBecomeSpaces() throws Exception {
        joinAs("alice", "WELCOME alice");
        server.nextReceived();
        client.send("hello\nworld");
        assertEquals("MSG hello world", server.nextReceived());
    }

    @Test void allUsersAndByeAreMappedToProtocolCommands() throws Exception {
        joinAs("alice", "WELCOME alice");
        server.nextReceived();
        client.send("allUsers");
        assertEquals("USERS", server.nextReceived());
        client.send("bye");
        assertEquals("BYE", server.nextReceived());
        assertEquals("disconnected:You left the chat.", listener.next());
        assertFalse(client.isConnected());
    }

    @Test void incomingLinesBecomeListenerEvents() throws Exception {
        joinAs("alice", "WELCOME alice");
        server.nextReceived();
        server.toClient.println("CHAT [10:00:00] bob: hi");
        server.toClient.println("USERS alice,bob");
        server.toClient.println("USERS");
        server.toClient.println("ERROR nope");
        assertEquals("chat:[10:00:00] bob: hi", listener.next());
        assertEquals("users:[alice, bob]", listener.next());
        assertEquals("users:[]", listener.next());
        assertEquals("notice:nope", listener.next());
    }

    @Test void readOnlyClientNeverSendsMessagesOrUserRequests() throws Exception {
        joinAs("", "READONLY");
        server.nextReceived();
        client.send("hello");
        client.send("allUsers");
        assertEquals("notice:Read-only mode: you cannot send messages.", listener.next());
        assertEquals("notice:Read-only mode: the user list is not available.", listener.next());
        assertNull(server.received.poll(300, TimeUnit.MILLISECONDS), "nothing may reach the server");
    }

    @Test void messageLongerThanTheLimitIsNotSent() throws Exception {
        joinAs("alice", "WELCOME alice");
        server.nextReceived();
        client.send("x".repeat(Protocol.MAX_MESSAGE_LENGTH + 1));
        assertEquals("notice:Message too long (maximum 1000 characters).", listener.next());
        client.send("x".repeat(Protocol.MAX_MESSAGE_LENGTH));
        assertEquals("MSG " + "x".repeat(Protocol.MAX_MESSAGE_LENGTH), server.nextReceived());
    }

    @Test void messagesTypedBeforeByeAreSentBeforeIt() throws Exception {
        joinAs("alice", "WELCOME alice");
        server.nextReceived();
        for (int i = 0; i < 20; i++) client.send("m" + i);
        client.send("bye");
        for (int i = 0; i < 20; i++) assertEquals("MSG m" + i, server.nextReceived());
        assertEquals("BYE", server.nextReceived());
    }

    @Test void lostConnectionIsReportedOnce() throws Exception {
        joinAs("alice", "WELCOME alice");
        server.nextReceived();
        server.dropConnection();
        assertEquals("disconnected:Connection to the server was lost.", listener.next());
        client.disconnect();   // must not report a second time
        Thread.sleep(200);
        assertEquals(1, listener.disconnects.size());
    }

    @Test void errorReplyToJoinFailsTheConnection() throws Exception {
        server = new FakeServer("ERROR Expected JOIN as the first message.");
        client = new ChatClient("127.0.0.1", server.port(), listener);
        IOException e = assertThrows(IOException.class, () -> client.connect("alice"));
        assertEquals("Expected JOIN as the first message.", e.getMessage());
        assertFalse(client.isConnected());
    }

    @Test void unreachableServerFailsWithAnIOException() throws Exception {
        int freePort;
        try (ServerSocket s = new ServerSocket(0)) { freePort = s.getLocalPort(); }
        client = new ChatClient("127.0.0.1", freePort, listener);
        IOException e = assertThrows(IOException.class, () -> client.connect("alice"));
        assertTrue(e.getMessage().startsWith("Cannot reach the server at 127.0.0.1:" + freePort), e.getMessage());
    }
}
