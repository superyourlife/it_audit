package com.szkingdom.module.dataReport.util;

import org.apache.commons.lang3.StringUtils;

import java.util.Collection;

/**
 * 按填报页面的选项名称识别字典单选和多选值。
 */
public final class DictionarySelection {

    /** 此工具类仅提供静态方法。 */
    private DictionarySelection() {
    }

    /**
     * 检查选项中是否包含“其他”或“其它”。字符串按中英文逗号拆分，再逐项去除首尾空白。
     *
     * @param value 单选字符串、逗号分隔的多选字符串或包含选项的集合
     * @return 任一选项匹配时返回 {@code true}，空值或不匹配时返回 {@code false}
     */
    public static boolean hasOther(Object value) {
        if (value instanceof Collection<?> options) {
            return options.stream().anyMatch(DictionarySelection::hasOther);
        }
        if (!(value instanceof String selection) || StringUtils.isBlank(selection)) {
            return false;
        }
        for (String option : StringUtils.split(selection, ",，")) {
            String name = option.trim();
            if ("其他".equals(name) || "其它".equals(name)) {
                return true;
            }
        }
        return false;
    }
}
