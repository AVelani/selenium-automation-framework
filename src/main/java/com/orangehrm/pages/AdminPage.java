package com.orangehrm.pages;

import com.orangehrm.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * AdminPage Class for OrangeHRM Automation Framework
 * 
 * This page object class represents the OrangeHRM Admin module page and encapsulates all
 * web elements and actions related to user management functionality. The Admin module
 * allows system administrators to manage users, roles, and system configurations.
 * 
 * Key Features:
 * - User search functionality with multiple search criteria
 * - Add new user functionality with role assignment
 * - User management operations (edit, delete, activate/deactivate)
 * - Role-based access control validation
 * - Data-driven testing support for bulk user operations
 * - Comprehensive validation methods for admin operations
 * 
 * Page Elements:
 * - User search form with filters
 * - Add user button and form
 * - User list/table with pagination
 * - User role dropdown
 * - Employee name search
 * - Status dropdown (Enabled/Disabled)
 * - Action buttons (Edit, Delete)
 * 
 * Business Logic:
 * - Search users by various criteria (username, role, status)
 * - Add new users with proper role assignments
 * - Validate user creation success/failure scenarios
 * - Manage user permissions and access levels
 * - Handle pagination for large user lists
 * 
 * @author Automation Framework Team
 * @version 1.0
 * @since 2024-08-14
 */
