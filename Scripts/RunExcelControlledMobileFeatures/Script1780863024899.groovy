import static com.kms.katalon.core.testdata.TestDataFactory.findTestData

import com.kms.katalon.core.cucumber.keyword.CucumberBuiltinKeywords as CucumberKW
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile

import zs.demo.mobile.MobileCapabilitiesResolver
import zs.demo.mobile.MobileExecutionContext
import zs.demo.mobile.MobileExecutionQueue
import zs.demo.cucumber.CucumberReportExtractor

String dataFileName = 'TestControlMobile'

CucumberKW.GLUE = ['stepDefinitions']

def controlData = findTestData(dataFileName)
int totalRows = controlData.getRowNumbers()

KeywordUtil.logInfo("Iniciando ejecución Mobile controlada por Excel: ${dataFileName}")
KeywordUtil.logInfo("Total de filas detectadas por Katalon: ${totalRows}")

boolean hasFailure = false
MobileExecutionQueue.clear()

for (int row = 1; row <= totalRows; row++) {

	String execute = value(controlData, 'execute', row)
	String featurePath = value(controlData, 'featurePath', row)
	String tagValue = value(controlData, 'tags', row)

	if (!execute && !featurePath && !tagValue) {
		KeywordUtil.logInfo("Fila ${row} vacía. Se omite.")
		continue
	}

	if (execute != '1') {
		KeywordUtil.logInfo("Fila ${row} omitida porque execute=${execute}")
		continue
	}

	Map data = rowData(controlData, row)

	data.row = row.toString()
	data.featurePath = featurePath
	data.tags = tagValue

	if (!data.caseId || !featurePath || !tagValue || !data.capabilitiesJsonPath) {
		hasFailure = true
		KeywordUtil.logInfo("Fila ${row} inválida: caseId, featurePath, tags o capabilitiesJsonPath vacío")
		continue
	}

	try {
		Map mobileCaps = MobileCapabilitiesResolver.resolve(data.capabilitiesJsonPath, data)
		data.putAll(mobileCaps)
	} catch (Throwable capEx) {
		hasFailure = true
		KeywordUtil.logInfo("Fila ${row} inválida por capabilities JSON: ${capEx.message}")
		continue
	}

	MobileExecutionContext.start(data)

	KeywordUtil.logInfo("========================================")
	KeywordUtil.logInfo("Ejecutando Mobile fila ${row}")
	KeywordUtil.logInfo("CaseId: ${data.caseId}")
	KeywordUtil.logInfo("TestName: ${data.testName}")
	KeywordUtil.logInfo("Feature: ${featurePath}")
	KeywordUtil.logInfo("Tag: ${tagValue}")
	KeywordUtil.logInfo("CapabilitiesJsonPath: ${data.capabilitiesJsonPath}")
	KeywordUtil.logInfo("Platform: ${data.platformName ?: data.platform ?: '-'}")
	KeywordUtil.logInfo("AppPath/App: ${data.app ?: data.appPath ?: '-'}")
	KeywordUtil.logInfo("========================================")

	long start = System.currentTimeMillis()
	String status = 'PASSED'
	String errorMessage = ''
	String errorScreenshot = ''

	try {
		String[] tags = [tagValue] as String[]
		CucumberKW.runFeatureFileWithTags(featurePath, tags)

		if (MobileExecutionContext.getSteps().isEmpty()) {
			MobileExecutionContext.addPassedStep(
				'Ejecución Cucumber Mobile',
				'El escenario mobile debe ejecutarse correctamente',
				'Feature ejecutado correctamente'
			)
		}

	} catch (Throwable e) {
		status = 'FAILED'
		errorMessage = buildErrorMessage(e)
		hasFailure = true

		try {
			File dir = new File("${RunConfiguration.getProjectDir()}/Reports/mobile-error-screenshots")
			if (!dir.exists()) {
				dir.mkdirs()
			}

			String safeCaseId = data.caseId.toString().replaceAll('[^A-Za-z0-9._-]', '_')
			errorScreenshot = "${dir.absolutePath}/${safeCaseId}_${System.currentTimeMillis()}.png"

			Mobile.takeScreenshot(errorScreenshot)
			KeywordUtil.logInfo("Screenshot de error mobile guardado: ${errorScreenshot}")
		} catch (Throwable ssEx) {
			KeywordUtil.logInfo("No se pudo tomar screenshot mobile de error: ${ssEx.message}")
		}

		if (MobileExecutionContext.getSteps().isEmpty()) {
			MobileExecutionContext.addFailedStep(
				'Error técnico en ejecución Mobile',
				'El feature mobile debe ejecutarse sin errores',
				errorMessage
			)
		}

		KeywordUtil.logInfo("Fila ${row} falló:")
		KeywordUtil.logInfo(errorMessage)

	} finally {
		long end = System.currentTimeMillis()

		try {
			zs.demo.mobile.MobileAppLauncher.closeApp(data)
		} catch (Throwable ignored) {
		}

		def cucumberReport = CucumberReportExtractor.extractLatest(featurePath, tagValue)

		MobileExecutionQueue.add([
			data           : MobileExecutionContext.getData(),
			steps          : MobileExecutionContext.getSteps(),
			status         : status,
			error          : errorMessage,
			errorScreenshot: errorScreenshot,
			stepScreenshots: MobileExecutionContext.getStepScreenshots(),
			cucumberReport : cucumberReport,
			startMillis    : start,
			endMillis      : end,
			durationMs     : end - start
		])

		MobileExecutionContext.clear()
	}
}

if (hasFailure) {
	KeywordUtil.logInfo('Ejecución Mobile controlada por Excel finalizada con casos fallidos.')
} else {
	KeywordUtil.markPassed('Ejecución Mobile controlada por Excel finalizada correctamente')
}

Map rowData(def testData, int row) {
	Map data = [:]

	try {
		List<String> columns = testData.getColumnNames()

		columns.each { String column ->
			data[column] = value(testData, column, row)
		}

		return data

	} catch (Throwable e) {
		throw new RuntimeException("No se pudieron leer las columnas del DataFile Mobile en fila ${row}: ${e.message}", e)
	}
}

String value(def testData, String column, int row) {
	try {
		return testData.getValue(column, row)?.toString()?.trim() ?: ''
	} catch (Throwable ignored) {
		return ''
	}
}

String buildErrorMessage(Throwable e) {
	Throwable root = e

	while (root?.cause != null) {
		root = root.cause
	}

	StringWriter sw = new StringWriter()
	PrintWriter pw = new PrintWriter(sw)
	root.printStackTrace(pw)

	return """
Exception Type:
${root.getClass().getName()}

Message:
${root.message ?: ''}

Stack Trace:
${sw.toString()}
""".trim()
}