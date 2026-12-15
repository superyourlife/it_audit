package com.szkingdom.module.sync.core;

import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.support.SyncJson;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 主键的文本形式：主键值按登记顺序组成 JSON 数组，例如 {@code ["1001"]}、{@code ["U01","R01","T1"]}。
 * 用于状态表、错误表、删除日志和接口报文。
 */
public final class PkKey {

    private PkKey() {
    }

    public static String of(List<String> values) {
        return SyncJson.writeString(values);
    }

    public static String of(SyncTable t, Map<String, String> row) {
        return of(values(t, row));
    }

    public static List<String> values(SyncTable t, Map<String, String> row) {
        List<String> values = new ArrayList<>(t.pk().size());
        for (String col : t.pk()) {
            String v = row.get(col);
            if (v == null) {
                throw new IllegalArgumentException(t.name() + " 的行缺少主键 " + col);
            }
            values.add(v);
        }
        return values;
    }

    public static List<String> parse(String key) {
        return SyncJson.readStringList(key);
    }
}
