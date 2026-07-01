package zs.demo.mobile

import com.kms.katalon.core.configuration.RunConfiguration

class MobileAppMetadataResolver {

	static Map resolveAndroid(Map data) {
		String appPath = required(data.appPath, 'appPath')
		String adb = androidSdkTool('platform-tools/adb')

		run("${adb} install -r \"${appPath}\"")

		String packageName = run("${adb} shell pm list packages | grep saucelabs")
				.replace('package:', '')
				.trim()

		if (!packageName) {
			packageName = extractPackageFromApk(appPath)
		}

		if (!packageName) {
			throw new RuntimeException("No se pudo resolver appPackage desde APK: ${appPath}")
		}

		return [
			appPath    : appPath,
			appPackage : packageName
		]
	}

	private static String extractPackageFromApk(String appPath) {
		try {
			String aapt = androidSdkTool('build-tools/34.0.0/aapt')
			String output = run("${aapt} dump badging \"${appPath}\" | grep package:")
			def matcher = output =~ /name='([^']+)'/
			return matcher ? matcher[0][1] : ''
		} catch (Throwable ignored) {
			return ''
		}
	}

	private static String androidSdkTool(String relativePath) {
		String sdk = System.getenv('ANDROID_HOME') ?: System.getenv('ANDROID_SDK_ROOT')
		if (!sdk) {
			sdk = "${System.getProperty('user.home')}/Library/Android/sdk"
		}
		return "${sdk}/${relativePath}"
	}

	private static String run(String command) {
		Process process = ['bash', '-lc', command].execute()
		process.waitFor()

		String out = process.in.text?.trim()
		String err = process.err.text?.trim()

		if (process.exitValue() != 0) {
			throw new RuntimeException("Comando falló: ${command}\n${err}")
		}

		return out
	}

	private static String required(def value, String name) {
		String text = value?.toString()?.trim()
		if (!text) {
			throw new RuntimeException("Campo obligatorio vacío: ${name}")
		}
		return text
	}
}