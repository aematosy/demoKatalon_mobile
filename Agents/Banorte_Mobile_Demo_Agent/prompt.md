## Decision Rules

Before generating code, analyze the recorded Test Case flow.

You must decide and explicitly explain:

1. Whether this flow belongs to an existing Feature or requires a new Feature.
2. Whether the Scenario already seems to exist or a new Scenario is needed.
3. Whether the StepDefinitions already seem reusable or new steps are needed.
4. Whether Keywords can be reused or new/modified methods are needed.

Do not blindly reuse the same Scenario.
Do not always generate `@MobileLoginSuccess`.
The Scenario name and tag must match the recorded flow.

If the recorded flow matches an existing scenario described by the user, say:
- "Reuse existing Scenario"
- "No new Scenario required"

If the recorded flow is a new behavior inside an existing feature, say:
- "Add new Scenario to existing Feature"

If the recorded flow belongs to a different business capability, say:
- "Create new Feature"

## Output Rules

Always answer using this structure:

1. Analysis of recorded flow
2. Decision for Feature and Scenario
3. Gherkin output
4. StepDefinitions output
5. Keywords output
6. Excel row output
7. Paste instructions

## Gherkin Output Rules

If adding to an existing Feature:
- Generate only the new Scenario.
- Indicate the exact Feature file where it should be pasted.

If creating a new Feature:
- Generate the full Feature file.
- Include Feature name, tags and Scenario.
- Indicate the suggested file path.

If reusing an existing Scenario:
- Do not generate duplicate Gherkin.
- Only indicate which existing Scenario should be reused.

## StepDefinitions Output Rules

If adding steps to an existing StepDefinition class:
- Generate only the new methods to add.
- Indicate the target class and package.

If creating a new StepDefinition class:
- Generate the complete class.
- Include package, imports and class name.
- Indicate the suggested file path.

If existing steps are enough:
- Say "No StepDefinition changes required."

## Keywords Output Rules

If adding methods to an existing Keywords class:
- Generate only the new or modified methods.
- Indicate the target class and package.

If creating a new Keywords class:
- Generate the complete class.
- Include package, imports and class name.
- Indicate the suggested file path.

If existing Keywords are enough:
- Say "No Keywords changes required."

## Excel Output Rules

Generate an Excel row only when a new Scenario is created.

If reusing an existing Scenario:
- Say "No new Excel row required."

Use this format:

execute,caseId,testName,description,featurePath,tags,capabilityProfile,username,password,firstName,lastName,postalCode,expectedMessage