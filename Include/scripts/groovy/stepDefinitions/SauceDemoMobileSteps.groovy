package stepDefinitions

import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import io.cucumber.java.en.Then
import mobile.LoginKeywords

class SauceDemoMobileSteps {

	@Given("mobile app is started")
	def mobileAppIsStarted() {
		LoginKeywords.waitForProductsScreen()
	}

	@When("mobile user logs in")
	def mobileUserLogsIn() {
		LoginKeywords.navigateToLogin()
		LoginKeywords.doLogin(null, null)
	}
	
	@When("mobile user logs in with locked user")
	def mobileUserLogsInWithLockedUser() {
		LoginKeywords.loginWithLockedUser()
	}

	@Then("mobile products screen should be displayed")
	def mobileProductsScreenShouldBeDisplayed() {
		assert LoginKeywords.isProductsScreenDisplayed()
	}
	
	@Then("mobile login error should be displayed")
	def mobileLoginErrorShouldBeDisplayed() {
		assert LoginKeywords.isLoginErrorDisplayed()
	}
}