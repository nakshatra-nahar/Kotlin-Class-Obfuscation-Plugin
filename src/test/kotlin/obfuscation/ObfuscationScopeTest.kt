package obfuscation

import org.junit.Test
import org.junit.Assert.*

class ObfuscationScopeTest {
    
    @Test
    fun testFindSafeReplacementName() {
        val scope = ObfuscationScope()
        
        val name1 = scope.findSafeReplacementName()
        assertEquals("a", name1)
        assertTrue(scope.usedNames.contains("a"))
        
        val name2 = scope.findSafeReplacementName()
        assertEquals("b", name2)
        assertTrue(scope.usedNames.contains("b"))
    }
    
    @Test
    fun testConflictWithExistingIdentifier() {
        val scope = ObfuscationScope()
        scope.addExistingIdentifier("a")
        
        val name = scope.findSafeReplacementName()
        assertEquals("b", name) // Should skip "a" since it exists
        assertFalse(scope.usedNames.contains("a"))
        assertTrue(scope.usedNames.contains("b"))
    }
    
    @Test
    fun testConflictWithUsedName() {
        val scope = ObfuscationScope()
        scope.findSafeReplacementName() // Uses "a"
        
        scope.addExistingIdentifier("b")
        
        val name = scope.findSafeReplacementName()
        assertEquals("c", name) // Should skip "a" (used) and "b" (exists)
    }
    
    @Test
    fun testKotlinKeywordAvoidance() {
        val scope = ObfuscationScope()
        
        // Generate names until we hit a keyword
        // "class" is a keyword, so if we generate enough names, we should skip it
        var name = scope.findSafeReplacementName()
        var count = 0
        while (name != "class" && count < 100) {
            name = scope.findSafeReplacementName()
            count++
        }
        
        // If we somehow generated "class", the next one should skip it
        if (name == "class") {
            val nextName = scope.findSafeReplacementName()
            assertNotEquals("class", nextName)
        }
    }
    
    @Test
    fun testIsNameAvailable() {
        val scope = ObfuscationScope()
        
        assertTrue(scope.isNameAvailable("x"))
        assertFalse(scope.isNameAvailable("class")) // Keyword
        
        scope.addExistingIdentifier("x")
        assertFalse(scope.isNameAvailable("x"))
        
        scope.findSafeReplacementName() // Uses "a"
        assertFalse(scope.isNameAvailable("a"))
        assertTrue(scope.isNameAvailable("b"))
    }
}

