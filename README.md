# Kotlin Class Obfuscation Plugin

An IntelliJ IDEA plugin that performs class-level obfuscation by renaming private properties, constructor parameters, function parameters, and local variables to short placeholder names (a, b, c, ...) while preserving code correctness.

## Features

- **Selective Obfuscation**: Only obfuscates private members, preserving public API
- **Scope Isolation**: Each class (including nested classes) gets its own independent naming sequence
- **Conflict Avoidance**: Automatically avoids naming conflicts with existing identifiers and Kotlin keywords
- **Undo Support**: All changes are wrapped in `WriteCommandAction` for full undo/redo support
- **Safe Renaming**: Uses IntelliJ's refactoring API to ensure all references are updated correctly

## How to Run the Plugin

### Prerequisites

- **IntelliJ IDEA** 2023.2 or later
- **JDK 17** or later
- **Gradle** (automatically downloaded via Gradle Wrapper)

### Option 1: Run in Sandbox (Recommended for Development)

```bash
./gradlew runIde
```

This launches a new IntelliJ IDEA instance with the plugin installed. Then:
1. Open a Kotlin file
2. Place your caret inside a Kotlin class
3. Right-click → "Obfuscate Class" (or press `Ctrl+Alt+O`)

### Option 2: Build and Install Plugin JAR

```bash
./gradlew buildPlugin
```

The plugin JAR will be at: `build/distributions/kotlin-class-obfuscation-plugin-1.0.0.zip`

Install it via:
1. `File` → `Settings` → `Plugins`
2. Click gear icon → `Install Plugin from Disk...`
3. Select the ZIP file
4. Restart IntelliJ IDEA

See [QUICKSTART.md](QUICKSTART.md) for detailed setup instructions.

## Approach

### Architecture

The plugin follows a layered architecture using IntelliJ's Platform SDK and Kotlin PSI (Program Structure Interface) API:

1. **Action Layer** (`ObfuscateClassAction`): 
   - Detects caret position in Kotlin files
   - Triggers obfuscation when user invokes the action
   - Uses `ActionUpdateThread.BGT` for proper threading

2. **Orchestration Layer** (`ClassObfuscator`): 
   - Coordinates the obfuscation process
   - Manages per-class scopes
   - Recursively processes nested classes and companion objects

3. **Analysis Layer** (`ObfuscationTargetFinder`): 
   - Identifies elements eligible for obfuscation
   - Finds private properties, constructor parameters, function parameters, and local variables
   - Collects existing identifiers to prevent conflicts

4. **Scope Management** (`ObfuscationScope`): 
   - Manages naming sequences per class
   - Tracks used names and existing identifiers
   - Generates conflict-free replacement names

5. **Execution Layer** (`RenameProcessor`): 
   - Performs actual renaming using PSI operations
   - Updates all references via `ReferencesSearch`
   - Handles string template references manually
   - Ensures PSI consistency with document commits

### Key Design Decisions

- **PSI API**: Uses Kotlin PSI (`KtClass`, `KtProperty`, `KtParameter`) for safe AST manipulation
- **WriteCommandAction**: All modifications wrapped for undo/redo support
- **Reference Search**: Uses `ReferencesSearch` to find and update references
- **String Templates**: Manual handling for string template references that `ReferencesSearch` might miss
- **Per-Class Scopes**: Each class maintains its own `ObfuscationScope` to ensure naming sequences don't conflict
- **Recursive Processing**: Nested classes and companion objects processed recursively with separate scopes

### Naming Strategy

The plugin generates names in the sequence: `a, b, c, ..., z, aa, ab, ac, ...`

- Each class starts with a fresh sequence
- Names are checked against:
  - Existing identifiers in the class scope
  - Already used names in the current obfuscation session
  - Kotlin reserved keywords

## Assumptions

The plugin makes the following assumptions about the codebase and usage:

1. **Single-File Obfuscation**: 
   - Only obfuscates elements within a single file
   - Cross-file references are not analyzed or renamed
   - Assumes private members are not accessed from other files (standard Kotlin visibility rules)

2. **Kotlin-Only**: 
   - Designed exclusively for Kotlin code
   - Java interop scenarios are not considered
   - Kotlin-specific features (data classes, companion objects, etc.) are handled

3. **Class-Level Scope**: 
   - Operates on individual classes
   - Elements outside the class (even in the same file) are not affected
   - Each class is obfuscated independently

