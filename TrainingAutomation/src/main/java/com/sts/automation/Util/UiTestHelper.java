package com.sts.automation.Util;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class UiTestHelper {
	
	
	private final WebDriver driver;
	private final WebDriverWait wait;
	
	
	public UiTestHelper(WebDriver driver ) {
		
		this.driver = driver;
		int durationSeconds = ConfigManager.getIntPropertyOrDefault("DurationSeconds", 10);
		wait = new WebDriverWait(driver, Duration.ofSeconds(durationSeconds));
		
	}
	
	
	public void Click(By element, String Name) {
		try {
			
			WebElement clickableElement = wait.until(ExpectedConditions.visibilityOfElementLocated(element));
			try {
				wait.until(ExpectedConditions.elementToBeClickable(element)).click();
			} catch (Exception clickIssue) {
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", clickableElement);
			}
			ReportUtil.logPass("✅ Clicked on " + Name + " element successfully.");
			
		}catch (Exception e) {
			
			ReportUtil.logFail("❌ Failed to click on " + Name + " element. Reason: " + e.getMessage());
			throw new AssertionError("Failed to click element: " + Name, e);
			
		}
	}
	
	
	public void isdisplayed(By element, String Name) {
		try {
			wait.until(ExpectedConditions.visibilityOfElementLocated(element));
			ReportUtil.logPass("✅ Displayed validation passed for " + Name + ".");
			
		}catch (Exception e) {
			ReportUtil.logFail("❌ Displayed validation failed for " + Name + ". Reason: " + e.getMessage());
			throw new AssertionError("Element not visible: " + Name, e);
		}
	}

	
	
	
	public void type(By element, String Name, String Text) {
		try {
			WebElement inputElement = wait.until(ExpectedConditions.visibilityOfElementLocated(element));
			inputElement.clear();
			inputElement.sendKeys(Text);
			ReportUtil.logPass("✅ Typed in " + Name + " element successfully.");
			
		}catch (Exception e) {
			ReportUtil.logFail("❌ Failed to type in " + Name + " element. Reason: " + e.getMessage());
			throw new AssertionError("Failed to type into element: " + Name, e);
		}
	}
}
