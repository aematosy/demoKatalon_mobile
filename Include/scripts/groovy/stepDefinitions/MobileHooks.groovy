package stepDefinitions

import io.cucumber.java.Before
import io.cucumber.java.After
import io.cucumber.java.Scenario
import zs.demo.mobile.MobileAppLauncher
import zs.demo.mobile.MobileExecutionContext

class MobileHooks {

	@Before
	void beforeScenario(Scenario scenario) {
		println "[MOBILE HOOK] Before scenario: ${scenario.name}"

		Map data = MobileExecutionContext.getData()

		if (!data) {
			throw new RuntimeException("MobileExecutionContext vacío. El runner debe ejecutar MobileExecutionContext.start(data) antes del feature.")
		}

		MobileAppLauncher.start(data)
	}

	@After
	void afterScenario(Scenario scenario) {
		println "[MOBILE HOOK] After scenario: ${scenario.name}"
		// El cierre lo hace el runner en finally con MobileAppLauncher.stop()
	}
}