4. **No Reflection Analysis**: 
   - Does not analyze reflection-based access patterns
   - If code uses reflection to access private members, those references may not be updated
   - Assumes standard direct references only

5. **IDE Context Required**: 
   - Requires an active IntelliJ IDEA project context
   - Cannot be used as a standalone command-line tool
   - Depends on IntelliJ's PSI and indexing systems

6. **Standard Kotlin Visibility**: 
   - Assumes standard Kotlin visibility modifiers are used correctly
   - Private members are truly private (not accessed via reflection or other mechanisms)

## Limitations

The plugin has the following limitations:

1. **Cross-File References**: 
   - Private members referenced from other files won't be updated
   - This is rare in Kotlin due to visibility rules, but edge cases exist

2. **Reflection-Based Access**: 
   - Code using reflection to access obfuscated members may break
   - Reflection calls are not analyzed or updated

3. **Annotation Parameters**: 
   - Complex annotation usage with parameter references may not be fully handled
   - Simple annotations are preserved

4. **Inline Functions**: 
   - Local variables in inline functions may have special scoping rules
   - Complex inline scenarios might not be fully handled

5. **Extension Functions**: 
   - Extension function receivers are not obfuscated (they're not class members)
   - Extension function parameters follow standard function parameter rules

6. **Lambda Parameters**: 
   - Lambda parameters may or may not be obfuscated depending on context
   - Currently handled on a case-by-case basis

7. **String Templates in Complex Contexts**: 
   - Most string template references are updated correctly
   - Very complex nested string templates might have edge cases

8. **Generated Code**: 
   - Data class component functions are generated and handled
   - Other generated code (e.g., by annotation processors) may not be fully handled

## Edge Cases Handled

The plugin explicitly handles the following edge cases:

1. **Nested Classes**: 
   - Each nested class (inner, local, anonymous) gets its own independent scope
   - Naming sequences restart for each nested class
   - Outer class properties remain accessible from inner classes

2. **Secondary Constructors**: 
   - Parameters in secondary constructors are obfuscated
   - Local variables within constructor bodies are obfuscated
   - Constructor delegation is preserved

3. **Companion Objects**: 
   - Companion object members are obfuscated with separate scope
   - Instance members and companion members use independent naming sequences
   - Nested classes within companion objects are handled recursively

4. **Data Classes**: 
   - Private constructor parameters are obfuscated
   - Public parameters are preserved (for component functions)
   - Additional properties in data class body are obfuscated

5. **Overridden Members**: 
   - Function parameters in overridden methods are NOT obfuscated (preserves API contract)
   - Local variables within overridden methods ARE obfuscated
   - Properties with `override` modifier are preserved

6. **Local Variables in Multiple Scopes**: 
   - Variables in function bodies are correctly identified as local
   - Variables in constructor bodies are correctly identified as local
   - Class-level properties are distinguished from local variables

7. **Conflict Avoidance**: 
   - Skips names that conflict with existing identifiers
   - Skips Kotlin reserved keywords
   - Skips already-used names in current obfuscation session

8. **String Templates**: 
   - Simple templates like `"$variable"` are updated
   - Complex templates like `"${variable.property}"` are updated
   - Multiple references in same template are all updated

9. **Empty Classes**: 
   - Handled gracefully without errors
   - No-op for classes with no obfuscatable members

10. **Public-Only Classes**: 
    - Classes with only public members are handled gracefully
    - No obfuscation occurs, but no errors are thrown

## Quality Validation

### Current Validation Approach

The plugin's quality is validated through multiple approaches:

#### 1. Unit Testing
- **PlaceholderNameGeneratorTest**: Verifies name sequence generation (a, b, c, ..., z, aa, ab, ...)
- **ObfuscationScopeTest**: Tests scope management and conflict detection
- **ConflictResolutionTest**: Validates conflict avoidance with existing identifiers
- **SimpleObfuscationTest**: Basic initialization and component tests

**Total: 14 unit tests** that can run independently via Gradle

#### 2. Integration Testing
- **AllTestCasesTest**: Comprehensive tests for all 15 test cases from `TEST_CASES.md`
  - Tests basic properties, constructors, functions, nested classes
  - Validates overridden members, data classes, companion objects
  - Checks edge cases: empty classes, public-only members, conflict avoidance
  - Verifies string templates and lambda parameters
- **ObfuscationIntegrationTest**: Additional integration scenarios

**Total: 23 integration tests** (require IntelliJ IDE to run)

#### 3. Manual Verification
- Test cases documented in `TEST_CASES.md` with expected inputs/outputs
- Manual testing in IDE sandbox to verify real-world behavior
- Compilation checks after obfuscation to ensure code correctness

#### 4. Validation Criteria

Each obfuscation is validated against:
- ✅ **Syntax Correctness**: Obfuscated code must be valid Kotlin
- ✅ **Compilation**: Code must compile without errors
- ✅ **Reference Integrity**: All references to renamed elements must be updated
- ✅ **Scope Isolation**: Nested classes must have independent naming sequences
- ✅ **Public API Preservation**: Public members must remain unchanged
- ✅ **Override Preservation**: Overridden members must remain unchanged

### Continuous Quality Validation (Future)

For ongoing quality assurance, the following strategies are recommended:

#### 1. Automated Testing Pipeline
```yaml
# CI/CD Pipeline (Example)
- Run unit tests on every commit
- Build plugin and run integration tests
- Validate against multiple IntelliJ versions (2023.2, 2023.3, 2024.1)
- Check for regressions in test suite
```

#### 2. Test Coverage Monitoring
- Maintain test coverage above 80%
- Track coverage trends over time
- Add tests for new features before implementation

#### 3. Compatibility Testing
- **IntelliJ Version Matrix**: Test against multiple IntelliJ versions
- **Kotlin Version Compatibility**: Ensure compatibility with different Kotlin compiler versions
- **Platform Testing**: Test on Windows, macOS, and Linux

#### 4. Code Quality Tools
- **Static Analysis**: Use ktlint, detekt for code quality
- **Dependency Scanning**: Regular security updates for dependencies
- **Performance Profiling**: Monitor plugin performance on large codebases

#### 5. User Feedback Loop
- **Error Reporting**: Collect and analyze error reports
- **Plugin Marketplace Reviews**: Monitor user feedback
- **Issue Tracking**: Track and prioritize bug reports and feature requests

#### 6. Regression Testing
- **Test Suite**: Maintain comprehensive test suite covering all edge cases
- **Automated Runs**: Run full test suite on every commit
- **Smoke Tests**: Quick validation tests for critical paths

See [TESTING.md](TESTING.md) for detailed testing instructions and [TEST_CASES.md](TEST_CASES.md) for all test scenarios.

## Use Case

### Target User Persona

**Primary Users**:

1. **Code Demonstrators & Prototype Developers**
   - Developers creating code demonstrations or prototypes
   - Need to hide implementation details while preserving functionality
   - Want to focus attention on public API rather than internal implementation

2. **Educators & Trainers**
   - Kotlin instructors teaching language concepts
   - Want to show simplified code examples without distracting variable names
   - Need to create clean, readable examples for students

3. **Technical Writers & Documentation Authors**
   - Developers preparing code samples for documentation or tutorials
   - Need clean, minimal code examples
   - Want to emphasize structure over naming

4. **Code Reviewers & Architects**
   - Reviewing code structure and design patterns
   - Want to focus on logic flow rather than variable names
   - Analyzing code organization and architecture

### Pain Points Solved

1. **Manual Obfuscation is Time-Consuming**
   - **Problem**: Manually renaming variables is tedious and error-prone
   - **Solution**: One-click obfuscation of entire class

2. **Reference Updates are Error-Prone**
   - **Problem**: When renaming manually, it's easy to miss some references, leading to compilation errors
   - **Solution**: Automatic reference updates using IntelliJ's refactoring API

3. **Scope Management is Complex**
   - **Problem**: Ensuring unique names across nested classes and avoiding conflicts is tedious
   - **Solution**: Automatic scope isolation and conflict detection

4. **Selective Obfuscation is Difficult**
   - **Problem**: Need to preserve public API while obfuscating internals
   - **Solution**: Automatic detection of private vs public members

5. **Maintaining Code Correctness**
   - **Problem**: Manual renaming often breaks code (missed references, wrong scopes)
   - **Solution**: PSI-based safe renaming ensures code correctness

### How It Helps

- ✅ **One-Click Obfuscation**: Single action to obfuscate an entire class
- ✅ **Automatic Reference Updates**: All references are automatically updated
- ✅ **Safe by Default**: Only obfuscates private members, preserving public API
- ✅ **Undo Support**: Can easily revert changes if needed
- ✅ **Scope-Aware**: Handles nested classes, companion objects, and complex structures
- ✅ **Conflict-Free**: Automatically avoids naming conflicts

## Future Enhancements

### Short-Term Enhancements (v1.1 - v1.2)

1. **Multi-Class Selection**
   - **What**: Allow obfuscating multiple classes at once
   - **Why**: Improves efficiency for users working with multiple classes in the same file
   - **Impact**: Reduces repetitive actions, saves time

2. **Custom Naming Patterns**
   - **What**: Allow users to specify custom placeholder patterns (e.g., `var1`, `var2` or `_1`, `_2`)
   - **Why**: Provides flexibility for different use cases (e.g., longer names for debugging, shorter for demos)
   - **Impact**: Better user experience, accommodates different preferences

3. **Obfuscation Preview**
   - **What**: Show a diff preview before applying changes
   - **Why**: Reduces risk and increases confidence before applying changes
   - **Impact**: Prevents accidental obfuscation, allows review before commit

4. **Configuration Options**
   - **What**: Settings panel to configure what gets obfuscated (properties, parameters, locals, etc.)
   - **Why**: Gives users fine-grained control over obfuscation behavior
   - **Impact**: More flexible, caters to different use cases

### Medium-Term Enhancements (v1.3 - v2.0)

1. **File-Level Obfuscation**
   - **What**: Obfuscate all classes in a file with one action
   - **Why**: More efficient for files with multiple classes
   - **Impact**: Better workflow for larger files

2. **Project-Level Obfuscation**
   - **What**: Obfuscate all classes in a project with careful scope management
   - **Why**: Enables obfuscation of entire codebases
   - **Impact**: Scales to larger projects, but requires careful cross-file analysis

3. **Preset Configurations**
   - **What**: Save and load obfuscation configurations
   - **Why**: Allows users to reuse preferred settings
   - **Impact**: Consistency across sessions, faster setup

4. **Export Obfuscation Map**
   - **What**: Generate a mapping file (original name → obfuscated name) for debugging
   - **Why**: Helps debug issues, allows reverse mapping if needed
   - **Impact**: Better debugging experience, transparency

### Long-Term Enhancements (v2.0+)

1. **Cross-File Analysis**
   - **What**: Analyze and update cross-file references
   - **Why**: Essential for real-world codebases with multiple files
   - **Impact**: Enables project-level obfuscation safely

2. **Reflection-Aware Obfuscation**
   - **What**: Detect and handle reflection-based access patterns
   - **Why**: Critical for frameworks that use reflection extensively (Spring, Koin, etc.)
   - **Impact**: Expands use cases to reflection-heavy codebases

3. **Java Interop Support**
   - **What**: Handle Kotlin-Java interop scenarios
   - **Why**: Many projects mix Kotlin and Java
   - **Impact**: Broader applicability

4. **Performance Optimization**
   - **What**: Optimize for large codebases (1000+ classes)
   - **Why**: Enables use on enterprise-scale projects
   - **Impact**: Scales to production codebases

5. **IDE Integration**
   - **What**: Better integration with IntelliJ's refactoring tools
   - **Why**: Seamless workflow with existing IDE features
   - **Impact**: Better user experience

6. **Batch Processing**
   - **What**: Obfuscate multiple files/projects from command line
   - **Why**: Enables CI/CD integration, automated workflows
   - **Impact**: Supports automated obfuscation pipelines

### Enhancement Priority Rationale

**High Priority** (Short-term):
- Multi-class selection and preview address immediate user needs
- Configuration options provide essential flexibility
- These are low-risk, high-value improvements

**Medium Priority** (Medium-term):
- File/project-level obfuscation requires careful design
- Preset configurations improve UX but aren't critical
- Obfuscation map is useful but not essential

**Lower Priority** (Long-term):
- Cross-file analysis and reflection support are complex
- Require significant architectural changes
- Address advanced use cases that may not be common

## Contributing

Contributions are welcome! Please:

1. Fork the repository
2. Create a feature branch
3. Add tests for new functionality
4. Ensure all tests pass
5. Submit a pull request

## License

This project is provided as-is for the take-home assignment. Please refer to the assignment requirements for usage terms.

## Support

For issues, questions, or suggestions, please open an issue in the repository.
