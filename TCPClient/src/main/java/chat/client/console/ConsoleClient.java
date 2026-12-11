package chat.client.console;

import chat.client.model.ChatClient;
import chat.client.model.ClientListener;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * A text-only client built on the same model as the window. It proves that the model does not need
 * JavaFX. Usage: java -cp TCPClient.jar chat.client.console.ConsoleClient host port [username]
 */
public class ConsoleClient implements ClientListener {
    private final CountDownLatch finished = new CountDownLatch(1);

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: ConsoleClient <host> <port> [username]   (no username = read-only)");
            return;
        }
        new ConsoleClient().run(args[0], Integer.parseInt(args[1]), args.length > 2 ? args[2] : "");
    }

    private void run(String host, int port, String username) throws InterruptedException {
        ChatClient client = new ChatClient(host, port, this);
        try {
            client.connect(username);
        } catch (IOException e) {
            System.err.println("Cannot join: " + e.getMessage());
            return;
        }
        System.out.println(client.isReadOnly() ? "Connected in READ-ONLY MODE" : "Connected as " + username);
        client.startListening();
        Thread input = new Thread(() -> {
            try (BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in))) {
                String line;
                while ((line = keyboard.readLine()) != null && client.isConnected()) {
                    client.send(line);
                }
            } catch (IOException ignored) {
                // keyboard closed
            }
        });
        input.setDaemon(true);
        input.start();
        finished.await();
    }

    @Override public void chatMessage(String formattedMessage) { System.out.println(formattedMessage); }
    @Override public void userList(List<String> usernames) { System.out.println("Active users: " + String.join(", ", usernames)); }
    @Override public void serverNotice(String text) { System.out.println("Server: " + text); }
    @Override public void disconnected(String reason) {
        System.out.println(reason);
        finished.countDown();
    }
}
