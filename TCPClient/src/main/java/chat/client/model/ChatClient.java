package chat.client.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The client side of the chat: connection, join handshake, sending, receiving and disconnecting.
 * It has no dependency on JavaFX; whoever uses it (a window or the console) gets events through a
 * {@link ClientListener}.
 *
 * Usage: connect(username) -- blocking, call it off the UI thread; then startListening(); then send(...).
 */
public class ChatClient {
    static final int CONNECT_TIMEOUT_MS = 5000;
    static final int HANDSHAKE_TIMEOUT_MS = 5000;

    private final String host;
    private final int port;
    private final ClientListener listener;
    private final AtomicBoolean connected = new AtomicBoolean(false);
    /** All writes after the handshake go through this single thread: the UI never blocks on the network and lines stay in order. */
    private final ExecutorService writer = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "client-writer");
        thread.setDaemon(true);
        return thread;
    });

    private Socket socket;
    private BufferedReader in;
    private BufferedWriter out;
    private volatile boolean readOnly;

    public ChatClient(String host, int port, ClientListener listener) {
        this.host = host;
        this.port = port;
        this.listener = listener;
    }

    /**
     * Connects and joins. A null or blank username joins in read-only mode.
     * Throws an IOException with a readable message when the server cannot be reached or refuses.
     */
    public void connect(String username) throws IOException {
        socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            socket.setSoTimeout(HANDSHAKE_TIMEOUT_MS);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            writeLine(Protocol.build(Protocol.JOIN, username == null ? "" : username.trim()));
            String reply = in.readLine();
            if (reply == null) {
                throw new IOException("The server closed the connection.");
            }
            Protocol.Line line = Protocol.parse(reply);
            switch (line.command()) {
                case Protocol.WELCOME -> readOnly = false;
                case Protocol.READONLY -> readOnly = true;
                case Protocol.ERROR -> throw new IOException(line.argument());
                default -> throw new IOException("Unexpected reply from the server.");
            }
            socket.setSoTimeout(0);
            connected.set(true);
        } catch (ConnectException e) {
            closeSocket();
            throw new IOException("Cannot reach the server at " + host + ":" + port + ". Is it running?", e);
        } catch (SocketTimeoutException e) {
            closeSocket();
            throw new IOException("The server at " + host + ":" + port + " did not answer in time.", e);
        } catch (UnknownHostException e) {
            closeSocket();
            throw new IOException("Unknown server address: " + host, e);
        } catch (IOException e) {
            closeSocket();
            throw e;
        }
    }

    public boolean isReadOnly() { return readOnly; }

    public boolean isConnected() { return connected.get(); }

    /** Starts the background thread that receives lines from the server and reports them to the listener. */
    public void startListening() {
        Thread receiver = new Thread(this::receiveLoop, "client-receiver");
        receiver.setDaemon(true);
        receiver.start();
    }

    private void receiveLoop() {
        try {
            String raw;
            while ((raw = in.readLine()) != null) {
                Protocol.Line line = Protocol.parse(raw);
                switch (line.command()) {
                    case Protocol.CHAT -> listener.chatMessage(line.argument());
                    case Protocol.USERS -> listener.userList(line.argument().isEmpty()
                            ? List.of() : Arrays.asList(line.argument().split(",")));
                    case Protocol.ERROR -> listener.serverNotice(line.argument());
                    default -> { /* WELCOME, READONLY and BYE need no action once connected */ }
                }
            }
        } catch (IOException e) {
            // the socket was closed locally or the connection broke: handled below
        }
        connectionEnded("Connection to the server was lost.");
    }

    /** Sends what the user typed: a message, the allUsers command, or a disconnect command. */
    public void send(String input) {
        CommandParser.Command command = CommandParser.parse(input);
        switch (command.kind()) {
            case EMPTY -> { }
            case DISCONNECT -> disconnect();
            case ALL_USERS -> {
                if (readOnly) {
                    listener.serverNotice("Read-only mode: the user list is not available.");
                } else {
                    sendLine(Protocol.USERS);
                }
            }
            case MESSAGE -> {
                if (readOnly) {
                    listener.serverNotice("Read-only mode: you cannot send messages.");
                } else if (command.text().length() > Protocol.MAX_MESSAGE_LENGTH) {
                    listener.serverNotice("Message too long (maximum " + Protocol.MAX_MESSAGE_LENGTH + " characters).");
                } else {
                    // a protocol message is one line, so line breaks typed in a text area become spaces
                    sendLine(Protocol.build(Protocol.MSG, command.text().replaceAll("\\R+", " ")));
                }
            }
        }
    }

    /** Tells the server and closes the connection. Safe to call more than once. */
    public void disconnect() {
        if (!connected.compareAndSet(true, false)) {
            return;
        }
        // BYE goes through the writer so it cannot overtake messages typed just before it
        Future<?> goodbye = writer.submit(() -> {
            try {
                writeLine(Protocol.BYE);
            } catch (IOException ignored) {
                // the server is already gone: closing is all that is left to do
            }
        });
        try {
            goodbye.get(1, TimeUnit.SECONDS);
        } catch (Exception ignored) {
            // the server is not answering: close anyway
        }
        closeSocket();
        listener.disconnected("You left the chat.");
    }

    private void sendLine(String line) {
        try {
            writer.execute(() -> {
                try {
                    writeLine(line);
                } catch (IOException e) {
                    connectionEnded("Connection to the server was lost.");
                }
            });
        } catch (RejectedExecutionException ignored) {
            // already disconnected
        }
    }

    private synchronized void writeLine(String line) throws IOException {
        out.write(line);
        out.write('\n');
        out.flush();
    }

    /** Reports the end of the connection once, only if the user did not already disconnect. */
    private void connectionEnded(String reason) {
        if (connected.compareAndSet(true, false)) {
            closeSocket();
            listener.disconnected(reason);
        }
    }

    private void closeSocket() {
        writer.shutdown();
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignored) {
            // already closed
        }
    }
}
