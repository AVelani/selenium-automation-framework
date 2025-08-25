package com.orangehrm.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader Utility Class for OrangeHRM Automation Framework
 * 
 * This utility class is responsible for reading configuration properties from the config.properties file.
 * It implements the Singleton design pattern to ensure only one instance of configuration is loaded
 * throughout the test execution lifecycle. The class provides centralized access to all configuration
 * parameters required for test automation execution.
 * 
 * Key Features:
 * - Singleton design pattern for memory efficiency
 * - Centralized configuration management
 * - Type-safe property retrieval methods
 * - Default value handling for missing properties
 * - Comprehensive logging for troubleshooting
 * 
 * Usage Example:
 * String baseUrl = ConfigReader.getInstance().getProperty("app.url");
 * int timeout = ConfigReader.getInstance().getPropertyAsInt("webdriver.implicit.wait", 10);
 * 
 * @author Automation Framework Team
 * @version 1.0
 * @since 2024-08-14
 */
public class ConfigReader {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfigReader.class);
    private static ConfigReader instance;
    private static Properties properties;
    
    // Configuration file path
    private static final String CONFIG_FILE_PATH = "config.properties";
    
    /**
     * Private constructor to implement Singleton pattern.
     * Loads configuration properties from the config.properties file during instantiation.
     * 
     * @throws RuntimeException if configuration file cannot be loaded
     */
    private ConfigReader() {
        loadProperties();
    }
    
    /**
     * Gets the singleton instance of ConfigReader.
     * This method ensures thread-safe lazy initialization of the ConfigReader instance.
     * 
     * @return ConfigReader instance
     */
    public static synchronized ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
            logger.info("ConfigReader instance created successfully");
        }
        return instance;
    }
    
    /**
     * Loads properties from the configuration file.
     * This method reads the config.properties file and populates the Properties object.
     * 
     * @throws RuntimeException if the configuration file is not found or cannot be read
     */
    private void loadProperties() {
        properties = new Properties();
        
        try (FileInputStream fileInputStream = new FileInputStream(CONFIG_FILE_PATH)) {
            properties.load(fileInputStream);
            logger.info("Configuration properties loaded successfully from: {}", CONFIG_FILE_PATH);
            logger.debug("Total properties loaded: {}", properties.size());
        } catch (IOException e) {
            logger.error("Failed to load configuration file: {}", CONFIG_FILE_PATH, e);
            throw new RuntimeException("Configuration file not found: " + CONFIG_FILE_PATH, e);
        }
    }
    
    /**
     * Retrieves a property value as String.
     * 
     * @param key the property key
     * @return the property value or null if not found
     */
    public String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value != null) {
            logger.debug("Retrieved property: {} = {}", key, value);
        } else {
            logger.warn("Property not found: {}", key);
        }
        return value;
    }
    
    /**
     * Retrieves a property value as String with a default value.
     * 
     * @param key the property key
     * @param defaultValue the default value to return if property is not found
     * @return the property value or default value if not found
     */
    public String getProperty(String key, String defaultValue) {
        String value = properties.getProperty(key, defaultValue);
        logger.debug("Retrieved property: {} = {} (default: {})", key, value, defaultValue);
        return value;
    }
    
    /**
     * Retrieves a property value as integer.
     * 
     * @param key the property key
     * @return the property value as integer
     * @throws NumberFormatException if the property value cannot be parsed as integer
     */
    public int getPropertyAsInt(String key) {
        String value = getProperty(key);
        if (value == null) {
            throw new RuntimeException("Property not found: " + key);
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.error("Invalid integer value for property: {} = {}", key, value, e);
            throw new NumberFormatException("Invalid integer value for property: " + key + " = " + value);
        }
    }
    
    /**
     * Retrieves a property value as integer with a default value.
     * 
     * @param key the property key
     * @param defaultValue the default value to return if property is not found or invalid
     * @return the property value as integer or default value
     */
    public int getPropertyAsInt(String key, int defaultValue) {
        try {
            String value = getProperty(key);
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for property: {} - using default: {}", key, defaultValue);
            return defaultValue;
        }
    }
    
    /**
     * Retrieves a property value as boolean.
     * 
     * @param key the property key
     * @return the property value as boolean
     */
    public boolean getPropertyAsBoolean(String key) {
        String value = getProperty(key);
        if (value == null) {
            logger.warn("Boolean property not found: {} - returning false", key);
            return false;
        }
        return Boolean.parseBoolean(value);
    }
    
    /**
     * Retrieves a property value as boolean with a default value.
     * 
     * @param key the property key
     * @param defaultValue the default value to return if property is not found
     * @return the property value as boolean or default value
     */
    public boolean getPropertyAsBoolean(String key, boolean defaultValue) {
        String value = getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }
    
    /**
     * Retrieves a property value as long.
     * 
     * @param key the property key
     * @return the property value as long
     * @throws NumberFormatException if the property value cannot be parsed as long
     */
    public long getPropertyAsLong(String key) {
        String value = getProperty(key);
        if (value == null) {
            throw new RuntimeException("Property not found: " + key);
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            logger.error("Invalid long value for property: {} = {}", key, value, e);
            throw new NumberFormatException("Invalid long value for property: " + key + " = " + value);
        }
    }
    
    /**
     * Retrieves a property value as long with a default value.
     * 
     * @param key the property key
     * @param defaultValue the default value to return if property is not found or invalid
     * @return the property value as long or default value
     */
    public long getPropertyAsLong(String key, long defaultValue) {
        try {
            String value = getProperty(key);
            return value != null ? Long.parseLong(value) : defaultValue;
        } catch (NumberFormatException e) {
            logger.warn("Invalid long value for property: {} - using default: {}", key, defaultValue);
            return defaultValue;
        }
    }
    
    /**
     * Checks if a property key exists in the configuration.
     * 
     * @param key the property key to check
     * @return true if the property exists, false otherwise
     */
    public boolean hasProperty(String key) {
        boolean exists = properties.containsKey(key);
        logger.debug("Property exists check: {} = {}", key, exists);
        return exists;
    }
    
    /**
     * Gets all property keys as a set.
     * 
     * @return set of all property keys
     */
    public java.util.Set<Object> getAllKeys() {
        return properties.keySet();
    }
    
    /**
     * Gets the base URL for the application.
     * This is a convenience method for frequently accessed configuration.
     * 
     * @return application base URL
     */
    public String getBaseUrl() {
        return getProperty("app.url");
    }
    
    /**
     * Gets the browser name for test execution.
     * This is a convenience method for frequently accessed configuration.
     * 
     * @return browser name (chrome, firefox, edge, etc.)
     */
    public String getBrowserName() {
        return getProperty("browser.name", "chrome");
    }
    
    /**
     * Gets the implicit wait timeout value.
     * This is a convenience method for frequently accessed configuration.
     * 
     * @return implicit wait timeout in seconds
     */
    public int getImplicitWait() {
        return getPropertyAsInt("webdriver.implicit.wait", 10);
    }
    
    /**
     * Gets the explicit wait timeout value.
     * This is a convenience method for frequently accessed configuration.
     * 
     * @return explicit wait timeout in seconds
     */
    public int getExplicitWait() {
        return getPropertyAsInt("webdriver.explicit.wait", 15);
    }
    
    /**
     * Gets the page load timeout value.
     * This is a convenience method for frequently accessed configuration.
     * 
     * @return page load timeout in seconds
     */
    public int getPageLoadTimeout() {
        return getPropertyAsInt("webdriver.page.load.timeout", 30);
    }
    
    /**
     * Checks if browser should run in headless mode.
     * This is a convenience method for frequently accessed configuration.
     * 
     * @return true if headless mode is enabled, false otherwise
     */
    public boolean isHeadless() {
        return getPropertyAsBoolean("browser.headless", false);
    }
    
    /**
     * Gets the screenshot path for test execution.
     * This is a convenience method for frequently accessed configuration.
     * 
     * @return screenshot storage path
     */
    public String getScreenshotPath() {
        return getProperty("screenshot.path", "test-output/screenshots/");
    }
    
    /**
     * Gets the extent report path.
     * This is a convenience method for frequently accessed configuration.
     * 
     * @return extent report file path
     */
    public String getExtentReportPath() {
        return getProperty("extent.report.path", "test-output/ExtentReport.html");
    }
    
}