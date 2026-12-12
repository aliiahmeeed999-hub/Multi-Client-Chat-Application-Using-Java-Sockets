package chat.server.model;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The chat server. It accepts TCP connections on one thread and serves each client on its own
 * virtual thread, so thousands of idle clients cost very little. It reports what happens through a
 * {@link ServerListener} and has no dependency on JavaFX.
 */
public class ChatServer {
    private final String host;
    private final int requestedPort;
    private final ServerListener listener;
    private final ClientRegistry registry = new ClientRegistry();
    private final MessageFormatter formatter = new MessageFormatter();
    private final AtomicLong nextId = new AtomicLong(1);

    private ServerSocket serverSocket;
    private ExecutorService clientExecutor;
    private Thread acceptThread;
    private volatile boolean running;
    private int handshakeTimeoutMs = 10_000;

    public ChatServer(String host, int port, ServerListener listener) {
        this.host = host;
        this.requestedPort = port;
        this.listener = listener;
    }

    /** For tests: how long a new connection may stay silent before sending JOIN. */
    void setHandshakeTimeoutMs(int milliseconds) { this.handshakeTimeoutMs = milliseconds; }

    /** Binds the port and starts accepting clients. Throws if the port cannot be used. */
    public synchronized void start() throws IOException {
        if (running) {
            return;
        }
        serverSocket = new ServerSocket();
        try {
            serverSocket.bind(new InetSocketAddress(host, requestedPort));
        } catch (IOException e) {
            serverSocket.close();
            String reason = e.getMessage() == null ? "" : e.getMessage();
            if (reason.toLowerCase().contains("in use")) {
                throw new IOException("Port " + requestedPort + " is already in use. Is another server already running?", e);
            }
            throw new IOException("Cannot listen on " + host + ":" + requestedPort + ": " + reason, e);
        }
        clientExecutor = Executors.newVirtualThreadPerTaskExecutor();
        running = true;
        listener.serverStarted(host, serverSocket.getLocalPort());
        acceptThread = new Thread(this::acceptLoop, "accept-loop");
        acceptThread.start();
    }

    /** The port actually in use (useful when 0 was requested). */
    public int port() { return serverSocket.getLocalPort(); }

    public ClientRegistry registry() { return registry; }

    private void acceptLoop() {
        listener.waitingForClient();
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                clientExecutor.submit(new ClientHandler(nextId.getAndIncrement(), socket, registry, formatter, listener, handshakeTimeoutMs));
            } catch (IOException e) {
                if (running) {
                    listener.error("Accepting connections failed: " + e.getMessage());
                }
            }
        }
    }

    /** Stops accepting, disconnects every client and ends their threads. */
    public synchronized void stop() {
        if (!running) {
            return;
        }
        running = false;
        try {
            serverSocket.close();
        } catch (IOException ignored) {
            // closing anyway
        }
        registry.closeAll();
        clientExecutor.shutdown();
        listener.serverStopped();
    }
}
