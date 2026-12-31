package com.szkingdom.module.warnNotice;

import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.util.NoticeFormTemplate;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class NoticeFormTest {

    @Test
    void 默认模板只有字段名和说明_不预设字典和格式() {
        NoticeForm f = NoticeFormTemplate.defaults();
        assertEquals(6, f.getFields().size());
        assertTrue(f.getFields().stream().allMatch(x -> "text".equals(x.getType()) && x.getDict().isEmpty() && x.getMin() == null && x.getMax() == null));
        assertTrue(f.getFields().get(0).isRequired());
        assertFalse(f.getFields().get(5).isRequired());
        assertFalse(f.getFields().get(0).getInstruction().isBlank());
        assertDoesNotThrow(f::validate);
    }

    @Test
    void 提交时按字段类型_范围_必填检查() {
        NoticeForm f = new NoticeForm();
        f.setFields(List.of(field("f1", "名称", "text"), field("f2", "类别", "single"), field("f3", "比例", "percent"), field("f4", "日期", "date")));
        f.getFields().get(1).setDict(List.of("甲", "乙"));
        f.getFields().get(2).setMin("0");
        f.getFields().get(2).setMax("100");
        f.getFields().get(3).setRequired(false);
        Map<String, Object> row = new HashMap<>(Map.of("f1", "自查", "f2", "乙", "f3", "50"));
        f.validateRows(List.of(row), true);
        assertThrows(RuntimeException.class, () -> f.validateRows(List.of(row, row), true));
        f.setMultiple(true);
        f.validateRows(List.of(row, row), true);
        row.put("f3", "101");
        f.validateRows(List.of(row), false);
        assertThrows(RuntimeException.class, () -> f.validateRows(List.of(row), true));
        row.put("f3", "50");
        row.put("f4", "2026-02-30");
        assertThrows(RuntimeException.class, () -> f.validateRows(List.of(row), true));
        assertThrows(RuntimeException.class, () -> f.validateRows(List.of(Map.of()), true));
    }

    private static NoticeForm.Field field(String id, String label, String type) {
        NoticeForm.Field f = new NoticeForm.Field();
        f.setId(id);
        f.setLabel(label);
        f.setType(type);
        f.setRequired(true);
        return f;
    }
}
