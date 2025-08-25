package com.orangehrm.pages;

import com.orangehrm.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * LoginPage Class for OrangeHRM Automation Framework
 * 
 * This page object class represents the OrangeHRM login page and encapsulates all
 * web elements and actions related to user authentication functionality. It follows
 * the Page Object Model (POM) design pattern to provide a clean separation between
 * test logic and page-specific implementation details.
 * 
 * Key Features:
 * - Encapsulates all login page web elements and interactions
 * - Provides methods for positive and negative login scenarios
 * - Includes comprehensive validation methods for login states
 * - Supports data-driven testing with parameterized login methods
 * - Implements explicit waits for dynamic element handling
 * - Comprehensive error handling and logging for debugging
 * 
 * Page Elements:
 * - Username input field
 * - Password input field  
 * - Login button
 * - Error message container
 * - Forgot password link
 * - OrangeHRM logo
 * - Login page header
 * 
 * Business Logic:
 * - Valid user login with correct credentials
 * - Invalid login attempts with various error scenarios
 * - Empty field validation
 * - Password visibility toggle
 * - Remember me functionality (if available)
 * 
 * @author Automation Framework Team
 * @version 1.0
 * @since 2024-08-14
 */
public class LoginPage extends BasePage {
    
    private static final Logger logger = LoggerFactory.getLogger(LoginPage.class);
    
    // Web Element Locators using By locators for better maintainability
    
    // Input Fields
    private final By usernameField = By.name("username");
    private final By passwordField = By.name("password");
    
    // Buttons
    private final By loginButton = By.xpath("//button[@type='submit']");
    private final By forgotPasswordLink = By.xpath("//p[contains(text(),'Forgot your password')]");
    
    // Validation Elements  
    private final By errorMessage = By.xpath("//div[contains(@class,'alert-content-text')]");
    private final By usernameRequiredError = By.xpath("//span[text()='Required']");
    private final By passwordRequiredError = By.xpath("(//span[text()='Required'])[2]");
    
    // Page Elements
    private final By orangeHrmLogo = By.xpath("//div[@class='orangehrm-login-branding']//img");
    private final By loginPageTitle = By.xpath("//h5[text()='Login']");
    private final By loginCredentialsText = By.xpath("//div[@class='orangehrm-demo-credentials']");
    
    // Dashboard elements for successful login validation
    private final By dashboardHeader = By.xpath("//h6[text()='Dashboard']");
    private final By userDropdown = By.xpath("//span[@class='oxd-userdropdown-tab']");
    
    /**
     * Constructor for LoginPage that initializes the page with WebDriver instance.
     * 
     * @param driver the WebDriver instance to be used for page interactions
     */
    public LoginPage(WebDriver driver) {
        super(driver);
        logger.debug("LoginPage initialized successfully");
    }
    
    /**
     * Enters username in the username field.
     * Clears the field before entering new text to ensure clean state.
     * 
     * @param username the username to enter
     * @return LoginPage instance for method chaining
     * @throws RuntimeException if unable to enter username
     */
    public LoginPage enterUsername(String username) {
        logger.info("Entering username: {}", username);
        
        try {
            sendKeys(usernameField, username);
            logger.debug("Username entered successfully");
            return this;
        } catch (Exception e) {
            logger.error("Failed to enter username: {}", username, e);
            throw new RuntimeException("Unable to enter username", e);
        }
    }
    
    /**
     * Enters password in the password field.
     * Clears the field before entering new password to ensure clean state.
     * 
     * @param password the password to enter
     * @return LoginPage instance for method chaining
     * @throws RuntimeException if unable to enter password
     */
    public LoginPage enterPassword(String password) {
        logger.info("Entering password (length: {} characters)", password != null ? password.length() : 0);
        
        try {
            sendKeys(passwordField, password);
            logger.debug("Password entered successfully");
            return this;
        } catch (Exception e) {
            logger.error("Failed to enter password", e);
            throw new RuntimeException("Unable to enter password", e);
        }
    }
    
    /**
     * Clicks the login button to submit the login form.
     * Implements explicit wait to ensure button is clickable before interaction.
     * 
     * @return LoginPage instance for method chaining
     * @throws RuntimeException if unable to click login button
     */
    public LoginPage clickLoginButton() {
        logger.info("Clicking login button");
        
        try {
            click(loginButton);
            logger.debug("Login button clicked successfully");
            return this;
        } catch (Exception e) {
            logger.error("Failed to click login button", e);
            throw new RuntimeException("Unable to click login button", e);
        }
    }
    
