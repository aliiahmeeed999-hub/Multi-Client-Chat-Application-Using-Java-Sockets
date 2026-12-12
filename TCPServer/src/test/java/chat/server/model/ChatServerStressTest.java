package chat.server.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 50 clients, each sending 20 messages at the same time; every client must receive all 1000 messages in order per sender. */
class ChatServerStressTest {
    private static final int CLIENTS = 50;
    private static final int MESSAGES_EACH = 20;

    @Test
    void fiftyClientsTwentyMessagesEachAllArriveInOrder() throws Exception {
        RecordingListener listener = new RecordingListener();
        ChatServer server = new ChatServer("127.0.0.1", 0, listener);
        server.start();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Map<String, List<Integer>>>> results = new ArrayList<>();
            for (int c = 0; c < CLIENTS; c++) {
                String name = "user" + c;
                results.add(pool.submit(() -> runClient(server.port(), name)));
            }
            for (Future<Map<String, List<Integer>>> result : results) {
                Map<String, List<Integer>> bySender = result.get(60, TimeUnit.SECONDS);
                assertEquals(CLIENTS, bySender.size(), "every sender must be heard");
                for (Map.Entry<String, List<Integer>> e : bySender.entrySet()) {
                    List<Integer> expected = new ArrayList<>();
                    for (int i = 0; i < MESSAGES_EACH; i++) expected.add(i);
                    assertEquals(expected, e.getValue(), "messages of " + e.getKey() + " must arrive complete and in order");
                }
            }
        } finally {
            server.stop();
        }
        assertTrue(listener.events.stream().noneMatch(e -> e.startsWith("error:")), "the server reported errors: " + listener.events);
    }

    /** Joins, waits until all clients are in, sends its messages, then collects all 1000 chat lines. */
    private Map<String, List<Integer>> runClient(int port, String name) throws Exception {
        try (TestClient client = new TestClient(port)) {
            client.send("JOIN " + name);
            client.read();   // WELCOME
            Thread.sleep(1500);   // let everyone join, so everybody receives every message
            for (int i = 0; i < MESSAGES_EACH; i++) {
                client.send("MSG " + i);
            }
            Map<String, List<Integer>> bySender = new HashMap<>();
            for (int received = 0; received < CLIENTS * MESSAGES_EACH; received++) {
                String line = client.read();
                if (line == null) {
                    throw new AssertionError(name + " received only " + received + " of " + CLIENTS * MESSAGES_EACH + " messages");
                }
                // "CHAT [hh:mm:ss] sender: number"
                String body = line.substring(line.indexOf("] ") + 2);
                int colon = body.indexOf(": ");
                bySender.computeIfAbsent(body.substring(0, colon), k -> new ArrayList<>()).add(Integer.parseInt(body.substring(colon + 2)));
            }
            return bySender;
        }
    }
}
