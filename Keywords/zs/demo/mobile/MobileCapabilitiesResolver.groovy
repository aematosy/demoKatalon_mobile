package zs.demo.mobile

import com.kms.katalon.core.configuration.RunConfiguration
import groovy.json.JsonSlurper

class MobileCapabilitiesResolver {

	static Map resolve(String jsonPath, Map data = [:]) {
		String path = required(jsonPath, 'capabilitiesJsonPath')
		File file = resolveFile(path)

		if (!file.exists()) {
			throw new RuntimeException("No existe capabilities JSON: ${file.absolutePath}")
		}

		Map json = new JsonSlurper().parse(file) as Map
		Map resolved = deepResolve(json, data)

		println "[MOBILE] JSON cargado: ${file.absolutePath}"
		println "[MOBILE] platform=${resolved.platformName ?: resolved.platform} app=${resolved.app ?: resolved.appPath}"

		return resolved
	}

	private static Map deepResolve(Map input, Map data) {
		Map out = [:]

		input.each { k, v ->
			if (v instanceof Map) {
				out[k] = deepResolve(v as Map, data)
			} else if (v instanceof String) {
				out[k] = resolveString(k.toString(), v.toString(), data)
			} else {
				out[k] = v
			}
		}

		return out
	}

	private static String resolveString(String key, String value, Map data) {
		String out = replaceTokens(value, data)

		if (['app', 'appPath'].contains(key) && isRelativePath(out)) {
			return new File(RunConfiguration.getProjectDir(), out).absolutePath
		}

		return out
	}

	private static boolean isRelativePath(String value) {
		if (!value) return false
		if (value.startsWith('bs://')) return false
		if (value.startsWith('http://') || value.startsWith('https://')) return false
		return !new File(value).isAbsolute()
	}

	private static File resolveFile(String path) {
		File file = new File(path)
		return file.isAbsolute() ? file : new File(RunConfiguration.getProjectDir(), path)
	}

	private static String replaceTokens(String value, Map data) {
		String out = value ?: ''

		(data ?: [:]).each { k, v ->
			out = out.replace('${' + k.toString() + '}', v?.toString() ?: '')
		}

		out = out.replace('${PROJECT_DIR}', RunConfiguration.getProjectDir())
		return out
	}

	private static String required(def value, String field) {
		String text = value?.toString()?.trim()
		if (!text) {
			throw new RuntimeException("${field} vacío.")
		}
		return text
	}
}