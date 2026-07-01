import com.kms.katalon.core.annotation.AfterTestSuite
import com.kms.katalon.core.annotation.BeforeTestSuite
import com.kms.katalon.core.context.TestSuiteContext

import internal.GlobalVariable
import zs.demo.ZephyrScaleService
import zs.demo.jira.JiraEvidenceService
import zs.demo.mobile.MobileExecutionQueue

class MobileZephyrEvidenceListener {

	private ZephyrScaleService zephyr
	private JiraEvidenceService jira

	@BeforeTestSuite
	def beforeSuite(TestSuiteContext suiteContext) {
		if (!enabled()) {
			println '[ZS-DEMO] Integración Zephyr/Jira desactivada'
			return
		}

		initializeServices()

		println "[ZS-DEMO] Listener Mobile inicializado correctamente"
		println "[ZS-DEMO] Suite=${suiteContext.getTestSuiteId()}"
		println "[ZS-DEMO] Proyecto=${getGlobal('ZS_PROJECT_KEY')}"
		println "[ZS-DEMO] Ciclo=${getGlobal('ZS_TEST_CYCLE_KEY')}"
	}

	@AfterTestSuite
	def afterSuite(TestSuiteContext suiteContext) {
		if (!enabled()) {
			return
		}

		List<Map> executions = MobileExecutionQueue.consumeAll()

		println "[ZS-DEMO] Total ejecuciones Mobile a publicar: ${executions.size()}"

		if (!executions) {
			println '[ZS-DEMO][WARN] No hay ejecuciones Mobile acumuladas'
			return
		}

		executions.eachWithIndex { Map item, int index ->
			publishExecution(item, index + 1)
		}

		println '[ZS-DEMO] Publicación Mobile finalizada'
	}

	private void publishExecution(Map item, int index) {
		Map data = (item?.data ?: [:]) as Map

		String caseId = safe(data.caseId)
		String testName = safe(data.testName)
		String status = normalizeStatus(safe(item.status))
		String testCaseName = buildTestCaseName(caseId, testName)
		String description = safe(data.description) ?: testCaseName

		boolean createIfMissing = getGlobal('ZS_TC_CREATE_IF_MISSING')?.equalsIgnoreCase('true')

		println ''
		println "[ZS-DEMO] =================================================="
		println "[ZS-DEMO] Publicando ejecución Mobile ${index}"
		println "[ZS-DEMO] caseId=${caseId}"
		println "[ZS-DEMO] testName=${testCaseName}"
		println "[ZS-DEMO] status=${status}"
		println "[ZS-DEMO] platform=${safe(data.platform)}"
		println "[ZS-DEMO] device=${safe(data.deviceName)}"
		println "[ZS-DEMO] steps=${(item.steps ?: []).size()}"
		println "[ZS-DEMO] =================================================="

		try {
			String testCaseKey = zephyr.findOrCreateTestCase(
				testCaseName,
				description,
				createIfMissing
			)

			Map execution = zephyr.createExecution(
				testCaseKey,
				status,
				"Ejecutado desde Katalon Mobile BDD. caseId=${caseId}, platform=${safe(data.platform)}, device=${safe(data.deviceName)}",
				item.durationMs
			)

			String executionKey = safe(execution?.key)

			String evidenceIssueKey = jira.createEvidenceIssue(
				caseId,
				description,
				executionKey,
				status,
				item.steps ?: [],
				data,
				item
			)

			Long issueId = jira.getIssueId(evidenceIssueKey)

			zephyr.linkIssueToExecution(executionKey, issueId)

			println "[ZS-DEMO] Publicación Mobile OK"
			println "[ZS-DEMO] TestCase=${testCaseKey}"
			println "[ZS-DEMO] Execution=${executionKey}"
			println "[ZS-DEMO] Evidence=${evidenceIssueKey}"

		} catch (Throwable e) {
			println "[ZS-DEMO][ERROR] No se pudo publicar Mobile caseId=${caseId}: ${e.message}"
			e.printStackTrace()
		}
	}

	private void initializeServices() {
		zephyr = new ZephyrScaleService(
			getGlobal('ZS_ZEPHYR_BASE_URL'),
			getGlobal('ZS_ZEPHYR_TOKEN'),
			getGlobal('ZS_PROJECT_KEY'),
			getGlobal('ZS_TEST_CYCLE_KEY')
		)

		jira = new JiraEvidenceService(
			getGlobal('ZS_JIRA_URL'),
			getGlobal('ZS_JIRA_USER'),
			getGlobal('ZS_JIRA_TOKEN'),
			getGlobal('ZS_PROJECT_KEY'),
			getGlobal('ZS_EVIDENCE_ISSUE_TYPE_ID')
		)

		zephyr.validateExistingCycle()
	}

	private boolean enabled() {
		return getGlobal('ZS_ENABLE_INTEGRATION')?.equalsIgnoreCase('true')
	}

	private String normalizeStatus(String status) {
		switch ((status ?: '').toUpperCase()) {
			case 'PASSED':
			case 'PASS':
				return 'PASSED'
			case 'SKIPPED':
			case 'SKIP':
				return 'SKIPPED'
			default:
				return 'FAILED'
		}
	}

	private String buildTestCaseName(String caseId, String testName) {
		String format = getGlobal('ZS_TC_NAME_FORMAT')

		if (format == 'CASE_ID_TEST_NAME' && caseId && testName) {
			return "${caseId}_${testName}"
		}

		return caseId ?: testName
	}

	private String getGlobal(String name) {
		try {
			def field = GlobalVariable.class.getField(name)
			def value = field.get(null)
			return value?.toString()?.trim() ?: ''
		} catch (Throwable ignored) {
			return ''
		}
	}

	private String safe(def value) {
		return value?.toString()?.trim() ?: ''
	}
}