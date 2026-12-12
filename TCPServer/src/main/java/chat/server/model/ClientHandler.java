package chat.server.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Serves one connected client on its own virtual thread: join handshake, then chat messages,
 * the USERS request and disconnection, following docs/protocol.md.
 */
public class ClientHandler implements Runnable {
    private final long id;
    private final Socket socket;
    private final ClientRegistry registry;
    private final MessageFormatter formatter;
    private final ServerListener listener;
    private final int handshakeTimeoutMs;
    private final AtomicBoolean left = new AtomicBoolean(false);

    private BufferedReader in;
    private BufferedWriter out;
    private volatile String username;   // null for a read-only client
    private volatile boolean registered;

    public ClientHandler(long id, Socket socket, ClientRegistry registry, MessageFormatter formatter, ServerListener listener) {
        this(id, socket, registry, formatter, listener, 10_000);
    }

    /** The handshake timeout is how long a new connection may stay silent before it must send JOIN. */
    public ClientHandler(long id, Socket socket, ClientRegistry registry, MessageFormatter formatter,
                         ServerListener listener, int handshakeTimeoutMs) {
        this.handshakeTimeoutMs = handshakeTimeoutMs;
        this.id = id;
        this.socket = socket;
        this.registry = registry;
        this.formatter = formatter;
        this.listener = listener;
    }

    public long id() { return id; }

    /** The username of a full user, or null for a read-only client. */
    public String username() { return username; }

    public boolean isReadOnly() { return username == null; }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            socket.setSoTimeout(handshakeTimeoutMs);
            if (handshake()) {
                socket.setSoTimeout(0);
                commandLoop();
            }
        } catch (Protocol.LineTooLongException e) {
            send(Protocol.build(Protocol.ERROR, "Line too long."));
        } catch (SocketTimeoutException e) {
            send(Protocol.build(Protocol.ERROR, "No JOIN received in time."));
        } catch (IOException e) {
            // the client vanished: treated like a disconnection (see leave())
        } finally {
            leave();
        }
    }

    /** First line must be JOIN, with or without a username. */
    private boolean handshake() throws IOException {
        String first = Protocol.readLine(in);
        if (first == null) {
            return false;
        }
        Protocol.Line line = Protocol.parse(first);
        if (!Protocol.JOIN.equals(line.command())) {
            send(Protocol.build(Protocol.ERROR, "Expected JOIN as the first message."));
            return false;
        }
        String name = line.argument().trim();
        if (!name.isEmpty() && !Protocol.isValidUsername(name)) {
            send(Protocol.build(Protocol.ERROR, "Invalid username: use 1 to " + Protocol.MAX_USERNAME_LENGTH
                    + " characters, without commas, colons or control characters."));
            return false;
        }
        username = name.isEmpty() ? null : name;
        registry.add(this);
        registered = true;
        if (isReadOnly()) {
            send(Protocol.READONLY);
            listener.readOnlyClientJoined(id);
        } else {
            send(Protocol.build(Protocol.WELCOME, name));
            listener.userJoined(id, name);
        }
        return true;
    }

    private void commandLoop() throws IOException {
        String raw;
        while ((raw = Protocol.readLine(in)) != null) {
            Protocol.Line line = Protocol.parse(raw);
            switch (line.command()) {
                case Protocol.MSG -> onMessage(line.argument());
                case Protocol.USERS -> onUsers();
                case Protocol.BYE -> {
                    send(Protocol.BYE);
                    return;
                }
                default -> send(Protocol.build(Protocol.ERROR, "Unknown command."));
            }
        }
    }

    private void onMessage(String text) {
        if (isReadOnly()) {
            send(Protocol.build(Protocol.ERROR, "Read-only mode: you cannot send messages."));
            return;
        }
        if (text.isBlank()) {
            return;
        }
        String formatted = formatter.format(username, text, LocalTime.now());
        registry.broadcast(Protocol.build(Protocol.CHAT, formatted));
        listener.messageDistributed(formatted);
    }

    private void onUsers() {
        if (isReadOnly()) {
            send(Protocol.build(Protocol.ERROR, "Read-only mode: the user list is not available."));
            return;
        }
        send(Protocol.build(Protocol.USERS, String.join(",", registry.usernames())));
    }

    /**
     * Writes one line to this client. Synchronized because several threads may send to the same
     * client at once (two broadcasts, or a broadcast and a USERS answer).
     */
    public synchronized void send(String line) {
        if (out == null) {
            return;
        }
        try {
            out.write(line);
            out.write('\n');
            out.flush();
        } catch (IOException e) {
            close();
        }
    }

    /** Removes the client and reports the departure, once, whatever way the connection ended. */
    private void leave() {
        if (left.compareAndSet(false, true) && registered) {
            registry.remove(this);
            if (isReadOnly()) {
                listener.readOnlyClientLeft(id);
            } else {
                listener.userLeft(id, username);
            }
        }
        close();
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
            // already closed
        }
    }
}
