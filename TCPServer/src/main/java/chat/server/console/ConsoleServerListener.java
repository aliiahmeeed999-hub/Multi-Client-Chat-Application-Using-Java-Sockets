package chat.server.console;

import chat.server.model.ServerListener;
import chat.server.model.ServerMessages;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Prints the server events to the console. It proves that the model runs without any user interface. */
public class ConsoleServerListener implements ServerListener {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private void print(String text) {
        System.out.println("[" + LocalTime.now().format(TIME) + "] " + text);
    }

    @Override public void serverStarted(String host, int port) { print(ServerMessages.started(host, port)); }
    @Override public void waitingForClient() { print(ServerMessages.waiting()); }
    @Override public void userJoined(long id, String username) { print(ServerMessages.welcome(username)); }
    @Override public void readOnlyClientJoined(long id) { print(ServerMessages.readOnlyJoined()); }
    @Override public void userLeft(long id, String username) { print(ServerMessages.left(username)); }
    @Override public void readOnlyClientLeft(long id) { print(ServerMessages.readOnlyLeft()); }
    @Override public void messageDistributed(String formattedMessage) { print(formattedMessage); }
    @Override public void error(String message) { print("ERROR: " + message); }
    @Override public void serverStopped() { print(ServerMessages.stopped()); }
    @Override public void lineReceived(long id, String line) { print("client #" + id + " sent: " + line); }
}
