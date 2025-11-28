package obfuscation

import util.PlaceholderNameGenerator

/**
 * Manages the obfuscation scope for a single class.
 * Tracks used names and existing identifiers to prevent conflicts.
 */
class ObfuscationScope {
    private val nameGenerator = PlaceholderNameGenerator()
    val usedNames = mutableSetOf<String>()
    private val existingIdentifiers = mutableSetOf<String>()
    private val kotlinKeywords = setOf(
        "as", "as?", "break", "class", "continue", "do", "else", "false", "for", "fun",
        "if", "in", "!in", "interface", "is", "!is", "null", "object", "package", "return",
        "super", "this", "throw", "true", "try", "typealias", "typeof", "val", "var",
        "when", "while", "by", "catch", "constructor", "delegate", "dynamic", "field",
        "file", "finally", "get", "import", "init", "param", "property", "receiver",
        "set", "setparam", "where", "actual", "abstract", "annotation", "companion",
        "const", "crossinline", "data", "enum", "expect", "external", "final", "infix",
        "inline", "inner", "internal", "lateinit", "noinline", "open", "operator",
        "out", "override", "private", "protected", "public", "reified", "sealed",
        "suspend", "tailrec", "vararg"
    )

    fun addExistingIdentifier(identifier: String) {
        existingIdentifiers.add(identifier)
    }

    fun findSafeReplacementName(): String {
        var candidate: String
        do {
            candidate = nameGenerator.nextName()
        } while (candidate in existingIdentifiers || 
                 candidate in usedNames || 
                 candidate in kotlinKeywords)
        
        usedNames.add(candidate)
        return candidate
    }

    fun isNameAvailable(name: String): Boolean {
        return name !in existingIdentifiers && 
               name !in usedNames && 
               name !in kotlinKeywords
    }
}

