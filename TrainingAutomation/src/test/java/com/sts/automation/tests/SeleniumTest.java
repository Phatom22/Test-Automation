package com.sts.automation.tests;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.sts.automation.Base.Base;
import com.sts.automation.Util.ConfigManager;
import com.sts.automation.Util.ReportListener;
import com.sts.automation.excelhandler.ExcelHandler;
import com.sts.automation.pages.SignInPage;


@Listeners(ReportListener.class)
public class SeleniumTest extends Base {


	private SignInPage signInPage;
	private ExcelHandler excelHandler;
	
	
	@BeforeClass
	public void init() throws Exception {
		signInPage = new SignInPage(getDriver());
		String excelPath = ConfigManager.getPropertyOrDefault("TestDataPath", "TestData/CreateQuote.xlsx");
		excelHandler = new ExcelHandler(excelPath, "SignInDemo", 0, 0);
	}
	
	
	
	
	@Test(priority = 1)
	public void SignIn() throws InterruptedException {
		
		String email = excelHandler.getCellValue("Valid User", "Email");
		String OTP = excelHandler.getCellValue("Valid User", "OTP");
		
		
		signInPage.signin(email, OTP);

	}
	
	@Test(priority = 2, dependsOnMethods = "SignIn")
	public void ValidateSignin() {
		
		signInPage.ValidateAccountIcon();
		
	}
	
	
	
}
