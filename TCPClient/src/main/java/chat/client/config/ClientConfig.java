package chat.client.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Where the client connects. Defaults come from client.properties (a file in the working directory
 * first, then the bundled default); the command-line arguments &lt;ServerIPAddress&gt; &lt;PortNumber&gt;,
 * when given, override them. No JavaFX dependency.
 */
public record ClientConfig(String host, int port) {

    public static final String FILE_NAME = "client.properties";
    public static final String USAGE = "Usage: java TCPClient <ServerIPAddress> <PortNumber>   (example: java TCPClient localhost 3000)";

    /** Loads client.properties and applies the command-line arguments on top of it. */
    public static ClientConfig resolve(String[] args) throws ConfigException {
        return resolve(args, load());
    }

    /** Applies the command-line arguments on top of the given defaults. */
    public static ClientConfig resolve(String[] args, ClientConfig defaults) throws ConfigException {
        if (args.length == 0) {
            return defaults;
        }
        if (args.length != 2) {
            throw new ConfigException("Expected 2 arguments but got " + args.length + ".\n" + USAGE);
        }
        String host = args[0].trim();
        if (host.isEmpty()) {
            throw new ConfigException("The server address is empty.\n" + USAGE);
        }
        int port;
        try {
            port = parsePort(args[1].trim());
        } catch (ConfigException e) {
            throw new ConfigException(e.getMessage() + "\n" + USAGE);
        }
        return new ClientConfig(host, port);
    }

    public static ClientConfig load() throws ConfigException {
        Properties properties = new Properties();
        Path external = findExternalFile();
        try {
            if (external != null) {
                try (InputStream in = Files.newInputStream(external)) {
                    properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                }
            } else {
                try (InputStream in = ClientConfig.class.getResourceAsStream("/" + FILE_NAME)) {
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
            Path location = Path.of(ClientConfig.class.getProtectionDomain().getCodeSource().getLocation().toURI());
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

    public static ClientConfig from(Properties properties) throws ConfigException {
        String host = properties.getProperty("server.host", "").trim();
        String portText = properties.getProperty("server.port", "").trim();
        if (host.isEmpty()) {
            throw new ConfigException("server.host is missing in " + FILE_NAME + ".");
        }
        return new ClientConfig(host, parsePort(portText));
    }

    private static int parsePort(String text) throws ConfigException {
        if (text.isEmpty()) {
            throw new ConfigException("The port number is missing.");
        }
        int port;
        try {
            port = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ConfigException("The port must be a number, but it is \"" + text + "\".");
        }
        if (port < 1 || port > 65535) {
            throw new ConfigException("The port must be between 1 and 65535, but it is " + port + ".");
        }
        return port;
    }
}
