package zs.demo.mobile

import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile
import com.kms.katalon.core.mobile.keyword.internal.MobileDriverFactory
import io.appium.java_client.android.AndroidDriver
import io.appium.java_client.ios.IOSDriver
import org.openqa.selenium.remote.DesiredCapabilities

class MobileAppLauncher {

	// ============ CONSTANTES ============
	private static final int CONNECTION_TIMEOUT = 5000
	private static final int READ_TIMEOUT = 5000
	private static final int CLOSE_RETRY_COUNT = 3
	private static final int CLOSE_DELAY_MS = 2000

	// ============ MÉTODOS PÚBLICOS ============
	
	static void start(Map data) {
		String executionType = safe(data.executionType)

		if (executionType != 'LOCAL_APPIUM_JSON') {
			throw new RuntimeException("executionType no soportado: ${executionType}. Usa LOCAL_APPIUM_JSON.")
		}

		String platform = safe(data.platformName) ?: safe(data.platform)

		if (platform.equalsIgnoreCase('Android')) {
			startAndroid(data)
			return
		}

		if (platform.equalsIgnoreCase('iOS')) {
			startIos(data)
			return
		}

		throw new RuntimeException("platformName/platform no soportado: ${platform}")
	}

	static void stop() {
		// Cerrar aplicación primero
		closeApplicationSafely()
		
		// Cerrar driver
		closeDriverSafely()
	}
	
	/**
	 * Cierra la aplicación de forma forzada y garantizada
	 * @param data Mapa con los datos de la prueba (necesario para iOS)
	 */
	static void closeApp(Map data) {
		println "[MOBILE] ========== INICIANDO CIERRE DE APLICACIÓN =========="
		
		// Estrategia 1: Cerrar aplicación específica por plataforma
		closePlatformSpecificApp(data)
		
		// Estrategia 2: Cerrar con Mobile.closeApplication()
		closeApplicationSafely()
		
		// Estrategia 3: Cerrar driver
		closeDriverSafely()
		
		// Estrategia 4: Forzar cierre con comandos de sistema (iOS)
		forceCloseWithSystemCommands(data)
		
		// Esperar a que todo se cierre
		waitForClosure()
		
		println "[MOBILE] ========== CIERRE DE APLICACIÓN COMPLETADO =========="
	}
	
	/**
	 * Reinicia la aplicación (cierra y vuelve a abrir)
	 * @param data Mapa con los datos de la prueba
	 */
	static void restartApp(Map data) {
		println "[MOBILE] Reiniciando aplicación..."
		closeApp(data)
		Thread.sleep(CLOSE_DELAY_MS)
		start(data)
	}
	
	/**
	 * Verifica si la aplicación está respondiendo
	 * @return true si la app responde, false en caso contrario
	 */
	static boolean isAppRunning() {
		try {
			def driver = MobileDriverFactory.getDriver()
			return driver != null
		} catch (Throwable e) {
			return false
		}
	}

	// ============ MÉTODOS PRIVADOS DE INICIO ============
	
	private static void startAndroid(Map data) {
		String serverUrl = safe(data.serverUrl) ?: 'http://127.0.0.1:4723/'
		validateAppiumServer(serverUrl)
		validateLocalApp(safe(data['appium:app']))

		// Cerrar cualquier instancia previa
		stop()

		DesiredCapabilities caps = buildCapabilities(data)

		println "[MOBILE] ========== ANDROID APPIUM EXTERNO =========="
		println "[MOBILE] serverUrl=${serverUrl}"
		println "[MOBILE] app=${data['appium:app']}"
		println "[MOBILE] appPackage=${data['appium:appPackage']}"
		println "[MOBILE] appActivity=${data['appium:appActivity']}"

		AndroidDriver driver = new AndroidDriver(new URL(serverUrl), caps)
		MobileDriverFactory.setDriver(driver)

		waitAfterLaunch(data)

		println "[MOBILE] Driver Android registrado correctamente"
	}

