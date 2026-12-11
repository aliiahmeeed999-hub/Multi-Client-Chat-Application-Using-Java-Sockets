package chat.server.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Server settings (address to bind and port), loaded at runtime from server.properties.
 *
 * Lookup order: a server.properties file in the working directory first, so the settings can be
 * changed without recompiling or rebuilding the JAR; then the default bundled inside the application.
 * This class has no JavaFX dependency.
 */
public record ServerConfig(String host, int port) {

    public static final String FILE_NAME = "server.properties";

    /** Loads the configuration from the external file if present, otherwise from the bundled default. */
    public static ServerConfig load() throws ConfigException {
        Properties properties = new Properties();
        Path external = Path.of(FILE_NAME);
        try {
            if (Files.isRegularFile(external)) {
                try (InputStream in = Files.newInputStream(external)) {
                    properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                }
            } else {
                try (InputStream in = ServerConfig.class.getResourceAsStream("/" + FILE_NAME)) {
                    if (in == null) {
                        throw new ConfigException("Configuration file " + FILE_NAME + " was not found.");
                    }
                    properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                }
            }
        } catch (IOException e) {
            throw new ConfigException("Cannot read " + FILE_NAME + ": " + e.getMessage());
        }
        return from(properties);
    }

    /** Validates the values of an already loaded Properties object. */
    public static ServerConfig from(Properties properties) throws ConfigException {
        String host = properties.getProperty("server.host", "").trim();
        String portText = properties.getProperty("server.port", "").trim();
        if (host.isEmpty()) {
            throw new ConfigException("server.host is missing in " + FILE_NAME + ".");
        }
        if (portText.isEmpty()) {
            throw new ConfigException("server.port is missing in " + FILE_NAME + ".");
        }
        int port;
        try {
            port = Integer.parseInt(portText);
        } catch (NumberFormatException e) {
            throw new ConfigException("server.port must be a number, but it is \"" + portText + "\".");
        }
        if (port < 1 || port > 65535) {
            throw new ConfigException("server.port must be between 1 and 65535, but it is " + port + ".");
        }
        return new ServerConfig(host, port);
    }
}
