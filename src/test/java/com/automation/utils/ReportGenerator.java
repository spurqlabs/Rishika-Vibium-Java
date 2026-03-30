package com.automation.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import utils.ConfigReader;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

public class ReportGenerator {

    private static final Logger logger = LoggerFactory.getLogger(ReportGenerator.class);
    private static final String API_URL = "https://api-spurqlabs.spurquality.com/api/public/framework-report/execute";

    private static final String CUCUMBER_JSON   = "reports/cucumber-report.json";
    private static final String SPUR_CONFIG     = "src/test/resources/config/SpurQualityConfig.json";
    private static final String EXECUTION_CONFIG = "src/test/resources/config/executionConfig.json";

    private ReportGenerator() {
        // utility class
    }

    public static void generate() {
        boolean enabled = Boolean.parseBoolean(ConfigReader.get("spurquality.report.enabled"));
        if (!enabled) {
            logger.info("SpurQuality report upload is disabled. Set spurquality.report.enabled=true in config.properties to enable.");
            return;
        }

        File cucumberFile   = Paths.get(CUCUMBER_JSON).toFile();
        File spurConfigFile = Paths.get(SPUR_CONFIG).toFile();
        File executionFile  = Paths.get(EXECUTION_CONFIG).toFile();

        if (!cucumberFile.exists()) {
            logger.warn("cucumber.json not found at: {}. Skipping SpurQuality report upload.", cucumberFile.getAbsolutePath());
            return;
        }

        logger.info("Uploading execution report to SpurQuality...");

        HttpEntity multipart = MultipartEntityBuilder.create()
                .addBinaryBody("cucumberFile",    cucumberFile,   ContentType.APPLICATION_JSON, cucumberFile.getName())
                .addBinaryBody("SpurQualityConfig", spurConfigFile, ContentType.APPLICATION_JSON, spurConfigFile.getName())
                .addBinaryBody("executionConfig", executionFile,  ContentType.APPLICATION_JSON, executionFile.getName())
                .build();

        HttpPost request = new HttpPost(API_URL);
        request.setEntity(multipart);

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            client.execute(request, response -> {
                int statusCode = response.getCode();
                String executionMessage = response.getFirstHeader("x-execution-message") != null
                        ? response.getFirstHeader("x-execution-message").getValue()
                        : "N/A";
                String responseBody = response.getEntity() != null
                        ? EntityUtils.toString(response.getEntity())
                        : "(empty)";

                logger.info("SpurQuality Response Status  : {}", statusCode);
                logger.info("SpurQuality Execution Message: {}", executionMessage);
                logger.info("SpurQuality Response Body    :\n{}", responseBody);

                if (statusCode >= 200 && statusCode < 300) {
                    logger.info("SpurQuality report uploaded successfully.");
                    try {
                        JsonNode json = new ObjectMapper().readTree(responseBody);
                        String executionId = json.has("data") ? json.get("data").asText() : "N/A";
                        String reportUrl   = json.has("reportUrl") ? json.get("reportUrl").asText() : "N/A";
                        System.out.println("\n========================================");
                        System.out.println("  SpurQuality Report Uploaded!");
                        System.out.println("  Execution ID : " + executionId);
                        System.out.println("  Report URL   : " + reportUrl);
                        System.out.println("========================================\n");
                    } catch (Exception e) {
                        System.out.println("[SpurQuality] Upload successful. Raw response: " + responseBody);
                    }
                } else {
                    System.err.println("[SpurQuality] Upload failed with status " + statusCode + ": " + responseBody);
                    logger.error("SpurQuality report upload failed with status: {}", statusCode);
                }
                return null;
            });
        } catch (IOException e) {
            logger.error("Failed to upload report to SpurQuality: {}", e.getMessage());
        }
    }
}
