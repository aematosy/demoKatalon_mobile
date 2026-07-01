package mobile

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.model.FailureHandling
import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import zs.demo.mobile.MobileExecutionContext

class LoginKeywords {

	private static final int TIMEOUT = 10
	private static final int SHORT_TIMEOUT = 5
	private static final int RETRY_COUNT = 3

	// ============ ANDROID TEST OBJECTS ============
	
	private static TestObject getAndroidMenuIcon() {
		return findTestObject('Object Repository/mobile/login/menuIcon')
	}

	private static TestObject getAndroidLoginMenuItem() {
		return findTestObject('Object Repository/mobile/login/loginMenuItem')
	}

	private static TestObject getAndroidUsernameField() {
		return findTestObject('Object Repository/mobile/login/usernameField')
	}

	private static TestObject getAndroidPasswordField() {
		return findTestObject('Object Repository/mobile/login/passwordField')
	}

	private static TestObject getAndroidLoginButton() {
		return findTestObject('Object Repository/mobile/login/loginButton')
	}

	private static TestObject getAndroidProductsTitle() {
		return findTestObject('Object Repository/mobile/login/productsTitle')
	}

	// ============ iOS TEST OBJECTS ============
	
	private static TestObject getIOSMenuIcon() {
		TestObject obj = new TestObject("ios_menuIcon")
		obj.addProperty('xpath', ConditionType.EQUALS, "//XCUIElementTypeImage[@name='Menu Icons']")
		return obj
	}

	private static TestObject getIOSLoginMenuItem() {
		TestObject obj = new TestObject("ios_loginMenuItem")
		obj.addProperty('xpath', ConditionType.EQUALS, "//XCUIElementTypeButton[@name='LogOut-menu-item']")
		return obj
	}

	private static TestObject getIOSUsernameField() {
		TestObject obj = new TestObject("ios_usernameField")
		obj.addProperty('xpath', ConditionType.EQUALS, "//XCUIElementTypeTextField")
		return obj
	}

	private static TestObject getIOSPasswordField() {
		TestObject obj = new TestObject("ios_passwordField")
		obj.addProperty('xpath', ConditionType.EQUALS, "//XCUIElementTypeSecureTextField")
		return obj
	}

	private static TestObject getIOSLoginButton() {
		TestObject obj = new TestObject("ios_loginButton")
		obj.addProperty('xpath', ConditionType.EQUALS, "//XCUIElementTypeButton[@name='Login']")
		return obj
	}

	private static TestObject getIOSProductsTitle() {
		TestObject obj = new TestObject("ios_productsTitle")
		obj.addProperty('xpath', ConditionType.EQUALS, "//XCUIElementTypeStaticText[@name='Products']")
		return obj
	}
	
	private static TestObject getIOSLoginScreenTitle() {
		TestObject obj = new TestObject("ios_loginScreenTitle")
		obj.addProperty('xpath', ConditionType.EQUALS, "(//XCUIElementTypeStaticText[@name='Login'])[1]")
		return obj
	}
	
	// Botones del teclado iOS
	private static TestObject getIOSKeyboardDoneButton() {
		TestObject obj = new TestObject("ios_doneButton")
		obj.addProperty('xpath', ConditionType.EQUALS, "//XCUIElementTypeButton[@name='Done']")
		return obj
	}
	
	private static TestObject getIOSKeyboardReturnButton() {
		TestObject obj = new TestObject("ios_returnButton")
		obj.addProperty('xpath', ConditionType.EQUALS, "//XCUIElementTypeButton[@name='Return']")
		return obj
	}
	
	private static TestObject getIOSKeyboardGoButton() {
		TestObject obj = new TestObject("ios_goButton")
		obj.addProperty('xpath', ConditionType.EQUALS, "//XCUIElementTypeButton[@name='Go']")
		return obj
	}

	// ============ MÉTODOS DINÁMICOS ============
	
	private static boolean isAndroid() {
		String platform = MobileExecutionContext.get('platform') ?: MobileExecutionContext.get('platformName')
		return platform?.equalsIgnoreCase('Android')
	}
	
	private static boolean isIOS() {
		String platform = MobileExecutionContext.get('platform') ?: MobileExecutionContext.get('platformName')
		return platform?.equalsIgnoreCase('iOS')
	}
	
	private static TestObject getMenuIcon() {
		return isAndroid() ? getAndroidMenuIcon() : getIOSMenuIcon()
	}

	private static TestObject getLoginMenuItem() {
		return isAndroid() ? getAndroidLoginMenuItem() : getIOSLoginMenuItem()
	}

	private static TestObject getUsernameField() {
		return isAndroid() ? getAndroidUsernameField() : getIOSUsernameField()
	}

	private static TestObject getPasswordField() {
		return isAndroid() ? getAndroidPasswordField() : getIOSPasswordField()
	}

