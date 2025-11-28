package util

import org.junit.Test
import org.junit.Assert.*

class PlaceholderNameGeneratorTest {
    
    @Test
    fun testFirst26Names() {
        val generator = PlaceholderNameGenerator()
        
        assertEquals("a", generator.nextName())  // index 0
        assertEquals("b", generator.nextName())  // index 1
        assertEquals("c", generator.nextName())  // index 2
        
        // We've generated 3 names (a, b, c), need 23 more to get to z (index 25)
        // So we need to call nextName() 23 more times (indices 3-25)
        for (i in 0..22) {  // 23 iterations: generates d(3) through z(25)
            generator.nextName()
        }
        // After the loop, we've generated: a(0), b(1), c(2), d(3), ..., z(25) = 26 names total
        // The next call should be "aa" (index 26)
        assertEquals("aa", generator.nextName())
        
        // Verify the full sequence separately
        val generator2 = PlaceholderNameGenerator()
        val names = mutableListOf<String>()
        for (i in 0..25) {
            names.add(generator2.nextName())
        }
        assertEquals("z", names[25])
    }
    
    @Test
    fun testTwoLetterNames() {
        val generator = PlaceholderNameGenerator()
        
        // Skip first 26
        for (i in 0..25) {
            generator.nextName()
        }
        
        assertEquals("aa", generator.nextName())
        assertEquals("ab", generator.nextName())
        assertEquals("ac", generator.nextName())
    }
    
    @Test
    fun testReset() {
        val generator = PlaceholderNameGenerator()
        
        assertEquals("a", generator.nextName())
        assertEquals("b", generator.nextName())
        
        generator.reset()
        
        assertEquals("a", generator.nextName())
        assertEquals("b", generator.nextName())
    }
    
    @Test
    fun testSequenceContinuity() {
        val generator = PlaceholderNameGenerator()
        val names = mutableListOf<String>()
        
        // Generate first 30 names
        for (i in 0..29) {
            names.add(generator.nextName())
        }
        
        assertEquals("a", names[0])
        assertEquals("z", names[25])
        assertEquals("aa", names[26])
        assertEquals("ab", names[27])
        assertEquals("ac", names[28])
        assertEquals("ad", names[29])
    }
}

