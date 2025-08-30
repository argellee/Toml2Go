package com.argel.toml2go.psi;

import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.impl.FakePsiElement;
import org.jetbrains.annotations.NotNull;

public class TomlGoNavigationElement extends FakePsiElement {
    private final PsiElement myOriginalElement;
    private final String myFileName;
    private final String myConfigKey;
    
    public TomlGoNavigationElement(@NotNull PsiElement originalElement, @NotNull String fileName, @NotNull String configKey) {
        myOriginalElement = originalElement;
        myFileName = fileName;
        myConfigKey = configKey;
    }
    
    @Override
    public PsiElement getParent() {
        return myOriginalElement.getParent();
    }
    
    @Override
    public PsiFile getContainingFile() {
        return myOriginalElement.getContainingFile();
    }
    
    @Override
    public String getName() {
        return myFileName + " (" + myConfigKey + ")";
    }
    
    @Override
    public PsiElement getNavigationElement() {
        return myOriginalElement;
    }
    
    public String getFileName() {
        return myFileName;
    }
    
    public String getConfigKey() {
        return myConfigKey;
    }
}