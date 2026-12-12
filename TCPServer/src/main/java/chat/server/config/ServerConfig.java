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
 * Lookup order: server.properties in the working directory, then next to the JAR, so the settings can be
 * changed without recompiling or rebuilding; finally the default bundled inside the application.
 * This class has no JavaFX dependency.
 */
public record ServerConfig(String host, int port) {

    public static final String FILE_NAME = "server.properties";

    /** Loads the configuration from the external file if present, otherwise from the bundled default. */
    public static ServerConfig load() throws ConfigException {
        Properties properties = new Properties();
        Path external = findExternalFile();
        try {
            if (external != null) {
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

    /**
     * The external settings file, if there is one: first in the working directory, then in the folder
     * that holds the JAR, so double-clicking or starting the JAR from another folder still finds it.
     */
    private static Path findExternalFile() {
        Path inWorkingDirectory = Path.of(FILE_NAME);
        if (Files.isRegularFile(inWorkingDirectory)) {
            return inWorkingDirectory;
        }
        try {
            Path location = Path.of(ServerConfig.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(location)) {      // running from a JAR, not from a classes folder
                Path besideJar = location.resolveSibling(FILE_NAME);
                if (Files.isRegularFile(besideJar)) {
                    return besideJar;
                }
            }
        } catch (Exception e) {
            // location unknown: fall back to the bundled default
        }
        return null;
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
