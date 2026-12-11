package chat.server.model;

/**
 * Events reported by the server model. The model knows nothing about who listens:
 * the JavaFX window and the console both implement this interface.
 * Methods are called from server threads, so a graphical listener must switch to its own UI thread.
 */
public interface ServerListener {
    void serverStarted(String host, int port);
    void waitingForClient();
    void userJoined(long id, String username);
    void readOnlyClientJoined(long id);
    void userLeft(long id, String username);
    void readOnlyClientLeft(long id);
    /** A chat message was distributed to all clients; the text is the formatted line. */
    void messageDistributed(String formattedMessage);
    void error(String message);
    void serverStopped();

    /** Temporary: reports every raw line received (used while the messaging is not implemented yet). */
    default void lineReceived(long id, String line) { }
}
