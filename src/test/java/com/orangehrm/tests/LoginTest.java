package com.orangehrm.tests;

import com.orangehrm.base.BaseTest;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.utils.ExcelUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

/**
 * LoginTest Class for OrangeHRM Automation Framework
 * 
 * This test class contains all test methods related to login functionality of the OrangeHRM application.
 * It follows TestNG framework conventions and implements data-driven testing using Excel files.
 * The class extends BaseTest to inherit common setup/teardown functionality and WebDriver management.
 * 
 * Key Features:
 * - Positive and negative login test scenarios
 * - Data-driven testing using Apache POI and Excel files
 * - TestNG groups and priorities for test organization
 * - Comprehensive assertions for test validation
 * - Integration with ExtentReports for detailed reporting
 * - Screenshot capture on test failures
 * - Retry mechanism for flaky tests
 * 
 * Test Coverage:
 * - Valid login with correct credentials
 * - Invalid login with wrong username/password
 * - Empty field validation
 * - SQL injection prevention testing
 * - Cross-browser testing support
 * - Parallel execution support
 * 
 * TestNG Groups:
 * - smoke: Critical tests that must pass
 * - regression: Full regression test suite
 * - login: Login module specific tests
 * - datadriven: Excel-based data-driven tests
 * 
 * @author Automation Framework Team
 * @version 1.0
 * @since 2024-08-14
 */
public class LoginTest extends BaseTest {
    
    private static final Logger logger = LoggerFactory.getLogger(LoginTest.class);
    
    // Test data file paths
    private static final String TEST_DATA_FILE = "src/test/resources/testdata/TestData.xlsx";
    private static final String LOGIN_SHEET = "LoginTest";
    
    /**
     * Test for valid login functionality with correct credentials.
     * This is a smoke test that verifies core login functionality.
     * 
     * Test Steps:
     * 1. Navigate to OrangeHRM login page
     * 2. Enter valid username and password
     * 3. Click login button
     * 4. Verify successful login and redirection to dashboard
     * 
     * @throws Exception if test execution fails
     */
    @Test(priority = 1, 
          groups = {"smoke", "login", "regression"}, 
          description = "Verify successful login with valid credentials")
    public void testValidLogin() {
        logger.info("Starting test: testValidLogin");
        
        try {
            // Initialize page object
            LoginPage loginPage = new LoginPage(getDriver());
            
            // Test Steps
            logger.info("Step 1: Verify login page is loaded");
            Assert.assertTrue(loginPage.isLoginPageLoaded(), 
                            "Login page should be loaded properly");
            
            logger.info("Step 2: Perform login with valid credentials");
            String username = config.getProperty("default.username", "Admin");
            String password = config.getProperty("default.password", "admin123");
            
            loginPage.login(username, password);
            
            logger.info("Step 3: Verify successful login");
            Assert.assertTrue(loginPage.isLoginSuccessful(), 
                            "User should be logged in successfully");
            
            logger.info("Test completed successfully: testValidLogin");
            
        } catch (Exception e) {
            logger.error("Test failed: testValidLogin", e);
            throw e;
        }
    }
    
