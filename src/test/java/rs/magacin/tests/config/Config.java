package rs.magacin.tests.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Cita podesavanja iz config.properties.
 * System property (-Dkljuc=vrednost) ima prednost, pa CI moze da promeni npr. baseUrl.
 */
public final class Config {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new IllegalStateException("Nema config.properties u src/test/resources");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Ne mogu da procitam config.properties", e);
        }
    }

    private Config() {
    }

    public static String get(String key) {
        String value = System.getProperty(key, PROPS.getProperty(key));
        if (value == null) {
            throw new IllegalStateException("Nedostaje podesavanje: " + key);
        }
        return value.trim();
    }

    /** Osnovni URL bez kose crte na kraju, npr. http://localhost/magacin */
    public static String baseUrl() {
        String url = get("baseUrl");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless"));
    }
}
