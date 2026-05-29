package com.sts.automation.locator;

import org.openqa.selenium.By;

public class SigninLocators {

	
	
	public By signInLink = By.xpath("(//div[@data-id='header-sign-in']//span[normalize-space()='Sign In']|//span[contains(@class,'sign-in-text') and normalize-space()='Sign In'])[1]");

	
	public By EmailInput = By.xpath("//input[@id='signInEmail']");

	
	public By SignInButton = By.xpath("//button[@id='signinSubmit']");
	
	public By OTPInput(String index) {
		return By.xpath("//*[@id='codeBox"+index+"']");
	}
	
	
	public By OTPSubmitButton = By.xpath("//*[@id='otpSubmit']");
	
	
	public By AccountIcon = By.xpath("//div[@class='sign-in-container']//span[text()='Account']");
	
	
	
	
	
	
	
	
}
