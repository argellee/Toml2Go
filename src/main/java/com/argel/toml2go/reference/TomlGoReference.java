package com.argel.toml2go.reference;

import com.argel.toml2go.util.TomlKeyUtils;
import com.goide.psi.GoStringLiteral;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.*;
import com.intellij.psi.search.FileTypeIndex;
import com.intellij.psi.search.GlobalSearchScope;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.toml.lang.psi.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class TomlGoReference extends PsiPolyVariantReferenceBase<GoStringLiteral> implements PsiPolyVariantReference {
    private final String configKey;

    public TomlGoReference(@NotNull GoStringLiteral element, String configKey) {
        super(element, TextRange.create(1, element.getTextLength() - 1)); // Exclude quotes
        this.configKey = configKey;
    }

    @Override
    public @Nullable PsiElement resolve() {
        ResolveResult[] results = multiResolve(false);
        if (results.length == 1) {
            return results[0].getElement();
        }
        return null; // 多个结果或没有结果时返回 null -> IDE 会弹出选择
    }

    @Override
    public ResolveResult @NotNull [] multiResolve(boolean incompleteCode) {
        Project project = myElement.getProject();

        // 查找项目中的所有TOML配置文件
        List<VirtualFile> configFiles = findConfigFiles(project);

        // 存储所有匹配的结果
        List<ResolveResult> results = new ArrayList<>();

        // 在配置文件中查找对应的键
        for (VirtualFile file : configFiles) {
            PsiFile psiFile = PsiManager.getInstance(project).findFile(file);
            if (psiFile instanceof TomlFile) {
                TomlKeyValue keyValue = findKeyValue((TomlFile) psiFile, configKey);
                if (keyValue != null) {
                    results.add(new PsiElementResolveResult(keyValue.getKey()));
                }
            }
        }

        return results.toArray(new ResolveResult[0]);
    }

    @Override
    public boolean isReferenceTo(@NotNull PsiElement element) {
        // 检查此引用是否指向指定的元素
        ResolveResult[] results = multiResolve(false);
        for (ResolveResult result : results) {
            if (result.getElement() == element) {
                return true;
            }
        }
        return false;
    }

    private List<VirtualFile> findConfigFiles(Project project) {

        // 查找项目中所有的TOML文件
        Collection<VirtualFile> files = FileTypeIndex.getFiles(TomlFileType.INSTANCE, GlobalSearchScope.projectScope(project));

        return new ArrayList<>(files);
    }

    private TomlKeyValue findKeyValue(TomlFile tomlFile, String key) {
        // 在TOML文件中递归查找键值对
        return findKeyValueRecursive(tomlFile, key);
    }

    private TomlKeyValue findKeyValueRecursive(PsiElement element, String key) {
        if (element instanceof TomlKeyValue) {
            TomlKeyValue keyValue = (TomlKeyValue) element;
            if (keyValue.getKey().getText().equals(key)) {
                return keyValue;
            }
            // 处理嵌套键，如"hbase.table_navi_detail"
            //String fullName = getFullName(keyValue);
            String fullName = TomlKeyUtils.getFullName(keyValue);
            if (fullName.equals(key)) {
                return keyValue;
            }
        }

        // 递归搜索子元素
        for (PsiElement child : element.getChildren()) {
            TomlKeyValue result = findKeyValueRecursive(child, key);
            if (result != null) {
                return result;
            }
        }

        return null;
    }


    @Override
    public Object @NotNull [] getVariants() {
        // 返回代码补全建议
        return new Object[0];
    }
}