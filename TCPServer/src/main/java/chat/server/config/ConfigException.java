package chat.server.config;

/** Thrown when the server configuration is missing or invalid. The message is meant to be shown to the user. */
public class ConfigException extends Exception {
    public ConfigException(String message) {
        super(message);
    }
}
