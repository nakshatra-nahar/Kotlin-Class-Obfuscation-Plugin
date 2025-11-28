# Testing Guide

## Running Tests

### Unit Tests (No IntelliJ Framework Required)

Run unit tests via Gradle:
```bash
./gradlew test --tests "util.*" \
               --tests "obfuscation.SimpleObfuscationTest" \
               --tests "obfuscation.ObfuscationScopeTest" \
               --tests "obfuscation.ConflictResolutionTest" \
               --tests "obfuscation.ObfuscationTargetFinderTest"
```

Or use the provided script:
```bash
./run-unit-tests.sh
```

### Integration Tests (Require IntelliJ IDE)

Integration tests use `LightJavaCodeInsightFixtureTestCase` and must be run from within IntelliJ IDEA:

1. Open the project in IntelliJ IDEA
2. Right-click on `src/test/kotlin/obfuscation/AllTestCasesTest.kt`
3. Select "Run 'AllTestCasesTest'"

**Note:** These tests will fail when run via Gradle due to IntelliJ test framework requirements. This is expected behavior.

## Test Files

- **PlaceholderNameGeneratorTest** - Name sequence generation (4 tests)
- **ObfuscationScopeTest** - Scope management (5 tests)
- **ConflictResolutionTest** - Conflict avoidance (5 tests)
- **SimpleObfuscationTest** - Basic initialization (4 tests)
- **AllTestCasesTest** - All 15 test cases from TEST_CASES.md (15 tests)
- **ObfuscationIntegrationTest** - Additional integration tests (8 tests)

## Manual Testing

For manual verification, use the test cases in `ALL_TEST_CASES_INPUT.kt`:
1. Copy a test case code
2. Run the plugin in sandbox: `./gradlew runIde`
3. Obfuscate the class and verify the output

## Viewing Test Results

- **HTML Report:** `build/reports/tests/test/index.html`
- **In IntelliJ:** View → Tool Windows → Run

