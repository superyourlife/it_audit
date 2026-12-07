/*
 * <p>文件名称: TechRiskObjectCategoryCodeRules.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import net.sourceforge.pinyin4j.PinyinHelper;

import java.util.List;
import java.util.Locale;

/** 对象分类编码生成规则。 */
public final class TechRiskObjectCategoryCodeRules {

    private static final int MAX_CODE_LENGTH = 64;

    private TechRiskObjectCategoryCodeRules() {
    }

    public static String createUniqueCode(String parentCode, String categoryName,
        List<String> existingCodes) {
        String nameCode = encodeName(categoryName);
        String generatedCode = parentCode == null || parentCode.isEmpty()
            ? nameCode : parentCode + "_" + nameCode;
        String baseCode = truncate(generatedCode, MAX_CODE_LENGTH);
        if (!existingCodes.contains(baseCode)) {
            return baseCode;
        }
        int suffix = 2;
        String suffixText = "_" + suffix;
        String candidate = truncate(baseCode, MAX_CODE_LENGTH - suffixText.length()) + suffixText;
        while (existingCodes.contains(candidate)) {
            suffix++;
            suffixText = "_" + suffix;
            candidate = truncate(baseCode, MAX_CODE_LENGTH - suffixText.length()) + suffixText;
        }
        return candidate;
    }

    static String encodeName(String categoryName) {
        StringBuilder code = new StringBuilder();
        char[] characters = categoryName.trim().toCharArray();
        for (char character : characters) {
            if (Character.isLetterOrDigit(character) && character < 128) {
                code.append(Character.toUpperCase(character));
            } else if (Character.isWhitespace(character) || character == '-'
                || character == '_') {
                appendSeparator(code);
            } else {
                String[] pinyinValues = PinyinHelper.toHanyuPinyinStringArray(character);
                if (pinyinValues != null && pinyinValues.length > 0
                    && !pinyinValues[0].isEmpty()) {
                    code.append(pinyinValues[0].substring(0, 1).toUpperCase(Locale.ROOT));
                }
            }
        }
        String result = trimSeparators(code.toString());
        return result.isEmpty() ? "CATEGORY" : result;
    }

    private static void appendSeparator(StringBuilder code) {
        if (code.length() > 0 && code.charAt(code.length() - 1) != '_') {
            code.append('_');
        }
    }

    private static String trimSeparators(String value) {
        int start = 0;
        int end = value.length();
        while (start < end && value.charAt(start) == '_') {
            start++;
        }
        while (end > start && value.charAt(end - 1) == '_') {
            end--;
        }
        return value.substring(start, end);
    }

    private static String truncate(String value, int maxLength) {
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
