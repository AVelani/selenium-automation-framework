package com.orangehrm.utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ScreenshotUtils Utility Class for OrangeHRM Automation Framework
 * 
 * This utility class provides comprehensive screenshot capture functionality for test automation
 * reporting and debugging purposes. It supports different screenshot formats, automatic naming
 * conventions, and integration with test reporting frameworks like ExtentReports.
 * 
 * Key Features:
 * - Capture full page screenshots using Selenium WebDriver
 * - Automatic screenshot naming with timestamps
 * - Configurable screenshot storage paths
 * - Multiple image format support (PNG, JPEG)
 * - Base64 encoding for embedded screenshots in reports
 * - Error handling with fallback mechanisms
 * - Integration with test listeners for failed test screenshots
 * - File size optimization and compression
 * 
 * Usage Scenarios:
 * - Capture screenshots on test failures for debugging
 * - Take screenshots at important test steps for documentation
 * - Generate evidence for test execution reports
 * - Compare UI states in visual regression testing
 * 
 * Integration with Reporting:
 * - ExtentReports integration for embedded screenshots
 * - TestNG listener integration for automatic failure screenshots
 * - Allure reporting support with screenshot attachments
 * 
 * @author Automation Framework Team
 * @version 1.0
 * @since 2024-08-14
 */
