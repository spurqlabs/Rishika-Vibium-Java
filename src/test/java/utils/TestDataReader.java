package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;

/**
 * Reads values from src/test/resources/test-data/testData.json.
 * Usage: TestDataReader.get("loginData", "validCredentials", "username")
 */
public class TestDataReader {

    private static final Logger logger = LogManager.getLogger(TestDataReader.class);
    private static JsonNode testData;

    static {
        try {
            InputStream is = TestDataReader.class
                    .getClassLoader()
                    .getResourceAsStream("test-data/testData.json");

            if (is == null) {
                throw new RuntimeException("test-data/testData.json not found on classpath");
            }

            testData = new ObjectMapper().readTree(is);
            logger.info("Test data loaded successfully");

        } catch (Exception e) {
            throw new RuntimeException("Failed to load testData.json: " + e.getMessage(), e);
        }
    }

    public static String get(String... keys) {
        JsonNode node = testData;
        for (String key : keys) {
            node = node.get(key);
            if (node == null) {
                throw new RuntimeException("Key path not found in testData: " + String.join(".", keys));
            }
        }
        return node.asText();
    }
}
