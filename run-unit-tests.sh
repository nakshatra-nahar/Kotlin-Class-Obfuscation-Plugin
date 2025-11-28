#!/bin/bash

# Script to run only unit tests that don't require IntelliJ test framework
# These tests can run via Gradle without issues

echo "Running unit tests (no IntelliJ framework required)..."
echo ""

./gradlew clean test --tests "util.PlaceholderNameGeneratorTest" \
                     --tests "obfuscation.SimpleObfuscationTest" \
                     --tests "obfuscation.ObfuscationScopeTest" \
                     --tests "obfuscation.ConflictResolutionTest" \
                     --tests "obfuscation.ObfuscationTargetFinderTest"

echo ""
echo "Unit tests completed!"
echo ""
echo "Note: Integration tests (AllTestCasesTest, ObfuscationIntegrationTest)"
echo "      require IntelliJ IDE to run properly. Run them from within IntelliJ IDEA."

