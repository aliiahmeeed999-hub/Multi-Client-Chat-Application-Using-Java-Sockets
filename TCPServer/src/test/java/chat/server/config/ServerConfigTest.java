package chat.server.config;

import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerConfigTest {
    private Properties props(String host, String port) {
        Properties p = new Properties();
        if (host != null) p.setProperty("server.host", host);
        if (port != null) p.setProperty("server.port", port);
        return p;
    }

    @Test
    void readsValidValuesAndTrimsThem() throws Exception {
        assertEquals(new ServerConfig("localhost", 4000), ServerConfig.from(props(" localhost ", " 4000 ")));
    }

    @Test
    void rejectsPortOutOfRange() {
        assertTrue(assertThrows(ConfigException.class, () -> ServerConfig.from(props("h", "0"))).getMessage().contains("between 1 and 65535"));
        assertThrows(ConfigException.class, () -> ServerConfig.from(props("h", "65536")));
    }

    @Test
    void rejectsNonNumericOrMissingValues() {
        assertTrue(assertThrows(ConfigException.class, () -> ServerConfig.from(props("h", "abc"))).getMessage().contains("must be a number"));
        assertThrows(ConfigException.class, () -> ServerConfig.from(props("h", null)));
        assertThrows(ConfigException.class, () -> ServerConfig.from(props(null, "3000")));
    }

    @Test
    void bundledDefaultFileIsValid() throws Exception {
        assertEquals(3000, ServerConfig.load().port());
    }
}