	private static void startIos(Map data) {
		String serverUrl = safe(data.serverUrl) ?: 'http://127.0.0.1:4723/'
		validateAppiumServer(serverUrl)

		// Cerrar completamente cualquier instancia previa de la app
		closeApp(data)
		
		Thread.sleep(CLOSE_DELAY_MS)

		DesiredCapabilities caps = buildCapabilities(data)

		println "[MOBILE] ========== IOS APPIUM EXTERNO =========="
		println "[MOBILE] serverUrl=${serverUrl}"
		println "[MOBILE] bundleId=${data['appium:bundleId']}"
		println "[MOBILE] udid=${data['appium:udid']}"

		IOSDriver driver = new IOSDriver(new URL(serverUrl), caps)
		MobileDriverFactory.setDriver(driver)

		waitAfterLaunch(data)

		println "[MOBILE] Driver iOS registrado correctamente"
	}

	// ============ MÉTODOS DE CIERRE ============
	
	private static void closePlatformSpecificApp(Map data) {
		if (data == null) return
		
		String platform = safe(data.platformName) ?: safe(data.platform)
		
		if (platform.equalsIgnoreCase('iOS')) {
			closeIOSApp(data)
		} else if (platform.equalsIgnoreCase('Android')) {
			closeAndroidApp(data)
		}
	}
	
	private static void closeIOSApp(Map data) {
		println "[MOBILE] Cerrando aplicación iOS..."
		
		String bundleId = safe(data['appium:bundleId'])
		String udid = safe(data['appium:udid'])
		
		// Intentar cerrar por bundleId usando diferentes métodos
		if (bundleId) {
			// Método 1: idevicedebug
			if (udid) {
				try {
					String[] cmd = ["idevicedebug", "-u", udid, "kill", bundleId]
					Process process = Runtime.getRuntime().exec(cmd)
					process.waitFor()
					println "[MOBILE] App iOS cerrada con idevicedebug"
				} catch (Throwable e) {
					println "[MOBILE] idevicedebug falló: ${e.message}"
				}
			}
			
			// Método 2: Con idevicesyslog (alternativa)
			try {
				String[] cmd = ["idevicesyslog", "-u", udid, "-m", bundleId]
				Runtime.getRuntime().exec(cmd)
			} catch (Throwable ignored) {}
		}
		
		// Método 3: Cerrar con Mobile.closeApplication()
		closeApplicationSafely()
	}
	
	private static void closeAndroidApp(Map data) {
		println "[MOBILE] Cerrando aplicación Android..."
		
		String appPackage = safe(data['appium:appPackage'])
		
		if (appPackage) {
			try {
				String[] cmd = ["adb", "shell", "am", "force-stop", appPackage]
				Runtime.getRuntime().exec(cmd)
				println "[MOBILE] App Android cerrada con adb force-stop"
			} catch (Throwable e) {
				println "[MOBILE] adb force-stop falló: ${e.message}"
			}
		}
		
		closeApplicationSafely()
	}
	
	private static void closeApplicationSafely() {
		for (int i = 0; i < CLOSE_RETRY_COUNT; i++) {
			try {
				Mobile.closeApplication()
				println "[MOBILE] Mobile.closeApplication() ejecutado (intento ${i+1})"
				return
			} catch (Throwable e) {
				println "[MOBILE] Mobile.closeApplication() falló (intento ${i+1}): ${e.message}"
				if (i < CLOSE_RETRY_COUNT - 1) {
					try { Thread.sleep(500) } catch (Throwable ignored) {}
				}
			}
		}
	}
	
	private static void closeDriverSafely() {
		for (int i = 0; i < CLOSE_RETRY_COUNT; i++) {
			try {
				def driver = MobileDriverFactory.getDriver()
				if (driver != null) {
					driver.quit()
					println "[MOBILE] Driver cerrado correctamente (intento ${i+1})"
					return
				}
			} catch (Throwable e) {
				println "[MOBILE] Cierre de driver falló (intento ${i+1}): ${e.message}"
				if (i < CLOSE_RETRY_COUNT - 1) {
					try { Thread.sleep(500) } catch (Throwable ignored) {}
				}
			}
		}
	}
	
