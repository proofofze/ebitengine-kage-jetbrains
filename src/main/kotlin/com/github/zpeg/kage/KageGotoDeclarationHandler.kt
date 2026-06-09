package com.github.zpeg.kage

import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandlerBase
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiElement
import com.intellij.psi.TokenType

/**
 * Resolves Kage identifiers so Ctrl+B / Ctrl+hover works instead of
 * "Cannot find declaration to go to": builtins and types go to a synthetic
 * element, user identifiers to the `func`/`var`/`const` declaration in the file.
 */
class KageGotoDeclarationHandler : GotoDeclarationHandlerBase() {
    override fun getGotoDeclarationTarget(sourceElement: PsiElement?, editor: Editor?): PsiElement? {
        val element = sourceElement ?: return null
        if (element.containingFile?.language != KageLanguage) return null
        val name = element.text
        if (name in KageTokens.BUILTINS || name in KageTokens.TYPES) {
            return KageBuiltinElement(element, name)
        }
        if (element.node?.elementType != KageTokens.IDENTIFIER) return null
        return findLocalDeclaration(element, name)?.takeIf { it !== element }
    }

    /**
     * Scans the flat token stream for an IDENTIFIER named [name] directly
     * preceded by `func`, `var`, or `const`.
     */
    private fun findLocalDeclaration(source: PsiElement, name: String): PsiElement? {
        val file = source.containingFile ?: return null
        var prev: com.intellij.lang.ASTNode? = null
        var node = file.node.firstChildNode
        while (node != null) {
            val type = node.elementType
            if (type != TokenType.WHITE_SPACE && type !in KageTokens.COMMENTS) {
                if (type == KageTokens.IDENTIFIER && node.text == name &&
                    prev?.elementType == KageTokens.KEYWORD && prev?.text in DECL_KEYWORDS
                ) {
                    return node.psi
                }
                prev = node
            }
            node = node.treeNext
        }
        return null
    }

    companion object {
        private val DECL_KEYWORDS = setOf("func", "var", "const")
    }
}
