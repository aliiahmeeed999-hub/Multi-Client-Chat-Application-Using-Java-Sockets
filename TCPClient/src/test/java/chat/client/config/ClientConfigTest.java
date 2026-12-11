package chat.client.config;

import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientConfigTest {
    private final ClientConfig defaults = new ClientConfig("localhost", 3000);

    @Test void noArgumentsUsesTheDefaults() throws Exception {
        assertEquals(defaults, ClientConfig.resolve(new String[0], defaults));
    }

    @Test void twoArgumentsOverrideTheDefaults() throws Exception {
        assertEquals(new ClientConfig("10.0.0.7", 4500), ClientConfig.resolve(new String[] {"10.0.0.7", "4500"}, defaults));
    }

    @Test void wrongNumberOfArgumentsShowsUsage() {
        ConfigException e = assertThrows(ConfigException.class, () -> ClientConfig.resolve(new String[] {"localhost"}, defaults));
        assertTrue(e.getMessage().contains("Usage: java TCPClient"));
    }

    @Test void nonNumericOrOutOfRangePortIsRejectedWithUsage() {
        assertTrue(assertThrows(ConfigException.class, () -> ClientConfig.resolve(new String[] {"h", "abc"}, defaults))
                .getMessage().contains("must be a number"));
        assertThrows(ConfigException.class, () -> ClientConfig.resolve(new String[] {"h", "0"}, defaults));
        assertThrows(ConfigException.class, () -> ClientConfig.resolve(new String[] {"h", "65536"}, defaults));
    }

    @Test void readsPropertiesAndRejectsMissingValues() throws Exception {
        Properties p = new Properties();
        p.setProperty("server.host", " example.org ");
        p.setProperty("server.port", "3001");
        assertEquals(new ClientConfig("example.org", 3001), ClientConfig.from(p));
        assertThrows(ConfigException.class, () -> ClientConfig.from(new Properties()));
    }

    @Test void bundledDefaultFileIsValid() throws Exception {
        assertEquals(3000, ClientConfig.load().port());
    }
}
