package chat.server.model;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The clients that are connected right now. Thread-safe: joins, leaves and broadcasts happen on
 * different virtual threads at the same time. A copy-on-write list is used because the list is read
 * (every broadcast) far more often than it changes (a join or a leave), and iterating over it never
 * fails or blocks while another thread adds or removes a client.
 */
public class ClientRegistry {
    private final CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();

    public void add(ClientHandler client) { clients.add(client); }

    public void remove(ClientHandler client) { clients.remove(client); }

    public int size() { return clients.size(); }

    /** Snapshot of every connected client, read-only ones included. */
    public List<ClientHandler> all() { return List.copyOf(clients); }

    /** Names of the full users, in join order. Read-only clients have no name and are not listed. */
    public List<String> usernames() {
        return clients.stream().filter(c -> !c.isReadOnly()).map(ClientHandler::username).toList();
    }

    /** Sends one protocol line to every connected client, read-only ones included. */
    public void broadcast(String line) {
        for (ClientHandler client : clients) {
            client.send(line);
        }
    }

    public void closeAll() {
        for (ClientHandler client : clients) {
            client.close();
        }
    }
}
