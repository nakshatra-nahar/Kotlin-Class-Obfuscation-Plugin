package action

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import obfuscation.ClassObfuscator
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtFile

/**
 * IDE action that obfuscates the Kotlin class at the caret position.
 */
class ObfuscateClassAction : AnAction("Obfuscate Class") {
    
    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }
    
    override fun update(e: AnActionEvent) {
        val psiFile = e.getData(CommonDataKeys.PSI_FILE)
        val editor = e.getData(CommonDataKeys.EDITOR)
        val isAvailable = psiFile is KtFile && editor != null
        e.presentation.isEnabledAndVisible = isAvailable
    }
    
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val psiFile = e.getData(CommonDataKeys.PSI_FILE) as? KtFile ?: return
        val ktClass = findClassAtCaret(psiFile, editor) ?: return
        
        WriteCommandAction.writeCommandAction(project).run<Throwable> {
            val obfuscator = ClassObfuscator()
            obfuscator.obfuscateClass(ktClass)
        }
    }
    
    private fun findClassAtCaret(psiFile: KtFile, editor: Editor): KtClass? {
        val project = psiFile.project
        val document = editor.document
        PsiDocumentManager.getInstance(project).commitDocument(document)
        val caretOffset = editor.caretModel.offset
        val element = psiFile.findElementAt(caretOffset) ?: return null
        return PsiTreeUtil.getParentOfType(element, KtClass::class.java)
    }
}

