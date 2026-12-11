package chat.server.model;

import org.junit.jupiter.api.Test;

import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientRegistryTest {
    private ClientHandler handler(long id) {
        return new ClientHandler(id, new Socket(), null, new MessageFormatter(), new RecordingListener());
    }

    @Test
    void addAndRemoveKeepTheCount() {
        ClientRegistry registry = new ClientRegistry();
        ClientHandler a = handler(1);
        registry.add(a);
        registry.add(handler(2));
        assertEquals(2, registry.size());
        registry.remove(a);
        assertEquals(1, registry.size());
    }

    @Test
    void readOnlyClientsAreNotInTheUsernameList() {
        ClientRegistry registry = new ClientRegistry();
        registry.add(handler(1));
        assertEquals(1, registry.size());
        assertTrue(registry.usernames().isEmpty());
    }

    @Test
    void hundredVirtualThreadsAddingAndRemovingAtOnceLeaveItConsistent() throws Exception {
        ClientRegistry registry = new ClientRegistry();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> tasks = new ArrayList<>();
            for (int i = 0; i < 100; i++) {
                long id = i;
                tasks.add(pool.submit(() -> {
                    ClientHandler h = handler(id);
                    registry.add(h);
                    registry.all();          // concurrent read while others change the list
                    registry.remove(h);
                }));
            }
            for (Future<?> f : tasks) {
                f.get();
            }
        }
        assertEquals(0, registry.size());
    }
}