public class ScreenshotUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(ScreenshotUtils.class);
    private static final ConfigReader config = ConfigReader.getInstance();
    
    // Default screenshot configuration
    private static final String DEFAULT_SCREENSHOT_PATH = "test-output/screenshots/";
    private static final String DEFAULT_SCREENSHOT_FORMAT = "png";
    private static final String DATE_FORMAT_PATTERN = "yyyy-MM-dd_HH-mm-ss-SSS";
    
    // Private constructor to prevent instantiation
    private ScreenshotUtils() {
        throw new UnsupportedOperationException("ScreenshotUtils is a utility class and cannot be instantiated");
    }
    
    /**
     * Captures a screenshot and saves it to the configured path with automatic naming.
     * This is the primary method for taking screenshots during test execution.
     * 
     * @param driver the WebDriver instance
     * @param testMethodName the name of the test method for screenshot naming
     * @return the absolute path of the captured screenshot
     * @throws RuntimeException if screenshot capture fails
     */
    public static String captureScreenshot(WebDriver driver, String testMethodName) {
        if (driver == null) {
            logger.error("WebDriver instance is null, cannot capture screenshot");
            throw new IllegalArgumentException("WebDriver cannot be null");
        }
        
        if (testMethodName == null || testMethodName.trim().isEmpty()) {
            testMethodName = "screenshot";
        }
        
        logger.debug("Capturing screenshot for test method: {}", testMethodName);
        
        try {
            // Generate unique filename with timestamp
            String timestamp = new SimpleDateFormat(DATE_FORMAT_PATTERN).format(new Date());
            String fileName = String.format("%s_%s.%s", 
                                          sanitizeFileName(testMethodName), 
                                          timestamp, 
                                          getScreenshotFormat());
            
            // Get screenshot storage path
            String screenshotPath = getScreenshotStoragePath();
            String fullPath = screenshotPath + fileName;
            
            // Create directory if it doesn't exist
            createDirectoryIfNotExists(screenshotPath);
            
            // Capture screenshot
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);
            File destinationFile = new File(fullPath);
            
            // Copy screenshot to destination
            FileUtils.copyFile(sourceFile, destinationFile);
            
            logger.info("Screenshot captured successfully: {}", fullPath);
            return destinationFile.getAbsolutePath();
            
        } catch (IOException e) {
            logger.error("Failed to capture screenshot for test: {}", testMethodName, e);
            throw new RuntimeException("Screenshot capture failed", e);
        } catch (Exception e) {
            logger.error("Unexpected error during screenshot capture: {}", testMethodName, e);
            throw new RuntimeException("Screenshot capture failed due to unexpected error", e);
        }
    }
    
    /**
     * Captures a screenshot with a custom file name.
     * Useful when you want to specify exact screenshot names for specific scenarios.
     * 
     * @param driver the WebDriver instance
     * @param customFileName the custom file name (without extension)
     * @return the absolute path of the captured screenshot
     * @throws RuntimeException if screenshot capture fails
     */
    public static String captureScreenshotWithCustomName(WebDriver driver, String customFileName) {
        if (driver == null) {
            logger.error("WebDriver instance is null, cannot capture screenshot");
            throw new IllegalArgumentException("WebDriver cannot be null");
        }
        
        if (customFileName == null || customFileName.trim().isEmpty()) {
            customFileName = "custom_screenshot";
        }
        
        logger.debug("Capturing screenshot with custom name: {}", customFileName);
        
        try {
            // Add timestamp to ensure uniqueness
            String timestamp = new SimpleDateFormat(DATE_FORMAT_PATTERN).format(new Date());
            String fileName = String.format("%s_%s.%s", 
                                          sanitizeFileName(customFileName), 
                                          timestamp, 
                                          getScreenshotFormat());
            
            String screenshotPath = getScreenshotStoragePath();
            String fullPath = screenshotPath + fileName;
            
            createDirectoryIfNotExists(screenshotPath);
            
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);
            File destinationFile = new File(fullPath);
            
            FileUtils.copyFile(sourceFile, destinationFile);
            
            logger.info("Screenshot captured with custom name: {}", fullPath);
            return destinationFile.getAbsolutePath();
            
        } catch (IOException e) {
            logger.error("Failed to capture screenshot with custom name: {}", customFileName, e);
            throw new RuntimeException("Screenshot capture failed", e);
        }
    }
    
    /**
     * Captures a screenshot and returns it as Base64 encoded string.
     * This is useful for embedding screenshots directly in HTML reports.
     * 
     * @param driver the WebDriver instance
     * @return Base64 encoded screenshot string
     * @throws RuntimeException if screenshot capture fails
     */
    public static String captureScreenshotAsBase64(WebDriver driver) {
        if (driver == null) {
            logger.error("WebDriver instance is null, cannot capture screenshot");
            throw new IllegalArgumentException("WebDriver cannot be null");
        }
        
        logger.debug("Capturing screenshot as Base64 string");
        
        try {
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            String base64Screenshot = takesScreenshot.getScreenshotAs(OutputType.BASE64);
            
            logger.debug("Screenshot captured as Base64 (length: {} characters)", base64Screenshot.length());
            return base64Screenshot;
            
        } catch (Exception e) {
            logger.error("Failed to capture screenshot as Base64", e);
            throw new RuntimeException("Base64 screenshot capture failed", e);
        }
    }
    
    /**
     * Captures a screenshot and returns the file path for ExtentReports integration.
     * This method is specifically designed for ExtentReports screenshot attachment.
     * 
     * @param driver the WebDriver instance
     * @param testName the test name for screenshot identification
     * @return the relative path of the captured screenshot for report embedding
     * @throws RuntimeException if screenshot capture fails
     */
    public static String captureScreenshotForExtentReport(WebDriver driver, String testName) {
        String fullPath = captureScreenshot(driver, testName);
        
        // Convert to relative path for ExtentReports
        String relativePath = convertToRelativePath(fullPath);
        logger.debug("Screenshot relative path for ExtentReports: {}", relativePath);
        
        return relativePath;
    }
    
    /**
     * Captures a screenshot for failed tests with additional context information.
     * This method is typically called by TestNG listeners on test failure.
     * 
     * @param driver the WebDriver instance
     * @param testMethodName the failed test method name
     * @param errorMessage the error message from test failure
     * @return the absolute path of the captured screenshot
     * @throws RuntimeException if screenshot capture fails
     */
    public static String captureFailureScreenshot(WebDriver driver, String testMethodName, String errorMessage) {
        logger.warn("Capturing failure screenshot for test: {} - Error: {}", testMethodName, errorMessage);
        
        String screenshotName = "FAILED_" + testMethodName;
        String screenshotPath = captureScreenshot(driver, screenshotName);
        
        // Log additional failure context
        logger.info("Failure screenshot captured: {} for test: {}", screenshotPath, testMethodName);
        
        return screenshotPath;
    }
    
    /**
     * Checks if screenshot capture is enabled based on configuration.
     * 
     * @return true if screenshot capture is enabled for failures
     */
    public static boolean isScreenshotOnFailureEnabled() {
        boolean enabled = config.getPropertyAsBoolean("screenshot.on.failure", true);
        logger.debug("Screenshot on failure enabled: {}", enabled);
        return enabled;
    }
    
    /**
     * Checks if screenshot capture is enabled for passed tests.
     * 
     * @return true if screenshot capture is enabled for passed tests
     */
    public static boolean isScreenshotOnPassEnabled() {
        boolean enabled = config.getPropertyAsBoolean("screenshot.on.pass", false);
        logger.debug("Screenshot on pass enabled: {}", enabled);
        return enabled;
    }
    
    /**
     * Captures multiple screenshots with delay between captures.
     * Useful for capturing UI state changes or animations.
     * 
     * @param driver the WebDriver instance
     * @param testName the test name prefix
     * @param count the number of screenshots to capture
     * @param delayMillis the delay between screenshots in milliseconds
     * @return list of screenshot file paths
     * @throws RuntimeException if screenshot capture fails
     */
    public static java.util.List<String> captureMultipleScreenshots(WebDriver driver, String testName, int count, long delayMillis) {
        if (count <= 0) {
            throw new IllegalArgumentException("Screenshot count must be positive");
        }
        
        logger.info("Capturing {} screenshots with {} ms delay for test: {}", count, delayMillis, testName);
        
        java.util.List<String> screenshotPaths = new java.util.ArrayList<>();
        
        for (int i = 1; i <= count; i++) {
            try {
                String screenshotName = String.format("%s_sequence_%d", testName, i);
                String screenshotPath = captureScreenshot(driver, screenshotName);
                screenshotPaths.add(screenshotPath);
                
                // Wait before next screenshot (except for the last one)
                if (i < count && delayMillis > 0) {
                    Thread.sleep(delayMillis);
                }
                
            } catch (InterruptedException e) {
                logger.warn("Screenshot capture interrupted", e);
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        logger.info("Captured {} screenshots successfully", screenshotPaths.size());
        return screenshotPaths;
    }
    
    /**
     * Gets the configured screenshot storage path.
     * Creates the directory if it doesn't exist.
     * 
     * @return the screenshot storage path
     */
    private static String getScreenshotStoragePath() {
        String path = config.getProperty("screenshot.path", DEFAULT_SCREENSHOT_PATH);
        
        // Ensure path ends with separator
        if (!path.endsWith(File.separator)) {
            path += File.separator;
        }
        
        return path;
    }
    
    /**
     * Gets the configured screenshot format.
     * 
     * @return the screenshot format (png, jpg, etc.)
     */
    private static String getScreenshotFormat() {
        return config.getProperty("screenshot.format", DEFAULT_SCREENSHOT_FORMAT).toLowerCase();
    }
    
    /**
     * Creates directory structure if it doesn't exist.
     * 
     * @param directoryPath the directory path to create
     */
    private static void createDirectoryIfNotExists(String directoryPath) {
        try {
            File directory = new File(directoryPath);
            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                if (created) {
                    logger.debug("Created screenshot directory: {}", directoryPath);
                } else {
                    logger.warn("Failed to create screenshot directory: {}", directoryPath);
                }
            }
        } catch (Exception e) {
            logger.warn("Error creating screenshot directory: {}", directoryPath, e);
        }
    }
    
    /**
     * Sanitizes file name by removing invalid characters.
     * 
     * @param fileName the original file name
     * @return sanitized file name safe for file system
     */
    private static String sanitizeFileName(String fileName) {
        if (fileName == null) return "screenshot";
        
        // Remove or replace invalid characters
        return fileName.replaceAll("[\\\\/:*?\"<>|]", "_")
                      .replaceAll("\\s+", "_")
                      .trim();
    }
    
    /**
     * Converts absolute path to relative path for report embedding.
     * 
     * @param absolutePath the absolute file path
     * @return relative path suitable for HTML reports
     */
    private static String convertToRelativePath(String absolutePath) {
        try {
            // Convert to relative path from project root
            String projectRoot = System.getProperty("user.dir");
            if (absolutePath.startsWith(projectRoot)) {
                String relativePath = absolutePath.substring(projectRoot.length() + 1);
                return relativePath.replace("\\", "/"); // Normalize path separators for web
            }
            return absolutePath.replace("\\", "/");
        } catch (Exception e) {
            logger.debug("Error converting to relative path, returning original", e);
            return absolutePath;
        }
    }
    
    /**
     * Cleans up old screenshots based on retention policy.
     * This method can be called periodically to manage disk space.
     * 
     * @param retentionDays number of days to retain screenshots
     */
    public static void cleanupOldScreenshots(int retentionDays) {
        if (retentionDays <= 0) {
            logger.warn("Invalid retention days: {}. Skipping cleanup.", retentionDays);
            return;
        }
        
        logger.info("Cleaning up screenshots older than {} days", retentionDays);
        
        try {
            String screenshotPath = getScreenshotStoragePath();
            File directory = new File(screenshotPath);
            
            if (!directory.exists() || !directory.isDirectory()) {
                logger.debug("Screenshot directory does not exist: {}", screenshotPath);
                return;
            }
            
            long cutoffTime = System.currentTimeMillis() - (retentionDays * 24L * 60L * 60L * 1000L);
            int deletedCount = 0;
            
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && file.lastModified() < cutoffTime) {
                        if (file.delete()) {
                            deletedCount++;
                            logger.debug("Deleted old screenshot: {}", file.getName());
                        } else {
                            logger.warn("Failed to delete old screenshot: {}", file.getName());
                        }
                    }
                }
            }
            
            logger.info("Screenshot cleanup completed. Deleted {} old screenshots.", deletedCount);
            
        } catch (Exception e) {
            logger.error("Error during screenshot cleanup", e);
        }
    }
    
}