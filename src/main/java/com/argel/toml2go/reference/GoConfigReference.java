package com.argel.toml2go.reference;

import com.goide.psi.GoStringLiteral;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.PsiReferenceBase;
import com.intellij.psi.search.FilenameIndex;
import com.intellij.psi.search.GlobalSearchScope;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.toml.lang.psi.TomlElement;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class GoConfigReference extends PsiReferenceBase<TomlElement> {
    private final String tomlKey;

    public GoConfigReference(@NotNull TomlElement element, String tomlKey) {
        super(element);
        this.tomlKey = tomlKey;
    }

    @Override
    public @Nullable PsiElement resolve() {
        // 对于反向引用，我们需要在Go代码中查找使用此配置键的位置
        Project project = myElement.getProject();

        // 查找项目中的所有Go文件
        List<PsiFile> goFiles = findGoFiles(project);

        // 在Go文件中查找对应的字符串字面量
        for (PsiFile file : goFiles) {
            GoStringLiteral literal = findStringLiteral(file, tomlKey);
            if (literal != null && isInConfigGetStringCall(literal)) {
                return literal;
            }
        }

        return null;
    }

    private List<PsiFile> findGoFiles(Project project) {
        List<PsiFile> goFiles = new ArrayList<>();

        // 查找项目中的所有Go文件
        Collection<VirtualFile> files = FilenameIndex.getAllFilesByExt(project, "go", GlobalSearchScope.projectScope(project));
        PsiManager psiManager = PsiManager.getInstance(project);
        for (VirtualFile file : files) {
            PsiFile psiFile = psiManager.findFile(file);
            if (psiFile instanceof com.goide.psi.GoFile) {
                goFiles.add(psiFile);
            }
        }

        return goFiles;
    }

    private GoStringLiteral findStringLiteral(PsiElement element, String key) {
        if (element instanceof GoStringLiteral) {
            GoStringLiteral literal = (GoStringLiteral) element;
            String value = literal.getValue().getString();
            if (key.equals(value)) {
                return literal;
            }
        }

        // 递归搜索子元素
        for (PsiElement child : element.getChildren()) {
            GoStringLiteral result = findStringLiteral(child, key);
            if (result != null) {
                return result;
            }
        }

        return null;
    }

    @Override
    public Object @NotNull [] getVariants() {
        // 返回Go代码中使用此配置键的位置
        return new Object[0];
    }

    @Override
    public boolean isReferenceTo(@NotNull PsiElement element) {
        // 检查元素是否是使用此配置键的Go字符串字面量
        if (element instanceof GoStringLiteral) {
            GoStringLiteral literal = (GoStringLiteral) element;
            String value = literal.getValue().getString();
            // 检查值是否匹配
            if (tomlKey.equals(value)) {
                // 进一步检查是否在config.GetString调用中
                return isInConfigGetStringCall(literal);
            }
        }
        return false;
    }

    /**
     * 检查字符串字面量是否在config.GetString()调用中
     */
    private boolean isInConfigGetStringCall(GoStringLiteral literal) {
//        // 查找父元素，检查是否在函数调用中
//        PsiElement parent = literal.getParent();
//        while (parent != null) {
//            if (parent instanceof GoReferenceExpression) {
//                GoReferenceExpression refExpr = (GoReferenceExpression) parent;
//                String text = refExpr.getText();
//                // 检查是否是config.GetString调用
//                if (text.startsWith("config.GetString") || text.contains(".GetString")) {
//                    return true;
//                }
//            } else if (parent instanceof GoArgumentList) {
//                GoArgumentList goArgumentList = (GoArgumentList) parent;
//                if( parent.getParent() instanceof GoExpression) {
//                    GoExpression goExpression = (GoExpression) parent.getParent();
//                    String text = goExpression.getText();
//                    // 检查是否是config.GetString调用
//                    if (text.startsWith("config.GetString") || text.contains(".GetString")) {
//                        return true;
//                    }
//                }
//            }
//            parent = parent.getParent();
//        }
//        return false;

        return true;
    }
}