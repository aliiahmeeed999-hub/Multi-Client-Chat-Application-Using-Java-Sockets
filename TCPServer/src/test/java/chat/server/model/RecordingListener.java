package chat.server.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** Records the events of a ChatServer so tests can check them. */
class RecordingListener implements ServerListener {
    final List<String> events = Collections.synchronizedList(new ArrayList<>());
    final List<Boolean> handlerThreadsWereVirtual = Collections.synchronizedList(new ArrayList<>());

    @Override public void serverStarted(String host, int port) { events.add("started"); }
    @Override public void waitingForClient() { }
    @Override public void userJoined(long id, String username) {
        events.add("joined:" + username);
        handlerThreadsWereVirtual.add(Thread.currentThread().isVirtual());
    }
    @Override public void readOnlyClientJoined(long id) { events.add("joined:read-only"); }
    @Override public void userLeft(long id, String username) { events.add("left:" + username); }
    @Override public void readOnlyClientLeft(long id) { events.add("left:read-only"); }
    @Override public void messageDistributed(String formattedMessage) { events.add("message"); }
    @Override public void error(String message) { events.add("error:" + message); }
    @Override public void serverStopped() { events.add("stopped"); }

    /** Waits up to two seconds for a condition (events arrive from other threads). */
    static boolean await(Supplier<Boolean> condition) {
        long end = System.currentTimeMillis() + 2000;
        while (System.currentTimeMillis() < end) {
            if (condition.get()) {
                return true;
            }
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                return false;
            }
        }
        return condition.get();
    }
}
