package obfuscation

import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.*
import org.jetbrains.kotlin.psi.psiUtil.isPrivate

/**
 * Identifies elements within a Kotlin class that should be obfuscated.
 */
class ObfuscationTargetFinder {
    
    /**
     * Finds all elements in a class that should be obfuscated.
     */
    fun findTargets(ktClass: KtClass): List<ObfuscationTarget> {
        val targets = mutableListOf<ObfuscationTarget>()
        val existingIdentifiers = collectExistingIdentifiers(ktClass)
        
        ktClass.body?.properties?.forEach { property: KtProperty ->
            if (shouldObfuscateProperty(property)) {
                targets.add(ObfuscationTarget(property, existingIdentifiers))
            }
        }
        
        ktClass.primaryConstructor?.valueParameters?.forEach { parameter ->
            if (shouldObfuscateConstructorParameter(parameter)) {
                targets.add(ObfuscationTarget(parameter, existingIdentifiers))
            }
        }
        
        ktClass.secondaryConstructors.forEach { constructor ->
            constructor.valueParameters.forEach { parameter ->
                targets.add(ObfuscationTarget(parameter, existingIdentifiers))
            }
            
            constructor.bodyExpression?.let { body ->
                findLocalVariables(body).forEach { variable ->
                    targets.add(ObfuscationTarget(variable, existingIdentifiers))
                }
            }
        }
        
        ktClass.body?.functions?.forEach { function: KtFunction ->
            function.valueParameters.forEach { parameter ->
                if (shouldObfuscateFunctionParameter(parameter, function)) {
                    targets.add(ObfuscationTarget(parameter, existingIdentifiers))
                }
            }
            
            function.bodyExpression?.let { body ->
                findLocalVariables(body).forEach { variable ->
                    targets.add(ObfuscationTarget(variable, existingIdentifiers))
                }
            }
        }
        
        ktClass.body?.declarations?.filterIsInstance<org.jetbrains.kotlin.psi.KtObjectDeclaration>()?.forEach { objDecl ->
            if (objDecl.isCompanion()) {
                objDecl.body?.properties?.forEach { property ->
                    if (shouldObfuscateProperty(property)) {
                        targets.add(ObfuscationTarget(property, existingIdentifiers))
                    }
                }
                
                objDecl.body?.functions?.forEach { function ->
                    function.valueParameters.forEach { parameter ->
                        if (shouldObfuscateFunctionParameter(parameter, function)) {
                            targets.add(ObfuscationTarget(parameter, existingIdentifiers))
                        }
                    }
                    
                    function.bodyExpression?.let { body ->
                        findLocalVariables(body).forEach { variable ->
                            targets.add(ObfuscationTarget(variable, existingIdentifiers))
                        }
                    }
                }
            }
        }
        
        return targets
    }
    
    /**
     * Collects all existing identifiers in the class scope to avoid conflicts.
     */
    private fun collectExistingIdentifiers(ktClass: KtClass): Set<String> {
        val identifiers = mutableSetOf<String>()
        
        ktClass.name?.let { identifiers.add(it) }
        
        ktClass.body?.properties?.forEach { property: KtProperty ->
            property.name?.let { identifiers.add(it) }
        }
        
        ktClass.body?.functions?.forEach { function: KtFunction ->
            function.name?.let { identifiers.add(it) }
        }
        
        ktClass.body?.declarations?.filterIsInstance<KtClass>()?.forEach { nestedClass: KtClass ->
            nestedClass.name?.let { identifiers.add(it) }
        }
        
        ktClass.primaryConstructor?.valueParameters?.forEach { param ->
            param.name?.let { identifiers.add(it) }
        }
        
        ktClass.secondaryConstructors.forEach { constructor ->
            constructor.valueParameters.forEach { param ->
                param.name?.let { identifiers.add(it) }
            }
        }
        
        return identifiers
    }
    
    /**
     * Determines if a property should be obfuscated.
     */
    private fun shouldObfuscateProperty(property: KtProperty): Boolean {
        if (!property.isPrivate()) {
            return false
        }
        if (property.hasModifier(KtTokens.OVERRIDE_KEYWORD)) {
            return false
        }
        return true
    }
    
    private fun shouldObfuscateConstructorParameter(parameter: KtParameter): Boolean {
        if (parameter.valOrVarKeyword == null) {
            return false
        }
        if (!parameter.isPrivate()) {
            return false
        }
        return true
    }
    
    private fun shouldObfuscateFunctionParameter(parameter: KtParameter, function: KtFunction): Boolean {
        if (function.hasModifier(KtTokens.OVERRIDE_KEYWORD)) {
            return false
        }
        if (hasAnnotationUsage(parameter)) {
            return false
        }
        return true
    }
    
    /**
     * Finds local variables in a function or constructor body.
     */
    private fun findLocalVariables(element: KtElement): List<KtProperty> {
        val variables = mutableListOf<KtProperty>()
        
        element.accept(object : KtTreeVisitorVoid() {
            override fun visitProperty(property: KtProperty) {
                if (isClassLevelProperty(property)) {
                    super.visitProperty(property)
                    return
                }
                
                var current: KtElement? = property.parent as? KtElement
                var isInFunctionOrConstructor = false
                
                while (current != null) {
                    when (current) {
                        is KtFunction -> {
                            isInFunctionOrConstructor = true
                            break
                        }
                        is KtConstructor<*> -> {
                            isInFunctionOrConstructor = true
                            break
                        }
                        is KtClass -> {
                            break
                        }
                    }
                    current = current.parent as? KtElement
                }
                
                if (isInFunctionOrConstructor) {
                    variables.add(property)
                }
                
                super.visitProperty(property)
            }
        })
        
        return variables
    }
    
    private fun isClassLevelProperty(property: KtProperty): Boolean {
        val parent = property.parent
        return parent is KtClassBody || 
               (parent is KtClass && parent.body?.properties?.contains(property) == true)
    }
    
    private fun hasAnnotationUsage(parameter: KtParameter): Boolean {
        val name = parameter.name ?: return false
        val parent = parameter.parent
        if (parent is KtParameterList) {
            val function = parent.parent
            if (function is KtFunction) {
                function.annotationEntries.forEach { annotation ->
                    annotation.valueArguments.forEach { arg ->
                        val argText = arg.getArgumentExpression()?.text ?: ""
                        if (argText.contains(name)) {
                            return true
                        }
                    }
                }
            }
        }
        return false
    }
}

/**
 * Represents a target element to be obfuscated.
 */
data class ObfuscationTarget(
    val element: KtNamedDeclaration,
    val existingIdentifiers: Set<String>
)

