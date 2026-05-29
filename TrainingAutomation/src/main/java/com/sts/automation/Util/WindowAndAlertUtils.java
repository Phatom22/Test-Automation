package com.sts.automation.Util;

import java.time.Duration;
import java.util.Set;

import org.openqa.selenium.Alert;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WindowAndAlertUtils {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public WindowAndAlertUtils(WebDriver driver, int timeoutInSeconds) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
    }

    public WindowAndAlertUtils(WebDriver driver) {
        this(driver, ConfigManager.getIntPropertyOrDefault("DurationSeconds", 10));
    }

    public void acceptAlert() {
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.accept();
        } catch (TimeoutException timeoutException) {
            throw new TimeoutException("Timed out waiting for the alert to be present.");
        } catch (Exception exception) {
            throw new RuntimeException("Exception while accepting alert: " + exception.getMessage(), exception);
        }
    }

    public void dismissAlert() {
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.dismiss();
        } catch (TimeoutException timeoutException) {
            throw new TimeoutException("Timed out waiting for the alert to be present.");
        } catch (Exception exception) {
            throw new RuntimeException("Exception while dismissing alert: " + exception.getMessage(), exception);
        }
    }

    public String getTextFromAlert() {
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            return alert.getText();
        } catch (TimeoutException timeoutException) {
            throw new TimeoutException("Timed out waiting for the alert to be present.");
        } catch (Exception exception) {
            throw new RuntimeException("Exception while getting text from alert: " + exception.getMessage(), exception);
        }
    }

    public void sendTextToPrompt(String textToSend) {
        try {
            Alert promptAlert = wait.until(ExpectedConditions.alertIsPresent());
            promptAlert.sendKeys(textToSend);
            promptAlert.accept();
        } catch (TimeoutException timeoutException) {
            throw new TimeoutException("Timed out waiting for the prompt to be present.");
        } catch (Exception exception) {
            throw new RuntimeException("Exception while sending text to prompt: " + exception.getMessage(), exception);
        }
    }

    public boolean isAlertPresent() {
        try {
            wait.until(ExpectedConditions.alertIsPresent());
            return true;
        } catch (TimeoutException timeoutException) {
            return false;
        } catch (Exception exception) {
            throw new RuntimeException("Exception while checking for alert presence: " + exception.getMessage(), exception);
        }
    }

    public void switchToMainWindow() {
        try {
            driver.switchTo().defaultContent();
        } catch (NoSuchWindowException noSuchWindowException) {
            throw new NoSuchWindowException("Main window not found: " + noSuchWindowException.getMessage(), noSuchWindowException);
        } catch (Exception exception) {
            throw new RuntimeException("Exception while switching to the main window: " + exception.getMessage(), exception);
        }
    }

    public void switchToWindow(String expectedWindowTitle) {
        Set<String> windowHandles = driver.getWindowHandles();
        for (String windowHandle : windowHandles) {
            driver.switchTo().window(windowHandle);
            if (driver.getTitle().equals(expectedWindowTitle)) {
                return;
            }
        }
        throw new NoSuchWindowException("Window with title '" + expectedWindowTitle + "' not found.");
    }

    public void switchToNewWindow() {
        String originalWindowHandle = driver.getWindowHandle();
        Set<String> allWindowHandles = driver.getWindowHandles();

        if (allWindowHandles.size() != 2) {
            throw new NoSuchWindowException("Expected exactly two window handles, but found " + allWindowHandles.size());
        }

        for (String windowHandle : allWindowHandles) {
            if (!windowHandle.equals(originalWindowHandle)) {
                driver.switchTo().window(windowHandle);
                return;
            }
        }

        throw new NoSuchWindowException("Unable to identify the newly opened window.");
    }

    public void switchToDefaultWindow(WebDriver providedDriver) {
        Set<String> windowHandles = providedDriver.getWindowHandles();
        if (windowHandles.isEmpty()) {
            throw new NoSuchWindowException("No window handles found.");
        }

        String firstWindowHandle = windowHandles.iterator().next();
        providedDriver.switchTo().window(firstWindowHandle);
    }

    public void acceptAlert(WebDriver providedDriver) {
        try {
            providedDriver.switchTo().alert().accept();
        } catch (NoAlertPresentException noAlertPresentException) {
            throw new NoAlertPresentException("No alert present: " + noAlertPresentException.getMessage(), noAlertPresentException);
        } catch (Exception exception) {
            throw new RuntimeException("Exception while accepting alert: " + exception.getMessage(), exception);
        }
    }

    public void switchToWindowByIndex(WebDriver providedDriver, int windowIndex) {
        Set<String> windowHandles = providedDriver.getWindowHandles();
        if (windowIndex < 0 || windowIndex >= windowHandles.size()) {
            throw new IllegalArgumentException("Invalid window index: " + windowIndex);
        }

        String[] handlesAsArray = windowHandles.toArray(String[]::new);
        providedDriver.switchTo().window(handlesAsArray[windowIndex]);
    }
}
