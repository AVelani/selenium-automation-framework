package com.orangehrm.base;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.*;

import com.orangehrm.utils.ConfigReader;

import io.github.bonigarcia.wdm.WebDriverManager;

/**
 * BaseTest Class for OrangeHRM Automation Framework
 * 
 * This abstract base class provides common setup and teardown functionality for all test classes
 * in the automation framework. It manages WebDriver lifecycle, browser configuration, and
 * provides utility methods that can be used across all test classes.
 * 
 * Key Features:
 * - Centralized WebDriver management with ThreadLocal for parallel execution
 * - Cross-browser support (Chrome, Firefox, Edge)
 * - Configurable browser options (headless, maximized, etc.)
 * - Automatic driver management using WebDriverManager
 * - Test environment configuration through TestNG parameters
 * - Comprehensive logging for test execution tracking
 * - Screenshot capture utilities for failed tests
 * - Test data cleanup and resource management
 * 
 * Test Execution Flow:
 * 1. @BeforeSuite: One-time setup for test suite
 * 2. @BeforeClass: Setup for test class
 * 3. @BeforeMethod: Setup before each test method
 * 4. Test Method Execution
 * 5. @AfterMethod: Cleanup after each test method
 * 6. @AfterClass: Cleanup for test class
 * 7. @AfterSuite: One-time cleanup for test suite
 * 
 * @author Automation Framework Team
 * @version 1.0
 * @since 2024-08-14
 */
public abstract class BaseTest {
    
    private static final Logger logger = LoggerFactory.getLogger(BaseTest.class);
    
    // ThreadLocal for parallel execution support
    protected static ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    
    // Configuration reader instance
    protected ConfigReader config;
    
    // Test execution parameters
    protected String browserName;
    protected String environment;
    protected boolean headlessMode;
    
    /**
     * Suite-level setup executed once before all tests in the suite.
     * Initializes global configuration and performs one-time setup operations.
     */
    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        logger.info("=== Starting Test Suite Execution ===");
        logger.info("Test Suite: OrangeHRM Automation Framework");
        logger.info("Execution Start Time: {}", java.time.LocalDateTime.now());
        
        // Initialize configuration
        config = ConfigReader.getInstance();
        logger.info("Configuration loaded successfully");
        
        // Create necessary directories
        createRequiredDirectories();
        
