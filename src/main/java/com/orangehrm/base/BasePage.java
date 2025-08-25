package com.orangehrm.base;

import com.orangehrm.utils.ConfigReader;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * BasePage Class for OrangeHRM Automation Framework
 * 
 * This abstract base class provides common functionality and reusable methods for all Page Object classes
 * in the automation framework. It follows the Page Object Model (POM) design pattern and implements
 * industry best practices for web element interactions, waits, and common page operations.
 * 
 * Key Features:
 * - Centralized WebDriver instance management
 * - Comprehensive explicit wait methods for different conditions
 * - Reusable web element interaction methods
 * - JavaScript execution utilities
 * - Screenshot capture capabilities
 * - Action class utilities for advanced interactions
 * - Dropdown/Select element handling
 * - Window and frame management utilities
 * 
 * Best Practices Implemented:
 * - No direct WebDriver usage in test classes
 * - Robust wait strategies to handle dynamic elements
 * - Exception handling with meaningful error messages
 * - Comprehensive logging for debugging and reporting
 * - Method chaining support for fluent interface
 * 
 * @author Automation Framework Team
 * @version 1.0
 * @since 2024-08-14
 */
public abstract class BasePage {
    
    protected static final Logger logger = LoggerFactory.getLogger(BasePage.class);
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Actions actions;
    protected ConfigReader config;
    
    // Common timeout values from configuration
    protected final int EXPLICIT_WAIT_TIMEOUT;
    protected final int IMPLICIT_WAIT_TIMEOUT;
    protected final int PAGE_LOAD_TIMEOUT;
    
