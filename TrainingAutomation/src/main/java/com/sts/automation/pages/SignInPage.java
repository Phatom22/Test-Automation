package com.sts.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.sts.automation.locator.SigninLocators;
import com.sts.automation.Util.UiTestHelper;

public class SignInPage  extends SigninLocators {
	
	protected WebDriver driver;
	private UiTestHelper helper;
	
	public SignInPage(WebDriver driver) {
		this.driver=driver;
		helper = new UiTestHelper(driver);
	}
	
	public void clickSignInLink() {

		helper.Click(signInLink, "Sign In Link ");
		
	}

	public void enterEmail(String email) {
		
		helper.type(EmailInput, "Email text field", email);

	}

	public void clickSignInButton() {

		helper.Click(SignInButton, "Sign In Button");
	}
	
	public void enterOTP(String otp) throws InterruptedException {
		Thread.sleep(2000);
		for (int i = 0; i < otp.trim().length(); i++) {
			String index = String.valueOf(i);
			helper.type(OTPInput(index), "OTP Textbox " + index, String.valueOf(otp.charAt(i)));
		}
	}
	
	
	public void clickOTPSubmitButton() {
		helper.Click(OTPSubmitButton, "OTP Submit Button");
	}
	
	public void ValidateAccountIcon() {
		helper.isdisplayed(AccountIcon, "Account Icon");
	}
	
	
	
	public void signin(String email, String otp) throws InterruptedException {
		clickSignInLink();
		enterEmail(email);
		clickSignInButton();
		enterOTP(otp);
		clickOTPSubmitButton();
	}
	
	
	

}
