package com.github.zpeg.kage

import com.intellij.ide.BrowserUtil
import com.intellij.psi.PsiElement
import com.intellij.psi.SyntheticElement
import com.intellij.psi.impl.FakePsiElement

/**
 * Synthetic declaration target for Kage builtins, types, and keywords.
 * They have no source on disk, so navigation opens the official shader
 * reference instead.
 */
class KageBuiltinElement(
    private val source: PsiElement,
    private val builtinName: String,
) : FakePsiElement(), SyntheticElement {

    override fun getParent(): PsiElement = source
    override fun getName(): String = builtinName
    override fun getPresentableText(): String = builtinName
    override fun getLocationString(): String = "Kage builtin"

    override fun canNavigate(): Boolean = true
    override fun navigate(requestFocus: Boolean) {
        BrowserUtil.browse(DOCS_URL)
    }

    companion object {
        const val DOCS_URL = "https://ebitengine.org/en/documents/shader.html"
    }
}
