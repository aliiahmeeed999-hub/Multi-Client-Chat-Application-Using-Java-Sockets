import chat.client.config.ClientConfig;
import chat.client.config.ConfigException;

/** Entry point: java TCPClient [ServerIPAddress PortNumber]. For now it only prints the resolved server. */
public class TCPClient {
    public static void main(String[] args) {
        try {
            ClientConfig config = ClientConfig.resolve(args);
            System.out.println("Server: " + config.host() + ":" + config.port());
        } catch (ConfigException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
