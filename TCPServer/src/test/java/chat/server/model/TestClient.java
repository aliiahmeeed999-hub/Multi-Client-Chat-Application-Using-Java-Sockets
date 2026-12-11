package chat.server.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/** A bare TCP client for tests: speaks the line protocol by hand, with no application code involved. */
class TestClient implements AutoCloseable {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    TestClient(int port) throws IOException {
        socket = new Socket("127.0.0.1", port);
        socket.setSoTimeout(2000);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    void send(String line) { out.println(line); }

    /** Next line from the server, or null if nothing arrives within the timeout or the connection is closed. */
    String read() {
        try {
            return in.readLine();
        } catch (SocketTimeoutException e) {
            return null;
        } catch (IOException e) {
            return null;
        }
    }

    /** True when the server closed the connection. */
    boolean isClosedByServer() {
        try {
            return in.readLine() == null;
        } catch (IOException e) {
            return false;
        }
    }

    void closeAbruptly() throws IOException { socket.close(); }

    @Override public void close() throws IOException { socket.close(); }
}