        logger.info("Suite setup completed successfully");
    }
    
    /**
     * Class-level setup executed before each test class.
     * Performs class-specific initialization if needed.
     */
    @BeforeClass(alwaysRun = true)
    public void classSetup() {
        logger.info("Setting up test class: {}", this.getClass().getSimpleName());
    }
    
    /**
     * Method-level setup executed before each test method.
     * Initializes WebDriver, configures browser, and navigates to application.
     * 
     * @param browserName browser name from TestNG parameters
     * @param environment test environment from TestNG parameters
     * @param headless headless mode flag from TestNG parameters
     */
    @BeforeMethod(alwaysRun = true)
    @Parameters({"browserName", "environment", "headless"})
    public void setUp(@Optional("chrome") String browserName, 
                      @Optional("dev") String environment, 
                      @Optional("false") String headless) {
        
        logger.info("=== Test Method Setup Started ===");
        logger.info("Browser: {}, Environment: {}, Headless: {}", browserName, environment, headless);
        
        // Store parameters for use in test methods
        this.browserName = browserName.toLowerCase();
        this.environment = environment.toLowerCase();
        this.headlessMode = Boolean.parseBoolean(headless);
        
        // Initialize WebDriver
        initializeDriver();
        
        // Configure WebDriver timeouts and settings
        configureDriver();
        
        // Navigate to application URL
        navigateToApplication();
        
        logger.info("Test setup completed successfully");
    }
    
    /**
     * Method-level cleanup executed after each test method.
     * Performs cleanup operations and closes browser if configured.
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        logger.info("=== Test Method Cleanup Started ===");
        
        WebDriver driver = getDriver();
        if (driver != null) {
            try {
                // Clear cookies and local storage
                if (config.getPropertyAsBoolean("browser.delete.cookies", true)) {
                    driver.manage().deleteAllCookies();
                    logger.debug("Browser cookies cleared");
                }
                
                // Close browser
                driver.quit();
                logger.info("Browser closed successfully");
                
            } catch (Exception e) {
                logger.error("Error during browser cleanup", e);
            } finally {
                // Remove driver from ThreadLocal
                driverThreadLocal.remove();
                logger.debug("WebDriver removed from ThreadLocal");
            }
        }
        
        logger.info("Test cleanup completed successfully");
    }
    
    /**
     * Class-level cleanup executed after each test class.
     * Performs class-specific cleanup if needed.
     */
    @AfterClass(alwaysRun = true)
    public void classCleanup() {
        logger.info("Cleaning up test class: {}", this.getClass().getSimpleName());
    }
    
    /**
     * Suite-level cleanup executed once after all tests in the suite.
     * Performs final cleanup operations and generates summary reports.
     */
    @AfterSuite(alwaysRun = true)
    public void suiteCleanup() {
        logger.info("=== Test Suite Execution Completed ===");
        logger.info("Execution End Time: {}", java.time.LocalDateTime.now());
        
        // Perform any final cleanup operations
        cleanupResources();
        
        logger.info("Suite cleanup completed successfully");
    }
    
    /**
     * Initializes WebDriver based on browser configuration.
     * Supports Chrome, Firefox, and Edge browsers with automatic driver management.
     * 
     * @throws RuntimeException if unsupported browser is specified
     */
    private void initializeDriver() {
        logger.info("Initializing WebDriver for browser: {}", browserName);
        
        WebDriver driver;
        
        try {
            switch (browserName.toLowerCase()) {
                case "chrome":
                    WebDriverManager.chromedriver().setup();
                    driver = new ChromeDriver(getChromeOptions());
                    logger.info("Chrome browser initialized successfully");
                    break;
                    
                case "firefox":
                    WebDriverManager.firefoxdriver().setup();
                    driver = new FirefoxDriver(getFirefoxOptions());
                    logger.info("Firefox browser initialized successfully");
                    break;
                    
                case "edge":
                    WebDriverManager.edgedriver().setup();
                    driver = new EdgeDriver(getEdgeOptions());
                    logger.info("Edge browser initialized successfully");
                    break;
                    
                default:
                    logger.error("Unsupported browser: {}", browserName);
                    throw new RuntimeException("Unsupported browser: " + browserName + 
                        ". Supported browsers: chrome, firefox, edge");
            }
            
            // Store driver in ThreadLocal for parallel execution
            driverThreadLocal.set(driver);
            logger.debug("WebDriver stored in ThreadLocal successfully");
            
        } catch (Exception e) {
            logger.error("Failed to initialize WebDriver for browser: {}", browserName, e);
            throw new RuntimeException("WebDriver initialization failed", e);
        }
    }
    
    /**
     * Configures WebDriver with timeouts and window management settings.
     */
    private void configureDriver() {
        WebDriver driver = getDriver();
        
        try {
            // Set implicit wait timeout
            int implicitWait = config.getImplicitWait();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
            logger.debug("Implicit wait set to {} seconds", implicitWait);
            
            // Set page load timeout
            int pageLoadTimeout = config.getPageLoadTimeout();
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
            logger.debug("Page load timeout set to {} seconds", pageLoadTimeout);
            
            // Set script timeout
            int scriptTimeout = config.getPropertyAsInt("webdriver.script.timeout", 30);
            driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(scriptTimeout));
            logger.debug("Script timeout set to {} seconds", scriptTimeout);
            
            // Maximize browser window if configured
            if (config.getPropertyAsBoolean("browser.maximize", true) && !headlessMode) {
                driver.manage().window().maximize();
                logger.debug("Browser window maximized");
            }
            
        } catch (Exception e) {
            logger.error("Failed to configure WebDriver", e);
            throw new RuntimeException("WebDriver configuration failed", e);
        }
    }
    
    /**
     * Navigates to the application URL based on environment configuration.
     */
    private void navigateToApplication() {
        WebDriver driver = getDriver();
        String baseUrl = config.getBaseUrl();
        
        if (baseUrl == null || baseUrl.isEmpty()) {
            logger.error("Application URL not configured in properties file");
            throw new RuntimeException("Application URL not found in configuration");
        }
        
        try {
            logger.info("Navigating to application URL: {}", baseUrl);
            driver.get(baseUrl);
            logger.info("Successfully navigated to application");
            
            // Verify page load
            String actualUrl = driver.getCurrentUrl();
            logger.debug("Current URL after navigation: {}", actualUrl);
            
        } catch (Exception e) {
            logger.error("Failed to navigate to application URL: {}", baseUrl, e);
            throw new RuntimeException("Navigation to application failed", e);
        }
    }
    
    /**
     * Gets Chrome browser options with configured settings.
     * 
     * @return ChromeOptions with appropriate configuration
     */
    private ChromeOptions getChromeOptions() {
        ChromeOptions options = new ChromeOptions();
        
        // Headless mode configuration
        if (headlessMode) {
            options.addArguments("--headless=new");
            logger.debug("Chrome headless mode enabled");
        }
        
        // Common Chrome arguments for stability
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-web-security");
        options.addArguments("--allow-running-insecure-content");
        
        // Window size for headless mode
        if (headlessMode) {
            options.addArguments("--window-size=1920,1080");
        }
        
        // Performance optimizations
        options.addArguments("--disable-logging");
        options.addArguments("--disable-dev-tools");
        options.addArguments("--silent");
        
        logger.debug("Chrome options configured successfully");
        return options;
    }
    
    /**
     * Gets Firefox browser options with configured settings.
     * 
     * @return FirefoxOptions with appropriate configuration
     */
    private FirefoxOptions getFirefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        
        // Headless mode configuration
        if (headlessMode) {
            options.addArguments("--headless");
            logger.debug("Firefox headless mode enabled");
        }
        
        // Common Firefox arguments
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-gpu");
        
        // Window size for headless mode
        if (headlessMode) {
            options.addArguments("--width=1920");
            options.addArguments("--height=1080");
        }
        
        logger.debug("Firefox options configured successfully");
        return options;
    }
    
    /**
     * Gets Edge browser options with configured settings.
     * 
     * @return EdgeOptions with appropriate configuration
     */
    private EdgeOptions getEdgeOptions() {
        EdgeOptions options = new EdgeOptions();
        
        // Headless mode configuration
        if (headlessMode) {
            options.addArguments("--headless=new");
            logger.debug("Edge headless mode enabled");
        }
        
        // Common Edge arguments
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--disable-extensions");
        
        // Window size for headless mode
        if (headlessMode) {
            options.addArguments("--window-size=1920,1080");
        }
        
        logger.debug("Edge options configured successfully");
        return options;
    }
    
    /**
     * Gets the WebDriver instance from ThreadLocal.
     * 
     * @return WebDriver instance for current thread
     * @throws RuntimeException if WebDriver is not initialized
     */
    protected WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            logger.error("WebDriver is not initialized for current thread");
            throw new RuntimeException("WebDriver not initialized. Call setUp() method first.");
        }
        return driver;
    }
    
    /**
     * Utility method to capture screenshot for reporting purposes.
     * This method can be called from test methods or listeners.
     * 
     * @param testMethodName the name of the test method
     * @return the path of captured screenshot
     */
    protected String captureScreenshot(String testMethodName) {
        // Screenshot capture logic would be implemented here
        // This method would be called by TestListener for failed tests
        logger.info("Screenshot capture requested for test: {}", testMethodName);
        
        // Placeholder implementation - actual implementation would be in ScreenshotUtils
        String screenshotPath = config.getScreenshotPath() + testMethodName + "_" + 
                                System.currentTimeMillis() + ".png";
        
        logger.debug("Screenshot would be saved at: {}", screenshotPath);
        return screenshotPath;
    }
    
    /**
     * Creates required directories for test execution.
     */
    private void createRequiredDirectories() {
        try {
            // Create screenshots directory
            java.nio.file.Files.createDirectories(java.nio.file.Paths.get("test-output/screenshots/"));
            
            // Create logs directory
            java.nio.file.Files.createDirectories(java.nio.file.Paths.get("src/test/resources/logs/"));
            
            logger.debug("Required directories created successfully");
            
        } catch (Exception e) {
            logger.warn("Failed to create some directories", e);
        }
    }
    
    /**
     * Performs final resource cleanup operations.
     */
    private void cleanupResources() {
        try {
            // Any additional cleanup operations can be added here
            logger.debug("Resource cleanup completed");
            
        } catch (Exception e) {
            logger.warn("Error during resource cleanup", e);
        }
    }
    
    /**
     * Utility method to get current browser name.
     * 
     * @return current browser name
     */
    protected String getCurrentBrowser() {
        return this.browserName;
    }
    
    /**
     * Utility method to get current environment.
     * 
     * @return current test environment
     */
    protected String getCurrentEnvironment() {
        return this.environment;
    }
    
    /**
     * Utility method to check if running in headless mode.
     * 
     * @return true if headless mode is enabled
     */
    protected boolean isHeadlessMode() {
        return this.headlessMode;
    }
    
}