    /**
     * Test for invalid login functionality with incorrect credentials.
     * Verifies that appropriate error message is displayed for invalid login attempts.
     * 
     * Test Steps:
     * 1. Navigate to OrangeHRM login page
     * 2. Enter invalid username and valid password
     * 3. Click login button
     * 4. Verify error message is displayed
     * 5. Verify user remains on login page
     * 
     * @throws Exception if test execution fails
     */
    @Test(priority = 2, 
          groups = {"login", "regression"}, 
          description = "Verify login failure with invalid credentials")
    public void testInvalidLogin() {
        logger.info("Starting test: testInvalidLogin");
        
        try {
            LoginPage loginPage = new LoginPage(getDriver());
            
            logger.info("Step 1: Verify login page is loaded");
            Assert.assertTrue(loginPage.isLoginPageLoaded(), 
                            "Login page should be loaded properly");
            
            logger.info("Step 2: Attempt login with invalid credentials");
            loginPage.login("InvalidUser", "admin123");
            
            logger.info("Step 3: Verify error message is displayed");
            Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
                            "Error message should be displayed for invalid credentials");
            
            String errorMessage = loginPage.getErrorMessage();
            Assert.assertTrue(errorMessage.contains("Invalid credentials"), 
                            "Error message should contain 'Invalid credentials'");
            
            logger.info("Step 4: Verify user remains on login page");
            Assert.assertFalse(loginPage.isLoginSuccessful(), 
                             "User should not be logged in with invalid credentials");
            
            logger.info("Test completed successfully: testInvalidLogin");
            
        } catch (Exception e) {
            logger.error("Test failed: testInvalidLogin", e);
            throw e;
        }
    }
    
    /**
     * Test for empty credentials validation.
     * Verifies that appropriate validation messages are shown when login fields are empty.
     * 
     * Test Steps:
     * 1. Navigate to OrangeHRM login page
     * 2. Leave username and password fields empty
     * 3. Click login button
     * 4. Verify required field validation messages are displayed
     * 
     * @throws Exception if test execution fails
     */
    @Test(priority = 3, 
          groups = {"login", "regression"}, 
          description = "Verify validation messages for empty login fields")
    public void testEmptyCredentials() {
        logger.info("Starting test: testEmptyCredentials");
        
        try {
            LoginPage loginPage = new LoginPage(getDriver());
            
            logger.info("Step 1: Verify login page is loaded");
            Assert.assertTrue(loginPage.isLoginPageLoaded(), 
                            "Login page should be loaded properly");
            
            logger.info("Step 2: Attempt login with empty credentials");
            loginPage.login("", "");
            
            logger.info("Step 3: Verify required field error messages are displayed");
            Assert.assertTrue(loginPage.areRequiredFieldErrorsDisplayed(), 
                            "Required field errors should be displayed for empty credentials");
            
            Assert.assertTrue(loginPage.isUsernameRequiredErrorDisplayed(), 
                            "Username required error should be displayed");
            
            Assert.assertTrue(loginPage.isPasswordRequiredErrorDisplayed(), 
                            "Password required error should be displayed");
            
            logger.info("Step 4: Verify user remains on login page");
            Assert.assertFalse(loginPage.isLoginSuccessful(), 
                             "User should not be logged in with empty credentials");
            
            logger.info("Test completed successfully: testEmptyCredentials");
            
        } catch (Exception e) {
            logger.error("Test failed: testEmptyCredentials", e);
            throw e;
        }
    }
    
    /**
     * Data-driven test for login functionality using Excel test data.
     * This test method uses TestNG DataProvider to execute multiple test scenarios
     * from Excel file with different combinations of username and password.
     * 
     * @param testCaseId the test case identifier from Excel
     * @param testScenario the test scenario description
     * @param username the username for login
     * @param password the password for login
     * @param expectedResult the expected test result
     * @param priority the test priority level
     * @param status the test status (Active/Inactive)
     * 
     * @throws Exception if test execution fails
     */
    @Test(priority = 4, 
          groups = {"datadriven", "login", "regression"}, 
          dataProvider = "loginTestData",
          description = "Data-driven login test using Excel data")
    public void testLoginWithExcelData(String testCaseId, String testScenario, 
                                     String username, String password, 
                                     String expectedResult, String priority, String status) {
        logger.info("Starting data-driven test: {} - {}", testCaseId, testScenario);
        
        try {
            // Skip inactive test cases
            if (!"Active".equalsIgnoreCase(status)) {
                logger.info("Skipping inactive test case: {}", testCaseId);
                throw new org.testng.SkipException("Test case is marked as inactive");
            }
            
            LoginPage loginPage = new LoginPage(getDriver());
            
            logger.info("Step 1: Verify login page is loaded for test case: {}", testCaseId);
            Assert.assertTrue(loginPage.isLoginPageLoaded(), 
                            "Login page should be loaded properly");
            
            logger.info("Step 2: Execute login scenario: {} with username: {}", testScenario, username);
            loginPage.login(username, password);
            
            // Add wait for page response
            Thread.sleep(2000);
            
            logger.info("Step 3: Validate expected result: {}", expectedResult);
            
            // Validate based on expected result
            if (expectedResult.toLowerCase().contains("successful")) {
                Assert.assertTrue(loginPage.isLoginSuccessful(), 
                                "Login should be successful for test case: " + testCaseId);
                logger.info("✅ Login successful validation passed for: {}", testCaseId);
                
            } else if (expectedResult.toLowerCase().contains("invalid credentials")) {
                Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
                                "Error message should be displayed for test case: " + testCaseId);
                String errorMessage = loginPage.getErrorMessage();
                Assert.assertTrue(errorMessage.toLowerCase().contains("invalid"), 
                                "Error message should indicate invalid credentials for: " + testCaseId);
                logger.info("✅ Invalid credentials validation passed for: {}", testCaseId);
                
            } else if (expectedResult.toLowerCase().contains("required field")) {
                Assert.assertTrue(loginPage.areRequiredFieldErrorsDisplayed(), 
                                "Required field errors should be displayed for test case: " + testCaseId);
                logger.info("✅ Required field validation passed for: {}", testCaseId);
            }
            
            logger.info("Test completed successfully: {} - {}", testCaseId, testScenario);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Test interrupted: {} - {}", testCaseId, testScenario, e);
            throw new RuntimeException("Test interrupted", e);
        } catch (Exception e) {
            logger.error("Test failed: {} - {}", testCaseId, testScenario, e);
            throw e;
        }
    }
    
    /**
     * TestNG DataProvider for login test data from Excel file.
     * Reads test data from LoginTest sheet in TestData.xlsx file.
     * 
     * @return Object[][] containing test data for data-driven testing
     * @throws RuntimeException if unable to read Excel data
     */
    @DataProvider(name = "loginTestData", parallel = false)
    public Object[][] getLoginTestData() {
        logger.info("Loading login test data from Excel file: {}", TEST_DATA_FILE);
        
        try {
            // Verify file exists
            if (!ExcelUtils.isFileExists(TEST_DATA_FILE)) {
                logger.error("Test data file not found: {}", TEST_DATA_FILE);
                throw new RuntimeException("Test data file not found: " + TEST_DATA_FILE);
            }
            
            // Read test data from Excel
            List<Map<String, String>> testDataList = ExcelUtils.getSheetDataAsMap(TEST_DATA_FILE, LOGIN_SHEET);
            
            if (testDataList.isEmpty()) {
                logger.error("No test data found in sheet: {}", LOGIN_SHEET);
                throw new RuntimeException("No test data found in sheet: " + LOGIN_SHEET);
            }
            
            // Convert to Object array for TestNG DataProvider
            Object[][] testData = new Object[testDataList.size()][7];
            
            for (int i = 0; i < testDataList.size(); i++) {
                Map<String, String> rowData = testDataList.get(i);
                testData[i][0] = rowData.get("TestCaseID");
                testData[i][1] = rowData.get("TestScenario"); 
                testData[i][2] = rowData.get("Username");
                testData[i][3] = rowData.get("Password");
                testData[i][4] = rowData.get("ExpectedResult");
                testData[i][5] = rowData.get("Priority");
                testData[i][6] = rowData.get("Status");
            }
            
            logger.info("Successfully loaded {} test data rows from Excel", testDataList.size());
            return testData;
            
        } catch (Exception e) {
            logger.error("Failed to load test data from Excel file", e);
            throw new RuntimeException("Failed to load test data", e);
        }
    }
    
    /**
     * Test for SQL injection prevention in login functionality.
     * Verifies that the application properly handles malicious SQL injection attempts.
     * 
     * Test Steps:
     * 1. Navigate to OrangeHRM login page
     * 2. Enter SQL injection payload in username field
     * 3. Click login button
     * 4. Verify that SQL injection is prevented and error message is shown
     * 
     * @throws Exception if test execution fails
     */
    @Test(priority = 5, 
          groups = {"security", "login", "regression"}, 
          description = "Verify SQL injection prevention in login")
    public void testSQLInjectionPrevention() {
        logger.info("Starting test: testSQLInjectionPrevention");
        
        try {
            LoginPage loginPage = new LoginPage(getDriver());
            
            logger.info("Step 1: Verify login page is loaded");
            Assert.assertTrue(loginPage.isLoginPageLoaded(), 
                            "Login page should be loaded properly");
            
            logger.info("Step 2: Attempt SQL injection in login");
            String sqlInjectionPayload = "admin' OR 1=1--";
            loginPage.login(sqlInjectionPayload, "password");
            
            logger.info("Step 3: Verify SQL injection is prevented");
            Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
                            "Error message should be displayed for SQL injection attempt");
            
            Assert.assertFalse(loginPage.isLoginSuccessful(), 
                             "SQL injection should not result in successful login");
            
            String errorMessage = loginPage.getErrorMessage();
            Assert.assertTrue(errorMessage.contains("Invalid credentials"), 
                            "Error message should indicate invalid credentials");
            
            logger.info("Test completed successfully: testSQLInjectionPrevention");
            
        } catch (Exception e) {
            logger.error("Test failed: testSQLInjectionPrevention", e);
            throw e;
        }
    }
    
    /**
     * Test for login page title validation.
     * Verifies that the login page has correct title and page elements.
     * 
     * @throws Exception if test execution fails
     */
    @Test(priority = 6, 
          groups = {"smoke", "ui", "login"}, 
          description = "Verify login page title and elements")
    public void testLoginPageElements() {
        logger.info("Starting test: testLoginPageElements");
        
        try {
            LoginPage loginPage = new LoginPage(getDriver());
            
            logger.info("Step 1: Verify page title");
            String pageTitle = loginPage.getLoginPageTitle();
            Assert.assertTrue(pageTitle.contains("OrangeHRM"), 
                            "Page title should contain 'OrangeHRM'");
            
            logger.info("Step 2: Verify login page elements are present");
            Assert.assertTrue(loginPage.isLoginPageLoaded(), 
                            "All login page elements should be present");
            
            logger.info("Step 3: Verify login button is enabled");
            Assert.assertTrue(loginPage.isLoginButtonEnabled(), 
                            "Login button should be enabled");
            
            logger.info("Test completed successfully: testLoginPageElements");
            
        } catch (Exception e) {
            logger.error("Test failed: testLoginPageElements", e);
            throw e;
        }
    }
    
}