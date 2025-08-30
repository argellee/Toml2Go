package com.argel.toml2go.handler;

import com.argel.toml2go.psi.TomlGoNavigationElement;
import com.argel.toml2go.reference.TomlGoReference;
import com.goide.psi.GoStringLiteral;
import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandler;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.editor.Editor;
import com.intellij.psi.PsiElement;
import com.intellij.psi.ResolveResult;
import org.jetbrains.annotations.Nullable;

public class TomlGoGotoDeclarationHandler implements GotoDeclarationHandler {

    @Override
    public PsiElement @Nullable [] getGotoDeclarationTargets(@Nullable PsiElement sourceElement, int offset, Editor editor) {
        // 查找Go字符串字面量元素
        GoStringLiteral literal = findGoStringLiteral(sourceElement);

        // 如果找到了Go字符串字面量，创建一个TomlGoReference实例来解析引用
        if (literal != null) {
            // 获取字符串值
            String value = String.valueOf(literal.getValue());

            // 创建一个TomlGoReference实例来解析引用
            TomlGoReference reference = new TomlGoReference(literal, value);

            // 使用multiResolve获取所有目标
            ResolveResult[] results = reference.multiResolve(false);

            // 创建自定义的导航元素数组
            PsiElement[] elements = new PsiElement[results.length];
            for (int i = 0; i < results.length; i++) {
                PsiElement originalElement = results[i].getElement();
                if (originalElement != null) {
                    // 获取文件名
                    String fileName = originalElement.getContainingFile().getName();
                    // 创建自定义的导航元素
                    elements[i] = new TomlGoNavigationElement(originalElement, fileName, value);
                } else {
                    elements[i] = null;
                }
            }

            // 过滤掉null元素
            int count = 0;
            for (PsiElement element : elements) {
                if (element != null) {
                    count++;
                }
            }

            PsiElement[] filteredElements = new PsiElement[count];
            int index = 0;
            for (PsiElement element : elements) {
                if (element != null) {
                    filteredElements[index++] = element;
                }
            }

            // 只有当有结果时才返回元素数组
            if (filteredElements.length > 0) {
                return filteredElements;
            }
        }

        return null;
    }

    /**
     * 查找Go字符串字面量元素，向上遍历多个层级
     * @param element 起始元素
     * @return 找到的GoStringLiteral，如果未找到则返回null
     */
    private GoStringLiteral findGoStringLiteral(PsiElement element) {
        if (element == null) {
            return null;
        }

        // 检查当前元素是否是Go字符串字面量
        if (element instanceof GoStringLiteral) {
            return (GoStringLiteral) element;
        }

        // 向上遍历最多5个层级来查找GoStringLiteral
        PsiElement current = element;
        for (int i = 0; i < 5 && current != null; i++) {
            current = current.getParent();
            if (current instanceof GoStringLiteral) {
                return (GoStringLiteral) current;
            }
        }

        return null;
    }

    @Override
    public @Nullable String getActionText(DataContext context) {
        return "Go to TOML Configuration";
    }
}