public class AdminPage extends BasePage {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminPage.class);
    
    // Navigation Elements
    private final By adminMenuItem = By.xpath("//a[@href='/web/index.php/admin/viewAdminModule']");
    private final By pageHeader = By.xpath("//h6[text()='Admin']");
    
    // Search Section Elements
    private final By usernameSearchField = By.xpath("(//input[@class='oxd-input oxd-input--active'])[2]");
    private final By userRoleDropdown = By.xpath("(//div[@class='oxd-select-text oxd-select-text--active'])[1]");
    private final By employeeNameField = By.xpath("//input[@placeholder='Type for hints...']");
    private final By statusDropdown = By.xpath("(//div[@class='oxd-select-text oxd-select-text--active'])[2]");
    private final By searchButton = By.xpath("//button[@type='submit']");
    private final By resetButton = By.xpath("//button[contains(@class,'oxd-button--ghost')]");
    
    // Add User Section Elements
    private final By addUserButton = By.xpath("//button[contains(@class,'oxd-button--medium')]");
    private final By addUserForm = By.xpath("//form[@class='oxd-form']");
    private final By addUserRoleDropdown = By.xpath("(//div[@class='oxd-select-text oxd-select-text--active'])[1]");
    private final By addEmployeeNameField = By.xpath("//input[@placeholder='Type for hints...']");
    private final By addStatusDropdown = By.xpath("(//div[@class='oxd-select-text oxd-select-text--active'])[2]");
    private final By addUsernameField = By.xpath("(//input[@class='oxd-input oxd-input--active'])[2]");
    private final By addPasswordField = By.xpath("(//input[@type='password'])[1]");
    private final By confirmPasswordField = By.xpath("(//input[@type='password'])[2]");
    private final By saveButton = By.xpath("//button[@type='submit']");
    private final By cancelButton = By.xpath("//button[contains(@class,'oxd-button--ghost')]");
    
    // Results/List Elements
    private final By searchResultsTable = By.xpath("//div[@class='oxd-table-body']");
    private final By searchResultsRows = By.xpath("//div[@class='oxd-table-card']");
    private final By noRecordsFound = By.xpath("//span[text()='No Records Found']");
    private final By recordsFoundText = By.xpath("//span[contains(text(),'Record(s) Found')]");
    
    // Dropdown Options Elements
    private final By adminRoleOption = By.xpath("//span[text()='Admin']");
    private final By essRoleOption = By.xpath("//span[text()='ESS']");
    private final By enabledStatusOption = By.xpath("//span[text()='Enabled']");
    private final By disabledStatusOption = By.xpath("//span[text()='Disabled']");
    
    // Validation Elements
    private final By successMessage = By.xpath("//div[contains(@class,'oxd-toast-content--success')]");
    private final By errorMessage = By.xpath("//div[contains(@class,'oxd-toast-content--error')]");
    private final By requiredFieldError = By.xpath("//span[text()='Required']");
    private final By userExistsError = By.xpath("//span[text()='Username already exists']");
    
    // Action Elements in Results Table
    private final By editButton = By.xpath("//i[contains(@class,'bi-pencil-fill')]");
    private final By deleteButton = By.xpath("//i[contains(@class,'bi-trash')]");
    private final By viewButton = By.xpath("//i[contains(@class,'bi-eye-fill')]");
    
    /**
     * Constructor for AdminPage that initializes the page with WebDriver instance.
     * 
     * @param driver the WebDriver instance to be used for page interactions
     */
    public AdminPage(WebDriver driver) {
        super(driver);
        logger.debug("AdminPage initialized successfully");
    }
    
    /**
     * Navigates to the Admin module from the main menu.
     * 
     * @return AdminPage instance for method chaining
     * @throws RuntimeException if navigation fails
     */
    public AdminPage navigateToAdmin() {
        logger.info("Navigating to Admin module");
        
        try {
            click(adminMenuItem);
            waitForElementVisible(pageHeader);
            logger.info("Successfully navigated to Admin module");
            return this;
        } catch (Exception e) {
            logger.error("Failed to navigate to Admin module", e);
            throw new RuntimeException("Navigation to Admin module failed", e);
        }
    }
    
    /**
     * Searches for users using the username filter.
     * 
     * @param username the username to search for
     * @return AdminPage instance for method chaining
     * @throws RuntimeException if search operation fails
     */
    public AdminPage searchUserByUsername(String username) {
        logger.info("Searching for user by username: {}", username);
        
        try {
            sendKeys(usernameSearchField, username);
            click(searchButton);
            
            // Wait for search results to load
            Thread.sleep(2000);
            
            logger.info("User search completed for username: {}", username);
            return this;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Search operation interrupted", e);
            throw new RuntimeException("Search operation interrupted", e);
        } catch (Exception e) {
            logger.error("Failed to search user by username: {}", username, e);
            throw new RuntimeException("User search failed", e);
        }
    }
    
    /**
     * Searches for users using multiple criteria.
     * 
     * @param username the username to search for (can be null)
     * @param userRole the user role to filter by (can be null)
     * @param employeeName the employee name to search for (can be null)
     * @param status the status to filter by (can be null)
     * @return AdminPage instance for method chaining
     * @throws RuntimeException if search operation fails
     */
    public AdminPage searchUsers(String username, String userRole, String employeeName, String status) {
        logger.info("Searching users with criteria - Username: {}, Role: {}, Employee: {}, Status: {}", 
                   username, userRole, employeeName, status);
        
        try {
            // Clear existing search criteria
            resetSearch();
            
            // Enter username if provided
            if (username != null && !username.trim().isEmpty()) {
                sendKeys(usernameSearchField, username);
            }
            
            // Select user role if provided
            if (userRole != null && !userRole.trim().isEmpty()) {
                selectUserRole(userRole);
            }
            
            // Enter employee name if provided
            if (employeeName != null && !employeeName.trim().isEmpty()) {
                sendKeys(employeeNameField, employeeName);
                // Wait for autocomplete dropdown and select first option
                Thread.sleep(1000);
                // Assuming first autocomplete option is selected with Enter key
                ((WebElement) employeeNameField).sendKeys(org.openqa.selenium.Keys.ENTER);
                
            }
            
            // Select status if provided
            if (status != null && !status.trim().isEmpty()) {
                selectStatus(status);
            }
            
            // Execute search
            click(searchButton);
            
            // Wait for search results
            Thread.sleep(2000);
            
            logger.info("User search completed with multiple criteria");
            return this;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Search operation interrupted", e);
            throw new RuntimeException("Search operation interrupted", e);
        } catch (Exception e) {
            logger.error("Failed to search users with multiple criteria", e);
            throw new RuntimeException("User search failed", e);
        }
    }
    
    /**
     * Clicks the Add User button to open the add user form.
     * 
     * @return AdminPage instance for method chaining
     * @throws RuntimeException if unable to access add user form
     */
    public AdminPage clickAddUser() {
        logger.info("Clicking Add User button");
        
        try {
            click(addUserButton);
            waitForElementVisible(addUserForm);
            logger.info("Add User form opened successfully");
            return this;
        } catch (Exception e) {
            logger.error("Failed to open Add User form", e);
            throw new RuntimeException("Unable to open Add User form", e);
        }
    }
    
    /**
     * Adds a new user with all required information.
     * 
     * @param userRole the role for the new user (Admin/ESS)
     * @param employeeName the employee name to associate with the user
     * @param status the status for the new user (Enabled/Disabled)
     * @param username the username for the new user
     * @param password the password for the new user
     * @param confirmPassword the password confirmation
     * @return AdminPage instance for method chaining
     * @throws RuntimeException if user creation fails
     */
    public AdminPage addNewUser(String userRole, String employeeName, String status, 
                               String username, String password, String confirmPassword) {
        logger.info("Adding new user - Role: {}, Employee: {}, Status: {}, Username: {}", 
                   userRole, employeeName, status, username);
        
        try {
            // Open add user form
            clickAddUser();
            
            // Select user role
            selectAddUserRole(userRole);
            
            // Enter employee name
            sendKeys(addEmployeeNameField, employeeName);
            Thread.sleep(1000); // Wait for autocomplete
            // Select first autocomplete option
            click(By.xpath("//div[contains(@class,'oxd-autocomplete-option')][1]"));
            
            // Select status
            selectAddStatus(status);
            
            // Enter username
            sendKeys(addUsernameField, username);
            
            // Enter passwords
            sendKeys(addPasswordField, password);
            sendKeys(confirmPasswordField, confirmPassword);
            
            // Save the user
            click(saveButton);
            
            // Wait for operation to complete
            Thread.sleep(3000);
            
            logger.info("New user creation process completed for username: {}", username);
            return this;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Add user operation interrupted", e);
            throw new RuntimeException("Add user operation interrupted", e);
        } catch (Exception e) {
            logger.error("Failed to add new user: {}", username, e);
            throw new RuntimeException("User creation failed", e);
        }
    }
    
    /**
     * Validates if user creation was successful by checking for success message.
     * 
     * @return true if user was created successfully, false otherwise
     */
    public boolean isUserCreatedSuccessfully() {
        logger.debug("Validating user creation success");
        
        try {
            boolean successMessageDisplayed = isElementDisplayed(successMessage);
            
            if (successMessageDisplayed) {
                logger.info("User creation validation successful - success message displayed");
            } else {
                logger.warn("User creation validation failed - no success message");
            }
            
            return successMessageDisplayed;
            
        } catch (Exception e) {
            logger.error("Error during user creation validation", e);
            return false;
        }
    }
    
    /**
     * Gets the number of search results found.
     * 
     * @return the number of search results, or -1 if unable to determine
     */
    public int getSearchResultsCount() {
        logger.debug("Getting search results count");
        
        try {
            if (isElementDisplayed(noRecordsFound)) {
                logger.debug("No records found in search results");
                return 0;
            }
            
            List<WebElement> resultRows = waitForElementsVisible(searchResultsRows);
            int count = resultRows.size();
            
            logger.debug("Found {} search results", count);
            return count;
            
        } catch (Exception e) {
            logger.error("Error getting search results count", e);
            return -1;
        }
    }
    
    /**
     * Validates if search results contain the expected username.
     * 
     * @param expectedUsername the username to look for in results
     * @return true if username is found in results, false otherwise
     */
    public boolean isUsernameInSearchResults(String expectedUsername) {
        logger.debug("Checking if username '{}' is in search results", expectedUsername);
        
        try {
            if (getSearchResultsCount() == 0) {
                logger.debug("No search results to validate");
                return false;
            }
            
            // Look for username in the search results table
            By usernameInResults = By.xpath("//div[contains(text(),'" + expectedUsername + "')]");
            boolean usernameFound = isElementDisplayed(usernameInResults);
            
            logger.debug("Username '{}' found in search results: {}", expectedUsername, usernameFound);
            return usernameFound;
            
        } catch (Exception e) {
            logger.error("Error checking username in search results", e);
            return false;
        }
    }
    
    /**
     * Resets the search form to clear all search criteria.
     * 
     * @return AdminPage instance for method chaining
     */
    public AdminPage resetSearch() {
        logger.debug("Resetting search form");
        
        try {
            click(resetButton);
            Thread.sleep(1000); // Wait for form reset
            logger.debug("Search form reset successfully");
            return this;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Reset operation interrupted", e);
            throw new RuntimeException("Reset operation interrupted", e);
        } catch (Exception e) {
            logger.error("Failed to reset search form", e);
            throw new RuntimeException("Search form reset failed", e);
        }
    }
    
    /**
     * Selects user role from the search dropdown.
     * 
     * @param role the role to select (Admin/ESS)
     */
    private void selectUserRole(String role) {
        logger.debug("Selecting user role: {}", role);
        
        try {
            click(userRoleDropdown);
            Thread.sleep(500);
            
            if ("Admin".equalsIgnoreCase(role)) {
                click(adminRoleOption);
            } else if ("ESS".equalsIgnoreCase(role)) {
                click(essRoleOption);
            } else {
                throw new IllegalArgumentException("Invalid role: " + role);
            }
            
            logger.debug("User role '{}' selected successfully", role);
            
        } catch (Exception e) {
            logger.error("Failed to select user role: {}", role, e);
            throw new RuntimeException("User role selection failed", e);
        }
    }
    
    /**
     * Selects status from the search dropdown.
     * 
     * @param status the status to select (Enabled/Disabled)
     */
    private void selectStatus(String status) {
        logger.debug("Selecting status: {}", status);
        
        try {
            click(statusDropdown);
            Thread.sleep(500);
            
            if ("Enabled".equalsIgnoreCase(status)) {
                click(enabledStatusOption);
            } else if ("Disabled".equalsIgnoreCase(status)) {
                click(disabledStatusOption);
            } else {
                throw new IllegalArgumentException("Invalid status: " + status);
            }
            
            logger.debug("Status '{}' selected successfully", status);
            
        } catch (Exception e) {
            logger.error("Failed to select status: {}", status, e);
            throw new RuntimeException("Status selection failed", e);
        }
    }
    
    /**
     * Selects user role from the add user form dropdown.
     * 
     * @param role the role to select (Admin/ESS)
     */
    private void selectAddUserRole(String role) {
        logger.debug("Selecting add user role: {}", role);
        
        try {
            click(addUserRoleDropdown);
            Thread.sleep(500);
            
            if ("Admin".equalsIgnoreCase(role)) {
                click(adminRoleOption);
            } else if ("ESS".equalsIgnoreCase(role)) {
                click(essRoleOption);
            } else {
                throw new IllegalArgumentException("Invalid role: " + role);
            }
            
            logger.debug("Add user role '{}' selected successfully", role);
            
        } catch (Exception e) {
            logger.error("Failed to select add user role: {}", role, e);
            throw new RuntimeException("Add user role selection failed", e);
        }
    }
    
    /**
     * Selects status from the add user form dropdown.
     * 
     * @param status the status to select (Enabled/Disabled)
     */
    private void selectAddStatus(String status) {
        logger.debug("Selecting add user status: {}", status);
        
        try {
            click(addStatusDropdown);
            Thread.sleep(500);
            
            if ("Enabled".equalsIgnoreCase(status)) {
                click(enabledStatusOption);
            } else if ("Disabled".equalsIgnoreCase(status)) {
                click(disabledStatusOption);
            } else {
                throw new IllegalArgumentException("Invalid status: " + status);
            }
            
            logger.debug("Add user status '{}' selected successfully", status);
            
        } catch (Exception e) {
            logger.error("Failed to select add user status: {}", status, e);
            throw new RuntimeException("Add user status selection failed", e);
        }
    }
    
    /**
     * Validates that the Admin page is loaded correctly.
     * 
     * @return true if Admin page is loaded, false otherwise
     */
    public boolean isAdminPageLoaded() {
        logger.debug("Validating Admin page load");
        
        try {
            boolean headerPresent = isElementDisplayed(pageHeader);
            boolean addButtonPresent = isElementDisplayed(addUserButton);
            boolean searchButtonPresent = isElementDisplayed(searchButton);
            
            boolean pageLoaded = headerPresent && addButtonPresent && searchButtonPresent;
            
            if (pageLoaded) {
                logger.info("Admin page loaded successfully");
            } else {
                logger.warn("Admin page not loaded properly");
            }
            
            return pageLoaded;
            
        } catch (Exception e) {
            logger.error("Error validating Admin page load", e);
            return false;
        }
    }
    
    /**
     * Gets any error message displayed during user operations.
     * 
     * @return the error message text, or empty string if no error
     */
    public String getErrorMessage() {
        logger.debug("Getting error message from Admin page");
        
        try {
            if (isElementDisplayed(errorMessage)) {
                String message = getText(errorMessage);
                logger.info("Error message retrieved: '{}'", message);
                return message;
            } else if (isElementDisplayed(userExistsError)) {
                String message = getText(userExistsError);
                logger.info("User exists error retrieved: '{}'", message);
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
    
}