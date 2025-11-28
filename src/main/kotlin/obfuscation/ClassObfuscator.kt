package obfuscation

import org.jetbrains.kotlin.psi.KtClass

/**
 * Main orchestrator for obfuscating a Kotlin class.
 */
class ClassObfuscator {
    private val targetFinder = ObfuscationTargetFinder()
    private val renameProcessor = RenameProcessor()
    
    /**
     * Obfuscates a Kotlin class by renaming eligible elements.
     */
    fun obfuscateClass(ktClass: KtClass) {
        val scope = ObfuscationScope()
        val targets = targetFinder.findTargets(ktClass)
        
        targets.forEach { target ->
            target.existingIdentifiers.forEach { identifier ->
                scope.addExistingIdentifier(identifier)
            }
        }
        
        targets.forEach { target ->
            val newName = scope.findSafeReplacementName()
            renameProcessor.renameElement(target.element, newName, scope)
        }
        
        ktClass.body?.declarations?.filterIsInstance<org.jetbrains.kotlin.psi.KtClass>()?.forEach { nestedClass ->
            obfuscateClass(nestedClass)
        }
        
        ktClass.body?.declarations?.filterIsInstance<org.jetbrains.kotlin.psi.KtObjectDeclaration>()?.forEach { objDecl ->
            if (objDecl.isCompanion()) {
                objDecl.body?.declarations?.filterIsInstance<org.jetbrains.kotlin.psi.KtClass>()?.forEach { nestedClass ->
                    obfuscateClass(nestedClass)
                }
            }
        }
    }
}

