# Quick Start Guide

## Prerequisites

- **IntelliJ IDEA** (2023.2 or later)
- **JDK 17 or later**
- **Gradle** (automatically downloaded via Gradle Wrapper)

## Running the Plugin

### Option 1: Run in Sandbox (Recommended)

```bash
./gradlew runIde
```

This launches a new IntelliJ IDEA instance with the plugin installed.

### Option 2: Build Plugin JAR

```bash
./gradlew buildPlugin
```

The JAR will be at: `build/distributions/kotlin-class-obfuscation-plugin-1.0.0.zip`

Install it via: `File` → `Settings` → `Plugins` → `Install Plugin from Disk...`

## Testing the Plugin

1. In the sandbox IDE, create a Kotlin file with a test class
2. Place your cursor inside the class
3. Right-click → "Obfuscate Class" (or `Ctrl+Alt+O`)
4. Verify private members are renamed to `a`, `b`, `c`, etc.

See [TEST_CASES.md](TEST_CASES.md) for comprehensive test cases.

## Troubleshooting

- **JDK not found**: Set Project SDK to JDK 17+ in `File` → `Project Structure`
- **Plugin not in menu**: Ensure you're in a Kotlin file with cursor inside a class
- **Build fails**: Try `./gradlew clean buildPlugin`