	private static TestObject getLoginButton() {
		return isAndroid() ? getAndroidLoginButton() : getIOSLoginButton()
	}

	private static TestObject getProductsTitle() {
		return isAndroid() ? getAndroidProductsTitle() : getIOSProductsTitle()
	}
	
	private static TestObject getLoginScreenTitle() {
		return isAndroid() ? null : getIOSLoginScreenTitle()
	}
	
	// ============ MÉTODO AVANZADO PARA CERRAR TECLADO EN iOS ============
	
	private static void dismissKeyboardIOS() {
		if (!isIOS()) return
		
		println "[iOS] Intentando cerrar teclado..."
		
		// Estrategia 1: Buscar botón "Done"
		try {
			if (Mobile.waitForElementPresent(getIOSKeyboardDoneButton(), 2, FailureHandling.OPTIONAL)) {
				Mobile.tap(getIOSKeyboardDoneButton(), 2)
				println "[iOS] Teclado cerrado con botón 'Done'"
				Mobile.delay(1)
				return
			}
		} catch (Throwable ignored) {}
		
		// Estrategia 2: Buscar botón "Return"
		try {
			if (Mobile.waitForElementPresent(getIOSKeyboardReturnButton(), 2, FailureHandling.OPTIONAL)) {
				Mobile.tap(getIOSKeyboardReturnButton(), 2)
				println "[iOS] Teclado cerrado con botón 'Return'"
				Mobile.delay(1)
				return
			}
		} catch (Throwable ignored) {}
		
		// Estrategia 3: Buscar botón "Go"
		try {
			if (Mobile.waitForElementPresent(getIOSKeyboardGoButton(), 2, FailureHandling.OPTIONAL)) {
				Mobile.tap(getIOSKeyboardGoButton(), 2)
				println "[iOS] Teclado cerrado con botón 'Go'"
				Mobile.delay(1)
				return
			}
		} catch (Throwable ignored) {}
		
		// Estrategia 4: Usar hideKeyboard nativo
		try {
			Mobile.hideKeyboard()
			println "[iOS] Teclado cerrado con hideKeyboard()"
			Mobile.delay(1)
			return
		} catch (Throwable ignored) {}
		
		// Estrategia 5: Tap en la pantalla fuera del teclado
		try {
			TestObject screenTap = new TestObject("screenTap")
			screenTap.addProperty('xpath', ConditionType.EQUALS, "//XCUIElementTypeApplication")
			Mobile.tap(screenTap, 2)
			println "[iOS] Teclado cerrado con tap en pantalla"
			Mobile.delay(1)
			return
		} catch (Throwable ignored) {}
		
		// Estrategia 6: Usar pressBack
		try {
			Mobile.pressBack()
			println "[iOS] Teclado cerrado con pressBack()"
			Mobile.delay(1)
			return
		} catch (Throwable ignored) {}
		
		println "[iOS] No se pudo cerrar el teclado, continuando..."
	}
	
	// ============ MÉTODO AVANZADO PARA TAP CON RETRY ============
	
	private static void tapWithRetry(TestObject element, String elementName) {
		for (int i = 0; i < RETRY_COUNT; i++) {
			try {
				if (Mobile.waitForElementPresent(element, SHORT_TIMEOUT, FailureHandling.OPTIONAL)) {
					Mobile.tap(element, TIMEOUT)
					println "[iOS] Tap exitoso en ${elementName} (intento ${i+1})"
					return
				}
			} catch (Throwable e) {
				println "[iOS] Tap fallido en ${elementName} (intento ${i+1}): ${e.message}"
				if (i < RETRY_COUNT - 1) {
					Mobile.delay(1)
				}
			}
		}
		throw new AssertionError("No se pudo hacer tap en ${elementName} después de ${RETRY_COUNT} intentos")
	}
	
	private static void waitForElement(TestObject element, String elementName, int timeout = TIMEOUT) {
		if (!Mobile.waitForElementPresent(element, timeout, FailureHandling.STOP_ON_FAILURE)) {
			throw new AssertionError("Elemento no encontrado: ${elementName}")
		}
	}

	// ============ ACTIONS ============
	
	static void openMenu() {
		tapWithRetry(getMenuIcon(), "Menu Icon")
		Mobile.delay(1)
		
		MobileExecutionContext.addPassedStep(
			'Abrir menú',
			'El menú lateral debe abrirse',
			'Menú abierto'
		)
	}

	static void navigateToLogin() {
		openMenu()
		tapWithRetry(getLoginMenuItem(), "Login Menu Item")
		Mobile.delay(1)
		
		waitForElement(getUsernameField(), "Username Field")
		waitForElement(getPasswordField(), "Password Field")
		
		MobileExecutionContext.addPassedStep(
			'Navegar a Login',
			'Pantalla login visible',
			'Login OK'
		)
	}

