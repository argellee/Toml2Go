package com.argel.toml2go.contributor;

import com.argel.toml2go.reference.TomlGoReference;
import com.goide.psi.GoStringLiteral;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.psi.*;
import com.intellij.util.ProcessingContext;
import org.jetbrains.annotations.NotNull;

public class TomlGoReferenceContributor extends PsiReferenceContributor {

    @Override
    public void registerReferenceProviders(@NotNull PsiReferenceRegistrar registrar) {
        registrar.registerReferenceProvider(
                PlatformPatterns.psiElement(),
                new PsiReferenceProvider() {
                    @Override
                    public PsiReference @NotNull [] getReferencesByElement(@NotNull PsiElement element,
                                                                           @NotNull ProcessingContext context) {
                        System.out.println("TomlGoReferenceContributor getReferencesByElement called with: " + element.getClass().getName());

                        // 尝试找到GoStringLiteral元素
                        GoStringLiteral literal = findGoStringLiteral(element);
                        if (literal != null) {
                            String value = String.valueOf(literal.getValue());
                            System.out.println("TomlGoReferenceContributor getReferencesByElement:" + value);
                            System.out.println("TomlGoReferenceContributor element class:" + literal.getClass().getName());
                            // 检查是否是config.GetString调用中的字符串字面量
                            if (value != null && isConfigGetStringCall(literal)) {
                                System.out.println("TomlGoReferenceContributor creating TomlGoReference for:" + value);
                                return new PsiReference[]{new TomlGoReference(literal, value)};
                            }
                        }
                        return PsiReference.EMPTY_ARRAY;
                    }
                }
        );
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
            System.out.println("TomlGoReferenceContributor: element is GoStringLiteral");
            return (GoStringLiteral) element;
        }

        // 向上遍历最多5个层级来查找GoStringLiteral
        PsiElement current = element;
        for (int i = 0; i < 5 && current != null; i++) {
            current = current.getParent();
            if (current instanceof GoStringLiteral) {
                System.out.println("TomlGoReferenceContributor: found GoStringLiteral at level " + (i + 1));
                return (GoStringLiteral) current;
            }
            if (current != null) {
                System.out.println("TomlGoReferenceContributor: level " + (i + 1) + " parent class = " + current.getClass().getName());
            }
        }

        return null;
    }
    
    private boolean isConfigGetStringCall(GoStringLiteral literal) {

//        // 检查字符串字面量是否在config.GetString()调用中
//        PsiElement parent = literal.getParent();
//
//        if (parent != null && parent.getParent() != null  && parent.getParent().getText().startsWith("config.GetString")) {
//            log.info("isConfigGetStringCall: " + true);
//            return true;
//        }
//        return false;

        return true;
    }
}