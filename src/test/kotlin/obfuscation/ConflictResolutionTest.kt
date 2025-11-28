package obfuscation

import org.junit.Test
import org.junit.Assert.*

/**
 * Tests for conflict resolution in obfuscation.
 */
class ConflictResolutionTest {
    
    @Test
    fun testConflictAvoidance() {
        val scope = ObfuscationScope()
        
        // Add existing identifiers that would conflict
        scope.addExistingIdentifier("a")
        scope.addExistingIdentifier("b")
        scope.addExistingIdentifier("c")
        
        // Generate names - should skip a, b, c
        val name1 = scope.findSafeReplacementName()
        assertEquals("d", name1)
        
        val name2 = scope.findSafeReplacementName()
        assertEquals("e", name2)
    }
    
    @Test
    fun testKeywordAvoidance() {
        val scope = ObfuscationScope()
        
        // Generate names until we might hit a keyword
        val names = mutableListOf<String>()
        for (i in 0..30) {
            names.add(scope.findSafeReplacementName())
        }
        
        // Verify no Kotlin keywords are used
        val keywords = setOf("class", "fun", "val", "var", "if", "else", "for", "while")
        names.forEach { name ->
            assertFalse("Generated name '$name' should not be a keyword", keywords.contains(name))
        }
    }
    
    @Test
    fun testUsedNameTracking() {
        val scope = ObfuscationScope()
        
        // Generate and use a name
        val name1 = scope.findSafeReplacementName()
        assertTrue(scope.usedNames.contains(name1))
        
        // Generate another name
        val name2 = scope.findSafeReplacementName()
        assertNotEquals(name1, name2)
        assertTrue(scope.usedNames.contains(name2))
    }
    
    @Test
    fun testMultipleScopesIndependence() {
        val scope1 = ObfuscationScope()
        val scope2 = ObfuscationScope()
        
        // Both should start with "a"
        val name1 = scope1.findSafeReplacementName()
        val name2 = scope2.findSafeReplacementName()
        
        assertEquals("a", name1)
        assertEquals("a", name2)
        
        // Scopes should be independent
        assertTrue(scope1.usedNames.contains("a"))
        assertTrue(scope2.usedNames.contains("a"))
        assertEquals(1, scope1.usedNames.size)
        assertEquals(1, scope2.usedNames.size)
    }
    
    @Test
    fun testComplexConflictScenario() {
        val scope = ObfuscationScope()
        
        // Add many existing identifiers
        for (char in 'a'..'z') {
            scope.addExistingIdentifier(char.toString())
        }
        
        // Should start with two-letter names
        val name = scope.findSafeReplacementName()
        assertEquals("aa", name)
        
        // Next should be ab
        val name2 = scope.findSafeReplacementName()
        assertEquals("ab", name2)
    }
}