    /**
     * Performs complete login operation with username and password.
     * This is a convenience method that combines username entry, password entry, and login button click.
     * 
     * @param username the username for login
     * @param password the password for login
     * @return LoginPage instance for method chaining
     * @throws RuntimeException if login process fails
     */
    public LoginPage login(String username, String password) {
        logger.info("Performing login with username: {}", username);
        
        try {
            enterUsername(username);
            enterPassword(password);
            clickLoginButton();
            
            // Add a small wait to allow page transition
            Thread.sleep(2000);
            
            logger.info("Login process completed");
            return this;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Login process interrupted", e);
            throw new RuntimeException("Login process interrupted", e);
        } catch (Exception e) {
            logger.error("Login process failed for username: {}", username, e);
            throw new RuntimeException("Login process failed", e);
        }
    }
    
    /**
     * Validates successful login by checking for dashboard elements.
     * Checks for the presence of dashboard header and user dropdown to confirm successful login.
     * 
     * @return true if login was successful, false otherwise
     */
    public boolean isLoginSuccessful() {
        logger.debug("Validating successful login");
        
        try {
            // Wait for dashboard elements to be visible
            boolean dashboardVisible = isElementDisplayed(dashboardHeader);
            boolean userDropdownVisible = isElementDisplayed(userDropdown);
            
            boolean loginSuccessful = dashboardVisible && userDropdownVisible;
            
            if (loginSuccessful) {
                logger.info("Login validation successful - user is logged in");
            } else {
                logger.warn("Login validation failed - user is not logged in");
            }
            
            return loginSuccessful;
            
        } catch (Exception e) {
            logger.error("Error during login validation", e);
            return false;
        }
    }
    
    /**
     * Gets the error message displayed on login failure.
     * Returns the error message text for validation in test assertions.
     * 
     * @return the error message text, or empty string if no error message is displayed
     */
    public String getErrorMessage() {
        logger.debug("Getting error message from login page");
        
        try {
            if (isElementDisplayed(errorMessage)) {
                String message = getText(errorMessage);
                logger.info("Error message retrieved: '{}'", message);
                return message;
            } else {
                logger.debug("No error message displayed");
                return "";
            }
        } catch (Exception e) {
            logger.error("Error retrieving error message", e);
            return "";
        }
    }
    
    /**
     * Checks if login error message is displayed.
     * Useful for negative test case validations.
     * 
     * @return true if error message is visible, false otherwise
     */
    public boolean isErrorMessageDisplayed() {
        boolean displayed = isElementDisplayed(errorMessage);
        logger.debug("Error message displayed status: {}", displayed);
        return displayed;
    }
    
    /**
     * Validates that required field errors are displayed for empty username and password.
     * Used in validation scenarios for empty field submissions.
     * 
     * @return true if required field errors are displayed for both username and password
     */
    public boolean areRequiredFieldErrorsDisplayed() {
        logger.debug("Checking for required field errors");
        
        try {
            boolean usernameError = isElementDisplayed(usernameRequiredError);
            boolean passwordError = isElementDisplayed(passwordRequiredError);
            
            boolean bothErrorsDisplayed = usernameError && passwordError;
            
            logger.debug("Username required error displayed: {}, Password required error displayed: {}", 
                        usernameError, passwordError);
            
            return bothErrorsDisplayed;
            
        } catch (Exception e) {
            logger.error("Error checking required field errors", e);
            return false;
        }
    }
    
    /**
     * Checks if the username required error is displayed.
     * 
     * @return true if username required error is visible, false otherwise
     */
    public boolean isUsernameRequiredErrorDisplayed() {
        boolean displayed = isElementDisplayed(usernameRequiredError);
        logger.debug("Username required error displayed: {}", displayed);
        return displayed;
    }
    
    /**
     * Checks if the password required error is displayed.
     * 
     * @return true if password required error is visible, false otherwise
     */
    public boolean isPasswordRequiredErrorDisplayed() {
        boolean displayed = isElementDisplayed(passwordRequiredError);
        logger.debug("Password required error displayed: {}", displayed);
        return displayed;
    }
    