	// ============ DO LOGIN CORREGIDO ============
	
	static void doLogin(String username, String password) {
		String finalUser = username ?: (MobileExecutionContext.get('username') ?: 'bod@example.com')
		String finalPass = password ?: (MobileExecutionContext.get('password') ?: '10203040')
		
		// Limpiar campos
		try {
			Mobile.clearText(getUsernameField(), SHORT_TIMEOUT)
			Mobile.clearText(getPasswordField(), SHORT_TIMEOUT)
		} catch (Throwable ignored) {}
		
		// Ingresar usuario
		Mobile.setText(getUsernameField(), finalUser, TIMEOUT)
		
		MobileExecutionContext.addPassedStep(
			'Ingresar usuario',
			"Usuario: ${finalUser}",
			'Usuario ingresado'
		)
		
		if (isIOS()) {
			// En iOS: enviar password + ENTER (el \n ejecuta el login automáticamente)
			Mobile.sendKeys(getPasswordField(), finalPass + "\n")
			println "[iOS] Password enviado con ENTER - login ejecutado automáticamente"
		} else {
			// Android: ingresar password y hacer tap en login
			Mobile.setText(getPasswordField(), finalPass, TIMEOUT)
			dismissKeyboardIOS()
			tapWithRetry(getLoginButton(), "Login Button")
		}
		
		MobileExecutionContext.addPassedStep(
			'Ejecutar Login',
			'Login ejecutado',
			'OK'
		)
		
		// Esperar pantalla Products
		Mobile.waitForElementPresent(getProductsTitle(), TIMEOUT, FailureHandling.STOP_ON_FAILURE)
		
		MobileExecutionContext.addPassedStep(
			'Validar login exitoso',
			'Products visible',
			'Login OK'
		)
	}

	// ============ LOGIN LOCKED USER CORREGIDO ============
	
	static void loginWithLockedUser() {
		navigateToLogin()
		
		try {
			Mobile.clearText(getUsernameField(), SHORT_TIMEOUT)
			Mobile.clearText(getPasswordField(), SHORT_TIMEOUT)
		} catch (Throwable ignored) {}
		
		Mobile.setText(getUsernameField(), 'alice@example.com', TIMEOUT)
		
		MobileExecutionContext.addPassedStep(
			'Ingresar usuario locked',
			'Usuario: alice@example.com',
			'Usuario ingresado'
		)
		
		if (isIOS()) {
			// En iOS: enviar password + ENTER
			Mobile.sendKeys(getPasswordField(), '10203040' + "\n")
			println "[iOS] Password enviado con ENTER para locked user"
		} else {
			Mobile.setText(getPasswordField(), '10203040', TIMEOUT)
			dismissKeyboardIOS()
			tapWithRetry(getLoginButton(), "Login Button")
		}
		
		// Esperar mensaje de error
		TestObject error = lockedUserErrorObject()
		Mobile.waitForElementPresent(error, TIMEOUT, FailureHandling.STOP_ON_FAILURE)
		
		MobileExecutionContext.addPassedStep(
			'Login locked user',
			'Mensaje de error visible',
			'Error OK'
		)
	}

	// ============ VALIDATIONS ============
	
	static boolean isProductsScreenDisplayed() {
		boolean visible = Mobile.waitForElementPresent(getProductsTitle(), SHORT_TIMEOUT, FailureHandling.OPTIONAL)
		
		if (visible) {
			MobileExecutionContext.addPassedStep('Validar Products', 'Products visible', 'OK')
		} else {
			MobileExecutionContext.addFailedStep('Validar Products', 'Products NO visible', 'FAIL')
		}
		return visible
	}

	static boolean isLoginErrorDisplayed() {
		TestObject error = lockedUserErrorObject()
		boolean visible = Mobile.waitForElementPresent(error, SHORT_TIMEOUT, FailureHandling.OPTIONAL)
		
		if (visible) {
			MobileExecutionContext.addPassedStep('Validar error login', 'Error visible', 'OK')
		} else {
			MobileExecutionContext.addFailedStep('Validar error login', 'Error NO visible', 'FAIL')
		}
		return visible
	}

	static void waitForProductsScreen() {
		Mobile.waitForElementPresent(getProductsTitle(), TIMEOUT, FailureHandling.STOP_ON_FAILURE)
		MobileExecutionContext.addPassedStep('Esperar Products', 'Products visible', 'OK')
	}

	// ============ PRIVATE METHODS ============
	
	private static TestObject lockedUserErrorObject() {
		TestObject error = new TestObject('lockedUserErrorMessage')
		
		String xpath = isAndroid() ?
			'//*[contains(@text,"locked out") or contains(@text,"Sorry")]' :
			'//XCUIElementTypeStaticText[contains(@name,"locked out")]'
		
		error.addProperty('xpath', ConditionType.EQUALS, xpath)
		return error
	}
}