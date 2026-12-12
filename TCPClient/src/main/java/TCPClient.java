import chat.client.config.ClientConfig;
import chat.client.config.ConfigException;
import chat.client.view.ClientApp;

/**
 * Entry point: java TCPClient [ServerIPAddress PortNumber].
 * A plain class, not an Application subclass, so the JAR also starts outside an IDE.
 */
public class TCPClient {
    public static void main(String[] args) {
        ClientConfig config;
        try {
            config = ClientConfig.resolve(args);
        } catch (ConfigException e) {
            System.err.println(e.getMessage());
            System.exit(1);
            return;
        }
        ClientApp.launchWith(config);
    }
}