	private static void forceCloseWithSystemCommands(Map data) {
		if (data == null) return
		
		String platform = safe(data.platformName) ?: safe(data.platform)
		
		if (platform.equalsIgnoreCase('iOS')) {
			// Último recurso para iOS: matar el proceso de la app
			String bundleId = safe(data['appium:bundleId'])
			if (bundleId) {
				try {
					// Usar killall como último recurso
					String[] cmd = ["killall", bundleId]
					Runtime.getRuntime().exec(cmd)
					println "[MOBILE] killall ejecutado para ${bundleId}"
				} catch (Throwable e) {
					println "[MOBILE] killall falló: ${e.message}"
				}
			}
		} else if (platform.equalsIgnoreCase('Android')) {
			// Último recurso para Android
			try {
				String[] cmd = ["adb", "shell", "input", "keyevent", "KEYCODE_HOME"]
				Runtime.getRuntime().exec(cmd)
				println "[MOBILE] Enviado KEYCODE_HOME para Android"
			} catch (Throwable e) {
				println "[MOBILE] KEYCODE_HOME falló: ${e.message}"
			}
		}
	}
	
	private static void waitForClosure() {
		try {
			Thread.sleep(CLOSE_DELAY_MS)
			println "[MOBILE] Espera de ${CLOSE_DELAY_MS}ms completada"
		} catch (Throwable ignored) {}
	}

	// ============ MÉTODOS DE CONSTRUCCIÓN DE CAPABILITIES ============
	
	private static DesiredCapabilities buildCapabilities(Map data) {
		DesiredCapabilities caps = new DesiredCapabilities()

		data.each { k, v ->
			String key = safe(k)

			if (!key || v == null || safe(v) == '') {
				return
			}

			if (key == 'platformName' || key.startsWith('appium:')) {
				caps.setCapability(key, normalizeCapabilityValue(key, v))
			}
		}

		return caps
	}

	private static Object normalizeCapabilityValue(String key, def value) {
		String raw = safe(value)

		if (raw.equalsIgnoreCase('true')) {
			return true
		}

		if (raw.equalsIgnoreCase('false')) {
			return false
		}

		return raw
	}

	// ============ MÉTODOS DE VALIDACIÓN ============
	
	private static void validateAppiumServer(String serverUrl) {
		for (int i = 0; i < 3; i++) {
			try {
				String base = serverUrl.endsWith('/') ? serverUrl[0..-2] : serverUrl
				new URL("${base}/status").getText(connectTimeout: CONNECTION_TIMEOUT, readTimeout: READ_TIMEOUT)
				println "[MOBILE] Appium server validado en ${serverUrl}"
				return
			} catch (Throwable e) {
				println "[MOBILE] Intento ${i+1} de validar Appium server falló: ${e.message}"
				if (i < 2) {
					try { Thread.sleep(1000) } catch (Throwable ignored) {}
				}
			}
		}
		throw new RuntimeException("Appium no responde en ${serverUrl}. Ejecuta: appium --base-path /")
	}

	private static void validateLocalApp(String appPath) {
		if (!appPath) {
			throw new RuntimeException("Falta capability obligatoria: appium:app")
		}

		if (appPath.startsWith('bs://')) {
			println "[MOBILE] App en BrowserStack: ${appPath}"
			return
		}

		File file = new File(appPath)

		if (!file.exists()) {
			throw new RuntimeException("APK/APP no existe: ${appPath}")
		}
		
		println "[MOBILE] App local validada: ${appPath} (${file.length()} bytes)"
	}

	private static void waitAfterLaunch(Map data) {
		int delay = toInt(data.launchDelaySeconds, 8)

		if (delay > 0) {
			println "[MOBILE] Esperando ${delay} segundos después del launch"
			Thread.sleep(delay * 1000)
		}
	}

	// ============ MÉTODOS DE UTILIDAD ============
	
	private static int toInt(def value, int defaultValue) {
		try {
			String raw = safe(value)
			return raw ? raw.toInteger() : defaultValue
		} catch (Throwable ignored) {
			return defaultValue
		}
	}

	private static String safe(def value) {
		return value?.toString()?.trim() ?: ''
	}
}