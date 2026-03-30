package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;

/**
 * Holds per-scenario state and loads test data from the file matching the feature name.
 *
 * Naming convention: feature file "login.feature" → test data "test-data/login.json"
 *
 * Shared across all step definition classes in a scenario via PicoContainer DI.
 * Must be initialised in Hooks.beforeScenario() before any step accesses it.
 */
public class ScenarioContext {

    private static final Logger logger = LogManager.getLogger(ScenarioContext.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    private JsonNode testData;
    private String featureName;

    public void init(Scenario scenario) {
        String uri = scenario.getUri().toString();
        featureName = uri.substring(uri.lastIndexOf('/') + 1, uri.lastIndexOf('.'));

        String path = "test-data/" + featureName + ".json";
        try (InputStream is = ScenarioContext.class.getClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                throw new RuntimeException("Test data file not found: " + path);
            }
            testData = mapper.readTree(is);
            logger.info("Loaded test data for feature: {}", featureName);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load " + path + ": " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves a value from the test data using a dot-separated key path.
     * Example: get("credentials", "username")
     */
    public String get(String... keys) {
        if (testData == null) {
            throw new IllegalStateException("ScenarioContext not initialised — call init() in @Before hook");
        }
        JsonNode node = testData;
        for (String key : keys) {
            node = node.get(key);
            if (node == null) {
                throw new RuntimeException("Key not found in " + featureName + ".json: " + String.join(".", keys));
            }
        }
        return node.asText();
    }

    public String getFeatureName() {
        return featureName;
    }
}
