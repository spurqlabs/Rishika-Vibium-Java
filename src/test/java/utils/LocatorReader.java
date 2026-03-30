package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class LocatorReader {

    private static final Logger logger = LogManager.getLogger(LocatorReader.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final Map<String, JsonNode> cache = new ConcurrentHashMap<>();

    public static String get(String page, String element) {
        JsonNode pageNode = cache.computeIfAbsent(page, p -> {
            String path = "locators/" + p + ".json";
            try (InputStream is = LocatorReader.class.getClassLoader().getResourceAsStream(path)) {
                if (is == null) {
                    throw new RuntimeException("Locator file not found: " + path);
                }
                logger.info("Loaded locators for page: {}", p);
                return mapper.readTree(is);
            } catch (Exception e) {
                throw new RuntimeException("Failed to load " + path + ": " + e.getMessage(), e);
            }
        });

        JsonNode elementNode = pageNode.get(element);
        if (elementNode == null) {
            throw new RuntimeException("Element not found in locators: " + page + "." + element);
        }
        return elementNode.asText();
    }
}
