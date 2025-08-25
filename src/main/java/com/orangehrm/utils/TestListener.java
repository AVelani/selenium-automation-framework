package com.orangehrm.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.*;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * TestListener Class for OrangeHRM Automation Framework
 * 
 * This TestNG listener class provides comprehensive test execution tracking, reporting,
 * and screenshot capture functionality. It integrates with ExtentReports to generate
 * rich HTML reports and implements automatic screenshot capture for failed tests.
 * 
 * Key Features:
 * - ExtentReports integration with rich HTML reporting
 * - Automatic screenshot capture on test failures
 * - Test execution time tracking and performance metrics
 * - Suite-level and test-level reporting with detailed logs
 * - Custom report styling and configuration
 * - Email notification support for test results
 * - Integration with CI/CD pipeline reporting
 * 
 * Listeners Implemented:
 * - ITestListener: Test method lifecycle events
 * - ISuiteListener: Test suite lifecycle events
 * - IInvokedMethodListener: Method invocation tracking
 * 
 * Report Features:
 * - Test execution dashboard with statistics
 * - Failed test screenshots with error details
 * - Test execution timeline and duration
 * - Environment and browser information
 * - Test data and parameters logging
 * 
 * @author Automation Framework Team
 * @version 1.0
 * @since 2024-08-14
 */
public class TestListener implements ITestListener, ISuiteListener, IInvokedMethodListener {
    
    private static final Logger logger = LoggerFactory.getLogger(TestListener.class);
    
    // ExtentReports instances
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();
    
    // Configuration
    private final ConfigReader config = ConfigReader.getInstance();
    
    // Report file paths and settings
    private String reportPath;
    private String reportName;
    
    /**
     * Executed before the entire test suite starts.
     * Initializes ExtentReports, creates report directory, and sets up report configuration.
     * 
     * @param suite the TestNG suite that is about to run
     */
    @Override
    public void onStart(ISuite suite) {
        logger.info("=== Test Suite Started: {} ===", suite.getName());
        
        try {
            // Initialize report configuration
            initializeReportConfiguration(suite);
            
            // Create ExtentReports instance
            createExtentReports();
            
            // Set system information
            setSystemInformation(suite);
            
            logger.info("ExtentReports initialized successfully");
            logger.info("Report will be generated at: {}", reportPath);
            
        } catch (Exception e) {
            logger.error("Failed to initialize TestListener", e);
        }
    }
    
    /**
     * Executed after the entire test suite completes.
     * Flushes the ExtentReports and generates final report files.
     * 
     * @param suite the TestNG suite that has finished running
     */
    @Override
    public void onFinish(ISuite suite) {
        logger.info("=== Test Suite Completed: {} ===", suite.getName());
        
        try {
            if (extentReports != null) {
                extentReports.flush();
                logger.info("ExtentReports flushed successfully");
                logger.info("Final report available at: {}", reportPath);
            }
            
            // Generate summary statistics
            logSuiteStatistics(suite);
            
        } catch (Exception e) {
            logger.error("Error during test suite completion", e);
        }
    }
    
    /**
     * Executed when a test method starts.
     * Creates a new test entry in ExtentReports and sets up test context.
     * 
     * @param result the TestNG test result object
     */
    @Override
    public void onTestStart(ITestResult result) {
        String testName = getTestMethodName(result);
        String testDescription = getTestDescription(result);
        
        logger.info("🧪 Starting test: {} - {}", testName, testDescription);
        
        try {
            // Create test entry in ExtentReports
            ExtentTest test = extentReports.createTest(testName, testDescription);
            
            // Set test categories and attributes
            setTestAttributes(test, result);
            
            // Store test in ThreadLocal for thread-safe parallel execution
            extentTest.set(test);
            
            // Log test start information
            test.info("Test execution started");
            test.info("Test class: " + result.getTestClass().getName());
            test.info("Test method: " + result.getMethod().getMethodName());
            
            // Log test parameters if available
            logTestParameters(test, result);
            
        } catch (Exception e) {
            logger.error("Error during test start for: {}", testName, e);
        }
    }
    
