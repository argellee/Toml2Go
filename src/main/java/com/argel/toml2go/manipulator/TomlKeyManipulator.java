package com.argel.toml2go.manipulator;

import com.intellij.openapi.util.TextRange;
import com.intellij.psi.AbstractElementManipulator;
import com.intellij.util.IncorrectOperationException;
import org.jetbrains.annotations.NotNull;
import org.toml.lang.psi.TomlKey;

public class TomlKeyManipulator extends AbstractElementManipulator<TomlKey> {
    @Override
    public TomlKey handleContentChange(@NotNull TomlKey element, @NotNull TextRange range, String newContent) throws IncorrectOperationException {
        return element;
    }

    @Override
    public @NotNull TextRange getRangeInElement(@NotNull TomlKey element) {
        return super.getRangeInElement(element);
    }
}
