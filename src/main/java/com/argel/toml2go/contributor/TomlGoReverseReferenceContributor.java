package com.argel.toml2go.contributor;

import com.argel.toml2go.reference.GoConfigReference;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.psi.*;
import com.intellij.util.ProcessingContext;
import groovy.util.logging.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.toml.lang.psi.*;

import static com.argel.toml2go.util.TomlKeyUtils.getFullName;

@Slf4j
public class TomlGoReverseReferenceContributor extends PsiReferenceContributor {

    public TomlGoReverseReferenceContributor() {
        System.out.println("TomlGoReverseReferenceContributor constructor called");
    }

    @Override
    public void registerReferenceProviders(@NotNull PsiReferenceRegistrar registrar) {
        // 注册更广泛的模式以确保能捕获到所有TOML元素
        registrar.registerReferenceProvider(
                PlatformPatterns.psiElement(TomlElement.class),
                new PsiReferenceProvider() {
                    @Override
                    public PsiReference @NotNull [] getReferencesByElement(@NotNull PsiElement element,
                                                                           @NotNull ProcessingContext context) {
                        // 检查元素是否为TomlKeyValue
                        if (element instanceof TomlKeyValue) {
                            TomlKeyValue keyValue = (TomlKeyValue) element;
                            String fullName = getFullName(keyValue);
                            if (!fullName.isEmpty()) {
                                // 使用 key 元素而不是整个 keyValue
                                TomlKey key = keyValue.getKey();
                                return new PsiReference[]{new GoConfigReference(key, fullName)};
                            }
                        }
                        // 检查元素是否为TomlLiteral
                        else if (element instanceof TomlLiteral && element.getParent() instanceof TomlKeyValue) {
                            TomlKeyValue keyValue = (TomlKeyValue) element.getParent();
                            String fullName = getFullName(keyValue);
                            if (!fullName.isEmpty()) {
                                return new PsiReference[]{new GoConfigReference(keyValue.getKey(), fullName)};
                            }
                        }
                        // 检查元素是否为TomlKey
                        else if (element instanceof TomlKey && element.getParent() instanceof TomlKeyValue) {
                            TomlKeyValue keyValue = (TomlKeyValue) element.getParent();
                            String fullName = getFullName(keyValue);
                            if (!fullName.isEmpty()) {
                                return new PsiReference[]{new GoConfigReference(keyValue.getKey(), fullName)};
                            }
                        }

                        // 检查元素是否为TomlKeySegment
                        else if (element instanceof TomlKeySegment) {
                            // 获取父元素，通常是TomlKey
                            PsiElement parent = element.getParent();
                            if (parent instanceof TomlKey) {
                                // 获取TomlKey的父元素，通常是TomlKeyValue
                                PsiElement grandParent = parent.getParent();
                                if (grandParent instanceof TomlKeyValue) {
                                    TomlKeyValue keyValue = (TomlKeyValue) grandParent;
                                    String fullName = getFullName(keyValue);
                                    if (!fullName.isEmpty()) {
                                        System.out.println("Creating GoConfigReference for: " + fullName);
                                        return new PsiReference[]{new GoConfigReference(keyValue.getKey(), fullName)};
                                    }
                                }
                            }
                        }

                        // 检查元素是否为TomlTable
                        else if (element instanceof TomlTable) {
                            TomlTable table = (TomlTable) element;
                            System.out.println("Processing TomlTable: " + table.getText());
                            // 对于表，我们可以创建一个引用到表本身
                            // 这里可以根据需要实现特定的逻辑
                        }
                        // 检查元素是否为TomlArrayTable
                        else if (element instanceof TomlArrayTable) {
                            TomlArrayTable arrayTable = (TomlArrayTable) element;
                            System.out.println("Processing TomlArrayTable: " + arrayTable.getText());
                            // 对于数组表，我们可以创建一个引用到表本身
                            // 这里可以根据需要实现特定的逻辑
                        }
                        System.out.println("Returning empty reference array");
                        return PsiReference.EMPTY_ARRAY;
                    }
                }
        );
    }


}