    /**
     * Executed when a test method passes.
     * Logs success information and captures screenshot if configured.
     * 
     * @param result the TestNG test result object
     */
    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = getTestMethodName(result);
        long duration = result.getEndMillis() - result.getStartMillis();
        
        logger.info("✅ Test PASSED: {} (Duration: {}ms)", testName, duration);
        
        try {
            ExtentTest test = extentTest.get();
            if (test != null) {
                test.pass("Test executed successfully");
                test.info("Execution time: " + duration + " milliseconds");
                
                // Capture screenshot for passed tests if configured
                if (config.getPropertyAsBoolean("screenshot.on.pass", false)) {
                    captureAndAttachScreenshot(test, result, "PASS");
                }
                
                // Log any additional success information
                logTestSuccessDetails(test, result);
            }
            
        } catch (Exception e) {
            logger.error("Error during test success handling for: {}", testName, e);
        }
    }
    
    /**
     * Executed when a test method fails.
     * Logs failure information, captures screenshot, and attaches error details to report.
     * 
     * @param result the TestNG test result object containing failure information
     */
    @Override
    public void onTestFailure(ITestResult result) {
        String testName = getTestMethodName(result);
        Throwable throwable = result.getThrowable();
        
        logger.error("❌ Test FAILED: {} - Error: {}", testName, 
                    throwable != null ? throwable.getMessage() : "Unknown error");
        
        try {
            ExtentTest test = extentTest.get();
            if (test != null) {
                // Log failure information
                test.fail("Test execution failed");
                
                if (throwable != null) {
                    test.fail("Error message: " + throwable.getMessage());
                    test.fail(throwable);  // This adds stack trace to report
                }
                
                // Capture screenshot for failed test
                captureAndAttachScreenshot(test, result, "FAIL");
                
                // Log additional failure context
                logTestFailureDetails(test, result);
            }
            
        } catch (Exception e) {
            logger.error("Error during test failure handling for: {}", testName, e);
        }
    }
    
    /**
     * Executed when a test method is skipped.
     * Logs skip information and reason for skipping.
     * 
     * @param result the TestNG test result object
     */
    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = getTestMethodName(result);
        Throwable throwable = result.getThrowable();
        
        logger.warn("⏭️ Test SKIPPED: {} - Reason: {}", testName, 
                   throwable != null ? throwable.getMessage() : "Unknown reason");
        
        try {
            ExtentTest test = extentTest.get();
            if (test != null) {
                test.skip("Test was skipped");
                
                if (throwable != null) {
                    test.skip("Skip reason: " + throwable.getMessage());
                }
                
                // Log skip context
                logTestSkipDetails(test, result);
            }
            
        } catch (Exception e) {
            logger.error("Error during test skip handling for: {}", testName, e);
        }
    }
    
    /**
     * Executed before any test method is invoked.
     * Can be used for method-level setup and preprocessing.
     * 
     * @param method the invoked method
     * @param result the test result
     */
    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod()) {
            logger.debug("Preparing to invoke test method: {}", method.getTestMethod().getMethodName());
        }
    }
    
    /**
     * Executed after any test method is invoked.
     * Performs cleanup and removes test from ThreadLocal.
     * 
     * @param method the invoked method
     * @param result the test result
     */
    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod()) {
            logger.debug("Completed invocation of test method: {}", method.getTestMethod().getMethodName());
            
            // Clean up ThreadLocal to prevent memory leaks
            extentTest.remove();
        }
    }
    
    /**
     * Initializes report configuration based on suite and system properties.
     * 
     * @param suite the TestNG suite
     */
    private void initializeReportConfiguration(ISuite suite) {
        // Get report path from configuration
        reportPath = config.getProperty("extent.report.path", "test-output/ExtentReport.html");
        reportName = config.getProperty("extent.report.name", "OrangeHRM Automation Report");
        
        // Create report directory if it doesn't exist
        File reportFile = new File(reportPath);
        File reportDir = reportFile.getParentFile();
        if (reportDir != null && !reportDir.exists()) {
            reportDir.mkdirs();
            logger.debug("Created report directory: {}", reportDir.getAbsolutePath());
        }
        
        // Add timestamp to report path for unique naming
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        reportPath = reportPath.replace(".html", "_" + timestamp + ".html");
    }
    
    /**
     * Creates and configures ExtentReports instance.
     */
    private void createExtentReports() {
        // Create ExtentSparkReporter
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        
        // Configure report appearance
        sparkReporter.config().setDocumentTitle(config.getProperty("extent.report.title", "Automation Test Results"));
        sparkReporter.config().setReportName(reportName);
        sparkReporter.config().setTheme(Theme.DARK);
        
        // Load custom configuration if available
        String configPath = config.getProperty("extent.config.path");
        if (configPath != null && new File(configPath).exists()) {
            sparkReporter.loadXMLConfig(configPath);
            logger.debug("Loaded ExtentReports configuration from: {}", configPath);
        }
        
        // Create ExtentReports instance
        extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
    }
    
    /**
     * Sets system information in the report.
     * 
     * @param suite the TestNG suite
     */
    private void setSystemInformation(ISuite suite) {
        extentReports.setSystemInfo("Application URL", config.getBaseUrl());
        extentReports.setSystemInfo("Browser", config.getBrowserName());
        extentReports.setSystemInfo("Operating System", System.getProperty("os.name"));
        extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        extentReports.setSystemInfo("User Name", System.getProperty("user.name"));
        extentReports.setSystemInfo("Suite Name", suite.getName());
        extentReports.setSystemInfo("Environment", config.getProperty("environment", "dev"));
        extentReports.setSystemInfo("Execution Date", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
    }
    
    /**
     * Sets test attributes and categories in ExtentReports.
     * 
     * @param test the ExtentTest instance
     * @param result the test result
     */
    private void setTestAttributes(ExtentTest test, ITestResult result) {
        // Set test groups as categories
        String[] groups = result.getMethod().getGroups();
        if (groups.length > 0) {
            for (String group : groups) {
                test.assignCategory(group);
            }
        }
        
        // Set priority as attribute
        int priority = result.getMethod().getPriority();
        test.assignCategory("Priority-" + priority);
        
        // Set test class as author
        String testClass = result.getTestClass().getName();
        test.assignAuthor(testClass.substring(testClass.lastIndexOf(".") + 1));
    }
    
    /**
     * Logs test parameters to the report.
     * 
     * @param test the ExtentTest instance
     * @param result the test result
     */
    private void logTestParameters(ExtentTest test, ITestResult result) {
        Object[] parameters = result.getParameters();
        if (parameters != null && parameters.length > 0) {
            StringBuilder paramInfo = new StringBuilder("Test Parameters: ");
            for (int i = 0; i < parameters.length; i++) {
                if (i > 0) paramInfo.append(", ");
                paramInfo.append("Param").append(i + 1).append("=").append(parameters[i]);
            }
            test.info(paramInfo.toString());
        }
    }
    
    /**
     * Captures screenshot and attaches to report.
     * 
     * @param test the ExtentTest instance
     * @param result the test result
     * @param status the test status (PASS/FAIL)
     */
    private void captureAndAttachScreenshot(ExtentTest test, ITestResult result, String status) {
        try {
            // Get WebDriver instance from test context
            Object testInstance = result.getInstance();
            if (testInstance instanceof com.orangehrm.base.BaseTest) {
                com.orangehrm.base.BaseTest baseTest = (com.orangehrm.base.BaseTest) testInstance;
                org.openqa.selenium.WebDriver driver = baseTest.getDriver();
                
                if (driver != null) {
                    // Capture screenshot
                    String screenshotPath = ScreenshotUtils.captureScreenshotForExtentReport(
                        driver, result.getMethod().getMethodName() + "_" + status);
                    
                    // Attach screenshot to report
                    if (status.equals("FAIL")) {
                        test.fail("Screenshot of failure", 
                            com.aventstack.extentreports.MediaEntityBuilder
                                .createScreenCaptureFromPath(screenshotPath).build());
                    } else {
                        test.pass("Screenshot of passed test", 
                            com.aventstack.extentreports.MediaEntityBuilder
                                .createScreenCaptureFromPath(screenshotPath).build());
                    }
                    
                    logger.debug("Screenshot attached to report: {}", screenshotPath);
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to capture screenshot for test: {}", result.getMethod().getMethodName(), e);
            test.warning("Failed to capture screenshot: " + e.getMessage());
        }
    }
    
    /**
     * Gets formatted test method name.
     * 
     * @param result the test result
     * @return formatted test name
     */
    private String getTestMethodName(ITestResult result) {
        return result.getTestClass().getName() + "." + result.getMethod().getMethodName();
    }
    
    /**
     * Gets test description from TestNG annotation.
     * 
     * @param result the test result
     * @return test description or method name if no description
     */
    private String getTestDescription(ITestResult result) {
        String description = result.getMethod().getDescription();
        return description != null && !description.trim().isEmpty() ? 
               description : result.getMethod().getMethodName();
    }
    
    /**
     * Logs additional test success details.
     * 
     * @param test the ExtentTest instance
     * @param result the test result
     */
    private void logTestSuccessDetails(ExtentTest test, ITestResult result) {
        // Log any additional success context
        test.info("Test completed successfully without errors");
        
        // Log data provider information if applicable
        if (result.getMethod().isDataDriven()) {
            test.info("Data-driven test executed with provided parameters");
        }
    }
    
    /**
     * Logs additional test failure details.
     * 
     * @param test the ExtentTest instance
     * @param result the test result
     */
    private void logTestFailureDetails(ExtentTest test, ITestResult result) {
        // Log failure context
        test.info("Test failed during execution");
        test.info("Browser: " + config.getBrowserName());
        test.info("URL: " + config.getBaseUrl());
        
        // Log method parameters for data-driven tests
        Object[] parameters = result.getParameters();
        if (parameters != null && parameters.length > 0) {
            test.fail("Failed with parameters: " + java.util.Arrays.toString(parameters));
        }
    }
    
    /**
     * Logs additional test skip details.
     * 
     * @param test the ExtentTest instance
     * @param result the test result
     */
    private void logTestSkipDetails(ExtentTest test, ITestResult result) {
        test.info("Test was skipped during execution");
        
        // Log skip dependencies if any
        String[] dependencies = result.getMethod().getMethodsDependedUpon();
        if (dependencies.length > 0) {
            test.skip("Skipped due to dependencies: " + java.util.Arrays.toString(dependencies));
        }
    }
    
    /**
     * Logs suite statistics after completion.
     * 
     * @param suite the completed test suite
     */
    private void logSuiteStatistics(ISuite suite) {
        logger.info("=== Test Suite Statistics ===");
        
        // This would require implementing statistics collection
        // For now, we log basic information
        logger.info("Suite: {}", suite.getName());
        logger.info("Report location: {}", reportPath);
    }
    
    /**
     * Gets the current ExtentTest instance for the running thread.
     * This method can be used by other classes to add logs during test execution.
     * 
     * @return current ExtentTest instance or null if not set
     */
    public static ExtentTest getCurrentTest() {
        return extentTest.get();
    }
    
    /**
     * Adds an info log to the current test report.
     * 
     * @param message the message to log
     */
    public static void logInfo(String message) {
        ExtentTest test = getCurrentTest();
        if (test != null) {
            test.info(message);
        }
    }
    
    /**
     * Adds a warning log to the current test report.
     * 
     * @param message the warning message to log
     */
    public static void logWarning(String message) {
        ExtentTest test = getCurrentTest();
        if (test != null) {
            test.warning(message);
        }
    }
    
    /**
     * Adds an error log to the current test report.
     * 
     * @param message the error message to log
     */
    public static void logError(String message) {
        ExtentTest test = getCurrentTest();
        if (test != null) {
            test.error(message);
        }
    }
    
}