package chat.server.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Serves one connected client on its own virtual thread. */
public class ClientHandler implements Runnable {
    private final long id;
    private final Socket socket;
    private final ClientRegistry registry;
    private final ServerListener listener;

    public ClientHandler(long id, Socket socket, ClientRegistry registry, ServerListener listener) {
        this.id = id;
        this.socket = socket;
        this.registry = registry;
        this.listener = listener;
    }

    public long id() { return id; }

    /** Full users have a name; read-only clients do not (the join handshake is added in the next step). */
    public String username() { return null; }

    public boolean isReadOnly() { return username() == null; }

    @Override
    public void run() {
        System.out.println("[debug] handler thread virtual=" + Thread.currentThread().isVirtual());
        registry.add(this);
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                listener.lineReceived(id, line);
            }
        } catch (IOException e) {
            // the connection ended abruptly: nothing more to read
        } finally {
            registry.remove(this);
            close();
        }
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
            // already closed
        }
    }
}
