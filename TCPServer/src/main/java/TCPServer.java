import chat.server.config.ConfigException;
import chat.server.config.ServerConfig;
import chat.server.console.ConsoleServerListener;
import chat.server.model.ChatServer;
import chat.server.view.ServerApp;

import java.io.IOException;

/**
 * Entry point: java TCPServer. It is a plain class, not an Application subclass: a main class that
 * extends Application fails with "JavaFX runtime components are missing" when run from a plain JAR.
 * With --console the same server model runs without any window (used to prove the model/view split).
 */
public class TCPServer {
    public static void main(String[] args) {
        ServerConfig config;
        try {
            config = ServerConfig.load();
        } catch (ConfigException e) {
            System.err.println("Configuration error: " + e.getMessage());
            System.exit(1);
            return;
        }
        if (args.length > 0 && args[0].equals("--console")) {
            runWithoutWindow(config);
        } else {
            ServerApp.launchWith(config);
        }
    }

    private static void runWithoutWindow(ServerConfig config) {
        ChatServer server = new ChatServer(config.host(), config.port(), new ConsoleServerListener());
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Cannot start the server on port " + config.port() + ": " + e.getMessage());
            System.exit(1);
        }
    }
}
