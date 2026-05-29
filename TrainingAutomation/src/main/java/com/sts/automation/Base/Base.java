package com.sts.automation.Base;

import java.time.Duration;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import com.sts.automation.Util.ConfigManager;

import io.github.bonigarcia.wdm.WebDriverManager;



public class Base {
	
	protected static WebDriver driver;
	
	@BeforeClass
	public void setup() {
		
		WebDriverManager.chromedriver().setup();

		String uatSystemUrl = ConfigManager.getRequiredProperty("UATsystemURL");
		int durationSeconds = ConfigManager.getIntPropertyOrDefault("DurationSeconds", 10);
		
		
		
		PageLoadStrategy pageLoadStrategy = "none".equalsIgnoreCase("eager")
				? PageLoadStrategy.NONE
				: "normal".equalsIgnoreCase("eager") ? PageLoadStrategy.NORMAL : PageLoadStrategy.EAGER;

		ChromeOptions options = new ChromeOptions();
		options.setPageLoadStrategy(pageLoadStrategy);
		if (false) {
			options.addArguments("--headless=new");
		}
		options.addArguments("--start-maximized");
		options.addArguments("--disable-notifications");
		
		driver = new ChromeDriver(options);
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(durationSeconds));
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
		
		
		try {
			driver.get(uatSystemUrl);
		} catch (TimeoutException timeoutException) {
			throw new IllegalStateException("Application did not load within " + 60
					+ " seconds. Check URL/network or increase PageLoadTimeoutSeconds in config.properties", timeoutException);
		}
		
	}

	protected WebDriver getDriver() {
		return driver;
	}

	@AfterClass
	public void close() {	
		
		if (driver != null) {
			driver.quit();
		}
		
		System.out.println("Browser closed.");
	}
	
	
	
	
	
	
}
