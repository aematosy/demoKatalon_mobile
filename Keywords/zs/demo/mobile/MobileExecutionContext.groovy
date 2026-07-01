package zs.demo.mobile

import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import internal.GlobalVariable

class MobileExecutionContext {

	private static final ThreadLocal<Map> DATA = ThreadLocal.withInitial { [:] }
	private static final ThreadLocal<List<Map>> STEPS = ThreadLocal.withInitial { [] }
	private static final ThreadLocal<List<String>> STEP_SCREENSHOTS = ThreadLocal.withInitial { [] }

	static void start(Map data) {
		DATA.set(data ?: [:])
		STEPS.set([])
		STEP_SCREENSHOTS.set([])
	}

	static Map getData() {
		return DATA.get() ?: [:]
	}

	static String get(String key) {
		return (getData()[key] ?: '').toString()
	}

	static String caseId() {
		return get('caseId')
	}

	static String testName() {
		return get('testName')
	}

	static String platform() {
		return get('platform')
	}

	static String appPath() {
		return get('appPath')
	}

	static String username() {
		return get('username')
	}

	static String password() {
		return get('password')
	}

	static String firstName() {
		return get('firstName')
	}

	static String lastName() {
		return get('lastName')
	}

	static String postalCode() {
		return get('postalCode')
	}

	static void addPassedStep(String stepName, String expectedResult, String actualResult = '') {
		addStep(stepName, expectedResult, actualResult, 'PASSED')
	}

	static void addFailedStep(String stepName, String expectedResult, String actualResult = '') {
		addStep(stepName, expectedResult, actualResult, 'FAILED')
	}

	static void addStep(String stepName, String expectedResult, String actualResult, String status) {
		String screenshot = captureStepScreenshot()

		STEPS.get() << [
			stepName      : stepName ?: '',
			expectedResult: expectedResult ?: '',
			actualResult  : actualResult ?: '',
			status        : status ?: 'PASSED',
			screenshot    : screenshot ?: ''
		]

		if (screenshot) {
			STEP_SCREENSHOTS.get() << screenshot
		}
	}

	static List<Map> getSteps() {
		return STEPS.get() ?: []
	}

	static List<String> getStepScreenshots() {
		return STEP_SCREENSHOTS.get() ?: []
	}

	static void clear() {
		DATA.remove()
		STEPS.remove()
		STEP_SCREENSHOTS.remove()
	}

	private static String captureStepScreenshot() {
		try {
			if (!"true".equalsIgnoreCase(GlobalVariable.ZS_ENABLE_INTEGRATION?.toString())) {
				return ''
			}

			String caseId = get('caseId') ?: 'NO_CASE'
			File dir = new File("${RunConfiguration.getProjectDir()}/Reports/mobile-step-screenshots/${caseId}")

			if (!dir.exists()) {
				dir.mkdirs()
			}

			String path = "${dir.absolutePath}/step_${System.currentTimeMillis()}.png"

			Mobile.takeScreenshot(path)

			File file = new File(path)
			return file.exists() ? path : ''

		} catch (Throwable ignored) {
			return ''
		}
	}
	
	static String capabilityProfile() {
		return get('capabilityProfile')
	}
	
}