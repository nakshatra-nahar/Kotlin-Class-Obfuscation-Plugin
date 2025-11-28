package obfuscation

import org.junit.Test
import org.junit.Assert.*

/**
 * Simple unit tests that don't require IntelliJ test framework.
 * These test the obfuscation logic without needing PSI setup.
 */
class SimpleObfuscationTest {
    
    @Test
    fun testObfuscatorInitialization() {
        val obfuscator = ClassObfuscator()
        assertNotNull(obfuscator)
    }
    
    @Test
    fun testTargetFinderInitialization() {
        val finder = ObfuscationTargetFinder()
        assertNotNull(finder)
    }
    
    @Test
    fun testRenameProcessorInitialization() {
        val processor = RenameProcessor()
        assertNotNull(processor)
    }
    
    @Test
    fun testScopeInitialization() {
        val scope = ObfuscationScope()
        assertNotNull(scope)
        assertTrue("Scope should start with no used names", scope.usedNames.isEmpty())
    }
}