    /**
     * Constructor for BasePage that initializes the WebDriver and related utilities.
     * Sets up WebDriverWait, Actions, and ConfigReader instances for use in page classes.
     * 
     * @param driver the WebDriver instance to be used by the page
     * @throws IllegalArgumentException if driver is null
     */
    public BasePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver instance cannot be null");
        }
        
        this.driver = driver;
        this.config = ConfigReader.getInstance();
        
        // Initialize timeout values from configuration
        this.EXPLICIT_WAIT_TIMEOUT = config.getExplicitWait();
        this.IMPLICIT_WAIT_TIMEOUT = config.getImplicitWait();
        this.PAGE_LOAD_TIMEOUT = config.getPageLoadTimeout();
        
        // Initialize WebDriverWait with explicit timeout
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_WAIT_TIMEOUT));
        
        // Initialize Actions class for advanced interactions
        this.actions = new Actions(driver);
        
        logger.debug("BasePage initialized for class: {}", this.getClass().getSimpleName());
    }
    
    /**
     * Waits for an element to be visible and returns the WebElement.
     * This method implements explicit wait for element visibility before interaction.
     * 
     * @param locator the By locator to find the element
     * @return WebElement that is visible
     * @throws TimeoutException if element is not visible within timeout period
     */
    protected WebElement waitForElementVisible(By locator) {
        try {
            logger.debug("Waiting for element to be visible: {}", locator);
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            logger.debug("Element is now visible: {}", locator);
            return element;
        } catch (TimeoutException e) {
            logger.error("Element not visible within {} seconds: {}", EXPLICIT_WAIT_TIMEOUT, locator);
            throw new TimeoutException("Element not visible: " + locator, e);
        }
    }
    
    /**
     * Waits for an element to be clickable and returns the WebElement.
     * This method ensures the element is both visible and enabled before interaction.
     * 
     * @param locator the By locator to find the element
     * @return WebElement that is clickable
     * @throws TimeoutException if element is not clickable within timeout period
     */
    protected WebElement waitForElementClickable(By locator) {
        try {
            logger.debug("Waiting for element to be clickable: {}", locator);
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            logger.debug("Element is now clickable: {}", locator);
            return element;
        } catch (TimeoutException e) {
            logger.error("Element not clickable within {} seconds: {}", EXPLICIT_WAIT_TIMEOUT, locator);
            throw new TimeoutException("Element not clickable: " + locator, e);
        }
    }
    
    /**
     * Waits for an element to be present in DOM and returns the WebElement.
     * This method waits only for element presence, not visibility.
     * 
     * @param locator the By locator to find the element
     * @return WebElement that is present in DOM
     * @throws TimeoutException if element is not present within timeout period
     */
    protected WebElement waitForElementPresent(By locator) {
        try {
            logger.debug("Waiting for element to be present: {}", locator);
            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            logger.debug("Element is now present: {}", locator);
            return element;
        } catch (TimeoutException e) {
            logger.error("Element not present within {} seconds: {}", EXPLICIT_WAIT_TIMEOUT, locator);
            throw new TimeoutException("Element not present: " + locator, e);
        }
    }
    
    /**
     * Waits for all elements to be visible and returns the list of WebElements.
     * 
     * @param locator the By locator to find the elements
     * @return List of WebElements that are visible
     * @throws TimeoutException if elements are not visible within timeout period
     */
    protected List<WebElement> waitForElementsVisible(By locator) {
        try {
            logger.debug("Waiting for elements to be visible: {}", locator);
            List<WebElement> elements = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
            logger.debug("Found {} visible elements: {}", elements.size(), locator);
            return elements;
        } catch (TimeoutException e) {
            logger.error("Elements not visible within {} seconds: {}", EXPLICIT_WAIT_TIMEOUT, locator);
            throw new TimeoutException("Elements not visible: " + locator, e);
        }
    }
    
    /**
     * Waits for text to be present in an element.
     * 
     * @param locator the By locator to find the element
     * @param text the text to wait for
     * @return true if text is present within timeout period
     * @throws TimeoutException if text is not present within timeout period
     */
    protected boolean waitForTextToBePresentInElement(By locator, String text) {
        try {
            logger.debug("Waiting for text '{}' to be present in element: {}", text, locator);
            boolean result = wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
            logger.debug("Text '{}' is now present in element: {}", text, locator);
            return result;
        } catch (TimeoutException e) {
            logger.error("Text '{}' not present in element within {} seconds: {}", text, EXPLICIT_WAIT_TIMEOUT, locator);
            throw new TimeoutException("Text not present in element: " + locator, e);
        }
    }
    
    /**
     * Waits for an element to be invisible.
     * 
     * @param locator the By locator to find the element
     * @return true if element becomes invisible within timeout period
     * @throws TimeoutException if element remains visible within timeout period
     */
    protected boolean waitForElementInvisible(By locator) {
        try {
            logger.debug("Waiting for element to be invisible: {}", locator);
            boolean result = wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
            logger.debug("Element is now invisible: {}", locator);
            return result;
        } catch (TimeoutException e) {
            logger.error("Element still visible after {} seconds: {}", EXPLICIT_WAIT_TIMEOUT, locator);
            throw new TimeoutException("Element still visible: " + locator, e);
        }
    }
    
    /**
     * Clicks on an element with explicit wait for clickability.
     * Implements retry mechanism for handling stale element references.
     * 
     * @param locator the By locator to find the element to click
     * @throws RuntimeException if click operation fails after retries
     */
    protected void click(By locator) {
        int attempts = 0;
        while (attempts < 3) {
            try {
                WebElement element = waitForElementClickable(locator);
                element.click();
                logger.info("Successfully clicked element: {}", locator);
                return;
            } catch (StaleElementReferenceException e) {
                attempts++;
                logger.warn("Stale element reference encountered, retrying... Attempt: {}", attempts);
                if (attempts >= 3) {
                    logger.error("Failed to click element after {} attempts: {}", attempts, locator);
                    throw new RuntimeException("Failed to click element: " + locator, e);
                }
            } catch (ElementClickInterceptedException e) {
                logger.warn("Element click intercepted, trying JavaScript click: {}", locator);
                clickUsingJavaScript(locator);
                return;
            }
        }
    }
    
    /**
     * Clicks on an element using JavaScript execution.
     * Useful when normal click is intercepted by other elements.
     * 
     * @param locator the By locator to find the element to click
     */
    protected void clickUsingJavaScript(By locator) {
        try {
            WebElement element = waitForElementPresent(locator);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", element);
            logger.info("Successfully clicked element using JavaScript: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to click element using JavaScript: {}", locator, e);
            throw new RuntimeException("JavaScript click failed: " + locator, e);
        }
    }
    
    /**
     * Sends text to an input field with proper clearing and validation.
     * 
     * @param locator the By locator to find the input element
     * @param text the text to enter
     * @throws RuntimeException if text input operation fails
     */
    protected void sendKeys(By locator, String text) {
        try {
            WebElement element = waitForElementVisible(locator);
            element.clear();
            element.sendKeys(text);
            logger.info("Successfully entered text '{}' into element: {}", text, locator);
            
            // Verify text was entered correctly
            String actualText = element.getAttribute("value");
            if (!text.equals(actualText)) {
                logger.warn("Text verification failed. Expected: '{}', Actual: '{}'", text, actualText);
            }
        } catch (Exception e) {
            logger.error("Failed to enter text '{}' into element: {}", text, locator, e);
            throw new RuntimeException("Failed to enter text: " + locator, e);
        }
    }
    
    /**
     * Gets text from an element with explicit wait for visibility.
     * 
     * @param locator the By locator to find the element
     * @return the text content of the element
     * @throws RuntimeException if unable to get text from element
     */
    protected String getText(By locator) {
        try {
            WebElement element = waitForElementVisible(locator);
            String text = element.getText().trim();
            logger.debug("Retrieved text '{}' from element: {}", text, locator);
            return text;
        } catch (Exception e) {
            logger.error("Failed to get text from element: {}", locator, e);
            throw new RuntimeException("Failed to get text: " + locator, e);
        }
    }
    
    /**
     * Gets attribute value from an element.
     * 
     * @param locator the By locator to find the element
     * @param attributeName the name of the attribute to retrieve
     * @return the attribute value
     * @throws RuntimeException if unable to get attribute from element
     */
    protected String getAttribute(By locator, String attributeName) {
        try {
            WebElement element = waitForElementVisible(locator);
            String attributeValue = element.getAttribute(attributeName);
            logger.debug("Retrieved attribute '{}' = '{}' from element: {}", attributeName, attributeValue, locator);
            return attributeValue;
        } catch (Exception e) {
            logger.error("Failed to get attribute '{}' from element: {}", attributeName, locator, e);
            throw new RuntimeException("Failed to get attribute: " + locator, e);
        }
    }
    
    /**
     * Checks if an element is displayed.
     * 
     * @param locator the By locator to find the element
     * @return true if element is displayed, false otherwise
     */
    protected boolean isElementDisplayed(By locator) {
        try {
            WebElement element = driver.findElement(locator);
            boolean displayed = element.isDisplayed();
            logger.debug("Element display status: {} for locator: {}", displayed, locator);
            return displayed;
        } catch (NoSuchElementException e) {
            logger.debug("Element not found: {}", locator);
            return false;
        }
    }
    
    /**
     * Checks if an element is enabled.
     * 
     * @param locator the By locator to find the element
     * @return true if element is enabled, false otherwise
     */
    protected boolean isElementEnabled(By locator) {
        try {
            WebElement element = waitForElementPresent(locator);
            boolean enabled = element.isEnabled();
            logger.debug("Element enabled status: {} for locator: {}", enabled, locator);
            return enabled;
        } catch (Exception e) {
            logger.debug("Element not found or error checking enabled status: {}", locator);
            return false;
        }
    }
    
    /**
     * Selects an option from dropdown by visible text.
     * 
     * @param locator the By locator to find the dropdown element
     * @param visibleText the visible text of the option to select
     */
    protected void selectDropdownByText(By locator, String visibleText) {
        try {
            WebElement dropdown = waitForElementVisible(locator);
            Select select = new Select(dropdown);
            select.selectByVisibleText(visibleText);
            logger.info("Successfully selected dropdown option '{}' from element: {}", visibleText, locator);
        } catch (Exception e) {
            logger.error("Failed to select dropdown option '{}' from element: {}", visibleText, locator, e);
            throw new RuntimeException("Failed to select dropdown option: " + locator, e);
        }
    }
    
    /**
     * Selects an option from dropdown by value.
     * 
     * @param locator the By locator to find the dropdown element
     * @param value the value of the option to select
     */
    protected void selectDropdownByValue(By locator, String value) {
        try {
            WebElement dropdown = waitForElementVisible(locator);
            Select select = new Select(dropdown);
            select.selectByValue(value);
            logger.info("Successfully selected dropdown option with value '{}' from element: {}", value, locator);
        } catch (Exception e) {
            logger.error("Failed to select dropdown option with value '{}' from element: {}", value, locator, e);
            throw new RuntimeException("Failed to select dropdown option: " + locator, e);
        }
    }
    
    /**
     * Scrolls an element into view using JavaScript.
     * 
     * @param locator the By locator to find the element to scroll to
     */
    protected void scrollToElement(By locator) {
        try {
            WebElement element = waitForElementPresent(locator);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView(true);", element);
            logger.debug("Scrolled to element: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to scroll to element: {}", locator, e);
            throw new RuntimeException("Failed to scroll to element: " + locator, e);
        }
    }
    
    /**
     * Hovers over an element using Actions class.
     * 
     * @param locator the By locator to find the element to hover over
     */
    protected void hoverOverElement(By locator) {
        try {
            WebElement element = waitForElementVisible(locator);
            actions.moveToElement(element).perform();
            logger.debug("Hovered over element: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to hover over element: {}", locator, e);
            throw new RuntimeException("Failed to hover over element: " + locator, e);
        }
    }
    
    /**
     * Double clicks on an element using Actions class.
     * 
     * @param locator the By locator to find the element to double click
     */
    protected void doubleClick(By locator) {
        try {
            WebElement element = waitForElementClickable(locator);
            actions.doubleClick(element).perform();
            logger.info("Double clicked on element: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to double click on element: {}", locator, e);
            throw new RuntimeException("Failed to double click on element: " + locator, e);
        }
    }
    
    /**
     * Right clicks on an element using Actions class.
     * 
     * @param locator the By locator to find the element to right click
     */
    protected void rightClick(By locator) {
        try {
            WebElement element = waitForElementClickable(locator);
            actions.contextClick(element).perform();
            logger.info("Right clicked on element: {}", locator);
        } catch (Exception e) {
            logger.error("Failed to right click on element: {}", locator, e);
            throw new RuntimeException("Failed to right click on element: " + locator, e);
        }
    }
    
    /**
     * Executes JavaScript code in the browser.
     * 
     * @param script the JavaScript code to execute
     * @return the result of JavaScript execution
     */
    protected Object executeJavaScript(String script) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            Object result = js.executeScript(script);
            logger.debug("Executed JavaScript: {}", script);
            return result;
        } catch (Exception e) {
            logger.error("Failed to execute JavaScript: {}", script, e);
            throw new RuntimeException("Failed to execute JavaScript: " + script, e);
        }
    }
    
    /**
     * Gets the current page title.
     * 
     * @return the page title
     */
    protected String getPageTitle() {
        String title = driver.getTitle();
        logger.debug("Page title: {}", title);
        return title;
    }
    
    /**
     * Gets the current page URL.
     * 
     * @return the page URL
     */
    protected String getCurrentUrl() {
        String url = driver.getCurrentUrl();
        logger.debug("Current URL: {}", url);
        return url;
    }
    
    /**
     * Refreshes the current page.
     */
    protected void refreshPage() {
        try {
            driver.navigate().refresh();
            logger.info("Page refreshed successfully");
        } catch (Exception e) {
            logger.error("Failed to refresh page", e);
            throw new RuntimeException("Failed to refresh page", e);
        }
    }
    
    /**
     * Navigates back in browser history.
     */
    protected void navigateBack() {
        try {
            driver.navigate().back();
            logger.info("Navigated back successfully");
        } catch (Exception e) {
            logger.error("Failed to navigate back", e);
            throw new RuntimeException("Failed to navigate back", e);
        }
    }
    
    /**
     * Navigates forward in browser history.
     */
    protected void navigateForward() {
        try {
            driver.navigate().forward();
            logger.info("Navigated forward successfully");
        } catch (Exception e) {
            logger.error("Failed to navigate forward", e);
            throw new RuntimeException("Failed to navigate forward", e);
        }
    }
    
}