package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;


public class ConfigReader {

    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static JsonNode config;

    static {
        try {
            InputStream is = ConfigReader.class
                    .getClassLoader()
                    .getResourceAsStream("config/config.json");

            if (is == null) {
                throw new RuntimeException("config/config.json not found on classpath");
            }

            config = new ObjectMapper().readTree(is);
            logger.info("Configuration loaded successfully");

        } catch (Exception e) {
            throw new RuntimeException("Failed to load config.json: " + e.getMessage(), e);
        }
    }

    public static String get(String key) {
        JsonNode node = config.get(key);
        if (node == null) {
            throw new RuntimeException("Config key not found: " + key);
        }
        return node.asText();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
