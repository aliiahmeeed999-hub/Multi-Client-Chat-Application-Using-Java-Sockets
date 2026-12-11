import chat.server.config.ConfigException;
import chat.server.config.ServerConfig;
import chat.server.console.ConsoleServerListener;
import chat.server.model.ChatServer;

import java.io.IOException;

/** Entry point: java TCPServer. For now the server runs in the console; the window comes in a later step. */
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
        ChatServer server = new ChatServer(config.host(), config.port(), new ConsoleServerListener());
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Cannot start the server on port " + config.port() + ": " + e.getMessage());
            System.exit(1);
        }
    }
}