    /**
     * Clicks on the forgot password link.
     * 
     * @return LoginPage instance for method chaining
     * @throws RuntimeException if unable to click forgot password link
     */
    public LoginPage clickForgotPasswordLink() {
        logger.info("Clicking forgot password link");
        
        try {
            click(forgotPasswordLink);
            logger.debug("Forgot password link clicked successfully");
            return this;
        } catch (Exception e) {
            logger.error("Failed to click forgot password link", e);
            throw new RuntimeException("Unable to click forgot password link", e);
        }
    }
    
    /**
     * Validates that the login page is loaded correctly.
     * Checks for presence of key page elements to confirm page load.
     * 
     * @return true if login page is loaded correctly, false otherwise
     */
    public boolean isLoginPageLoaded() {
        logger.debug("Validating login page load");
        
        try {
            boolean logoPresent = isElementDisplayed(orangeHrmLogo);
            boolean titlePresent = isElementDisplayed(loginPageTitle);
            boolean usernameFieldPresent = isElementDisplayed(usernameField);
            boolean passwordFieldPresent = isElementDisplayed(passwordField);
            boolean loginButtonPresent = isElementDisplayed(loginButton);
            
            boolean pageLoaded = logoPresent && titlePresent && usernameFieldPresent && 
                               passwordFieldPresent && loginButtonPresent;
            
            if (pageLoaded) {
                logger.info("Login page loaded successfully");
            } else {
                logger.warn("Login page not loaded properly - some elements missing");
            }
            
            return pageLoaded;
            
        } catch (Exception e) {
            logger.error("Error validating login page load", e);
            return false;
        }
    }
    
    /**
     * Gets the current page title for validation purposes.
     * 
     * @return the current page title
     */
    public String getLoginPageTitle() {
        String title = getPageTitle();
        logger.debug("Login page title: {}", title);
        return title;
    }
    
    /**
     * Gets the login credentials text displayed on the demo page.
     * This text typically shows the demo username and password.
     * 
     * @return the credentials text, or empty string if not displayed
     */
    public String getLoginCredentialsText() {
        logger.debug("Getting login credentials text");
        
        try {
            if (isElementDisplayed(loginCredentialsText)) {
                String credentialsText = getText(loginCredentialsText);
                logger.debug("Credentials text retrieved: '{}'", credentialsText);
                return credentialsText;
            } else {
                logger.debug("Credentials text not displayed");
                return "";
            }
        } catch (Exception e) {
            logger.error("Error retrieving credentials text", e);
            return "";
        }
    }
    
    /**
     * Clears the username field.
     * Useful for test scenarios that require field clearing.
     * 
     * @return LoginPage instance for method chaining
     */
    public LoginPage clearUsername() {
        logger.debug("Clearing username field");
        
        try {
            waitForElementVisible(usernameField).clear();
            logger.debug("Username field cleared successfully");
            return this;
        } catch (Exception e) {
            logger.error("Failed to clear username field", e);
            throw new RuntimeException("Unable to clear username field", e);
        }
    }
    
    /**
     * Clears the password field.
     * Useful for test scenarios that require field clearing.
     * 
     * @return LoginPage instance for method chaining
     */
    public LoginPage clearPassword() {
        logger.debug("Clearing password field");
        
        try {
            waitForElementVisible(passwordField).clear();
            logger.debug("Password field cleared successfully");
            return this;
        } catch (Exception e) {
            logger.error("Failed to clear password field", e);
            throw new RuntimeException("Unable to clear password field", e);
        }
    }
    
    /**
     * Gets the placeholder text from the username field.
     * 
     * @return the username field placeholder text
     */
    public String getUsernameFieldPlaceholder() {
        String placeholder = getAttribute(usernameField, "placeholder");
        logger.debug("Username field placeholder: {}", placeholder);
        return placeholder;
    }
    
    /**
     * Gets the placeholder text from the password field.
     * 
     * @return the password field placeholder text
     */
    public String getPasswordFieldPlaceholder() {
        String placeholder = getAttribute(passwordField, "placeholder");
        logger.debug("Password field placeholder: {}", placeholder);
        return placeholder;
    }
    
    /**
     * Checks if the login button is enabled.
     * 
     * @return true if login button is enabled, false otherwise
     */
    public boolean isLoginButtonEnabled() {
        boolean enabled = isElementEnabled(loginButton);
        logger.debug("Login button enabled status: {}", enabled);
        return enabled;
    }
    
}