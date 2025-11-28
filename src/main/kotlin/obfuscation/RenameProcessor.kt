package obfuscation

import com.intellij.openapi.command.WriteCommandAction
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiReference
import com.intellij.psi.search.searches.ReferencesSearch
import org.jetbrains.kotlin.psi.*
import org.jetbrains.kotlin.psi.psiUtil.findDescendantOfType
import org.jetbrains.kotlin.psi.psiUtil.getStrictParentOfType

/**
 * Handles renaming of PSI elements and updating all their references.
 */
class RenameProcessor {
    
    /**
     * Renames an element and updates all references to it.
     */
    fun renameElement(element: KtNamedDeclaration, newName: String, scope: ObfuscationScope) {
        val project = element.project
        val oldName = element.name ?: return
        val psiFactory = KtPsiFactory(project)
        
        WriteCommandAction.writeCommandAction(project).run<Throwable> {
            PsiDocumentManager.getInstance(project).commitAllDocuments()
            
            val references = ReferencesSearch.search(element, element.useScope).findAll()
            val referenceElements = references.mapNotNull { ref ->
                try {
                    val refElement = ref.element
                    val range = ref.rangeInElement
                    val startOffset = refElement.textRange.startOffset + range.startOffset
                    refElement.containingFile.findElementAt(startOffset)
                } catch (e: Exception) {
                    null
                }
            }
            
            val nameIdentifier = element.nameIdentifier
            if (nameIdentifier != null) {
                val newIdentifier = psiFactory.createNameIdentifier(newName)
                nameIdentifier.replace(newIdentifier)
            }
            
            PsiDocumentManager.getInstance(project).commitAllDocuments()
            
            referenceElements.forEach { refElement ->
                try {
                    if (refElement != null && refElement.isValid) {
                        val newIdentifier = psiFactory.createNameIdentifier(newName)
                        refElement.replace(newIdentifier)
                    }
                } catch (e: Exception) {
                    // Continue with other references if one fails
                }
            }
            
            PsiDocumentManager.getInstance(project).commitAllDocuments()
            updateStringTemplateReferences(element, oldName, newName)
            PsiDocumentManager.getInstance(project).commitAllDocuments()
        }
    }
    
    private fun updateStringTemplateReferences(element: KtNamedDeclaration, oldName: String, newName: String) {
        val containingFile = element.containingFile as? KtFile ?: return
        val project = element.project
        val psiFactory = KtPsiFactory(project)
        val expressionsToUpdate = mutableListOf<Pair<KtStringTemplateExpression, String>>()
        
        containingFile.accept(object : KtTreeVisitorVoid() {
            override fun visitStringTemplateExpression(expression: KtStringTemplateExpression) {
                var needsUpdate = false
                var newText = expression.text
                
                expression.entries.forEach { entry ->
                    if (entry is KtSimpleNameStringTemplateEntry) {
                        val reference = entry.reference
                        if (reference != null && reference.resolve() == element) {
                            needsUpdate = true
                            val dollarOld = "$" + oldName
                            val dollarNew = "$" + newName
                            val braceOld = "\${" + oldName + "}"
                            val braceNew = "\${" + newName + "}"
                            val braceDotOld = "\${" + oldName + "."
                            val braceDotNew = "\${" + newName + "."
                            
                            newText = newText.replace(dollarOld, dollarNew)
                                .replace(braceOld, braceNew)
                                .replace(braceDotOld, braceDotNew)
                        }
                    } else if (entry is KtStringTemplateEntryWithExpression) {
                        entry.expression?.accept(object : KtTreeVisitorVoid() {
                            override fun visitSimpleNameExpression(expression: KtSimpleNameExpression) {
                                val reference = expression.reference
                                if (reference != null && reference.resolve() == element) {
                                    needsUpdate = true
                                    val dollarOld = "$" + oldName
                                    val dollarNew = "$" + newName
                                    val braceOld = "\${" + oldName + "}"
                                    val braceNew = "\${" + newName + "}"
                                    val braceDotOld = "\${" + oldName + "."
                                    val braceDotNew = "\${" + newName + "."
                                    
                                    newText = newText.replace(dollarOld, dollarNew)
                                        .replace(braceOld, braceNew)
                                        .replace(braceDotOld, braceDotNew)
                                }
                                super.visitSimpleNameExpression(expression)
                            }
                        })
                    }
                }
                
                if (needsUpdate && newText != expression.text) {
                    expressionsToUpdate.add(Pair(expression, newText))
                }
                
                super.visitStringTemplateExpression(expression)
            }
        })
        
        expressionsToUpdate.forEach { (expression, newText) ->
            try {
                val newTemplate = psiFactory.createExpression(newText) as? KtStringTemplateExpression
                if (newTemplate != null) {
                    expression.replace(newTemplate)
                }
            } catch (e: Exception) {
                // Continue with other expressions if one fails
            }
        }
    }
}

