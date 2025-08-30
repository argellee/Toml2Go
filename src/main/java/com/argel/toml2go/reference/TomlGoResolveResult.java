package com.argel.toml2go.reference;

import com.intellij.psi.PsiElement;
import com.intellij.psi.ResolveResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TomlGoResolveResult implements ResolveResult {
    private final PsiElement myElement;
    private final String myFileDisplayName;

    public TomlGoResolveResult(@NotNull PsiElement element, @NotNull String fileDisplayName) {
        myElement = element;
        myFileDisplayName = fileDisplayName;
    }

    @Override
    public @Nullable PsiElement getElement() {
        return myElement;
    }

    @Override
    public boolean isValidResult() {
        return true;
    }

    public String getFileDisplayName() {
        return myFileDisplayName;
    }
}