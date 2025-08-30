package com.argel.toml2go.util;

import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.toml.lang.psi.*;

public class TomlKeyUtils {


    public static String getFullName(TomlKeyValue keyValue) {
        StringBuilder fullName = new StringBuilder();
        PsiElement current = keyValue;

        // 向上遍历获取完整键名，参考TomlGoReference中的实现
        while (current != null && !(current instanceof PsiFile)) {
            if (current instanceof TomlKeyValue) {
                if (fullName.length() > 0) {
                    fullName.insert(0, ".");
                }
                // 获取键名
                TomlKey key = ((TomlKeyValue) current).getKey();
                if (key != null) {
                    fullName.insert(0, key.getText());
                }
            } else if (current instanceof TomlTable) {
                // 处理普通表
                TomlTableHeader header = ((TomlTable) current).getHeader();
                if (header != null) {
                    // 使用getText()方法获取表头的文本表示
                    String headerText = header.getText();
                    // 移除方括号并添加到fullName
                    if (headerText.startsWith("[") && headerText.endsWith("]")) {
                        headerText = headerText.substring(1, headerText.length() - 1);
                        if (fullName.length() > 0) {
                            fullName.insert(0, ".");
                        }
                        fullName.insert(0, headerText);
                    }
                }
            } else if (current instanceof TomlArrayTable) {
                // 处理数组表
                TomlTableHeader header = ((TomlArrayTable) current).getHeader();
                if (header != null) {
                    // 使用getText()方法获取表头的文本表示
                    String headerText = header.getText();
                    // 移除双方括号并添加到fullName
                    if (headerText.startsWith("[[") && headerText.endsWith("]]")) {
                        headerText = headerText.substring(2, headerText.length() - 2);
                        if (fullName.length() > 0) {
                            fullName.insert(0, ".");
                        }
                        fullName.insert(0, headerText);
                    }
                }
            }
            current = current.getParent();
        }

        String result = fullName.toString();
        System.out.println("getFullName key:" + keyValue.getKey().getText() + " ,result: " + result);
        return result;
    }
}
