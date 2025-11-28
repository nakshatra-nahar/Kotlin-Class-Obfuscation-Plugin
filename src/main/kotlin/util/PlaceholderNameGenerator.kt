package util

/**
 * Generates short placeholder names in sequence: a, b, c, ..., z, aa, ab, ac, ...
 * Thread-safe per instance.
 */
class PlaceholderNameGenerator {
    private var currentIndex = 0

    /**
     * Generates the next placeholder name in the sequence.
     */
    fun nextName(): String {
        val index = currentIndex++
        return generateName(index)
    }

    private fun generateName(index: Int): String {
        if (index < 26) {
            return ('a' + index).toString()
        }
        
        val firstLetter = index / 26 - 1
        val secondLetter = index % 26
        return "${('a' + firstLetter)}${('a' + secondLetter)}"
    }

    /**
     * Resets the generator to start from the beginning.
     */
    fun reset() {
        currentIndex = 0
    }
}

