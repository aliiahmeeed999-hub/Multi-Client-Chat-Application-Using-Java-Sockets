package chat.client.config;

/** Thrown when the client settings or command-line arguments are invalid. The message is meant to be shown to the user. */
public class ConfigException extends Exception {
    public ConfigException(String message) {
        super(message);
    }
}
