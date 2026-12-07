package com.szkingdom.module.warnNotice.model;

import com.szkingdom.koca.core.exception.BizException;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Data
public class NoticeForm {
    private boolean multiple;
    private String filename;
    private List<Field> fields = new ArrayList<>();
    private static final Set<String> TYPES = Set.of("text","textarea","email","integer","decimal","percent","date","month","single","multi");

    @Data
    public static class Field {
        private String id, label, instruction, type, min, max;
        private boolean required;
        private List<String> dict = new ArrayList<>();
    }

    public void validate() {
        check(fields != null && !fields.isEmpty() && fields.size() <= 200, "请配置 1 至 200 个字段");
        Set<String> ids = new HashSet<>(), names = new HashSet<>();
        for (Field f : fields) {
            check(f != null && f.id != null && f.id.matches("[A-Za-z][A-Za-z0-9_]{0,63}") && ids.add(f.id), "字段标识无效或重复");
            check(!Set.of("constructor","prototype","toString","valueOf","hasOwnProperty").contains(f.id), "字段标识不可用");
            check(f.label != null && !f.label.isBlank() && f.label.length() <= 100 && names.add(f.label.trim()), "字段名称不能为空、重复或超过 100 字");
            check(f.type != null && TYPES.contains(f.type), "不支持的字段类型");
            check(f.instruction == null || f.instruction.length() <= 2000, "填报说明过长");
            if (Set.of("single","multi").contains(f.type)) {
                check(f.dict != null && !f.dict.isEmpty() && f.dict.size() <= 300 && f.dict.stream().allMatch(x -> x != null && !x.isBlank() && x.length() <= 200)
                    && new HashSet<>(f.dict).size() == f.dict.size(), f.label + "：请配置非空、不重复的选项");
            } else {
                BigDecimal lo = bound(f, f.min), hi = bound(f, f.max);
                check(lo == null || hi == null || lo.compareTo(hi) <= 0, f.label + "：最小值不能大于最大值");
            }
        }
    }

    private static BigDecimal bound(Field f, String s) {
        if (s == null || s.isBlank()) return null;
        try {
            if ("date".equals(f.type)) return BigDecimal.valueOf(LocalDate.parse(s).toEpochDay());
            if ("month".equals(f.type)) return BigDecimal.valueOf(YearMonth.parse(s).atDay(1).toEpochDay());
            BigDecimal n = new BigDecimal(s);
            if (Set.of("text","textarea","email").contains(f.type)) check(n.signum() >= 0 && n.stripTrailingZeros().scale() <= 0, f.label + "：长度必须是非负整数");
            return n;
        } catch (IllegalArgumentException | java.time.DateTimeException ex) {
            throw error(f.label + "：范围格式错误");
        }
    }

    public void validateRows(List<Map<String,Object>> rows, boolean submit) {
        check(rows != null && !rows.isEmpty() && rows.size() <= (multiple ? 1000 : 1), "明细条数不符合配置");
        Map<String,Field> allowed = new HashMap<>();
        fields.forEach(f -> allowed.put(f.id, f));
        for (int i = 0; i < rows.size(); i++) {
            Map<String,Object> row = rows.get(i);
            check(row != null && allowed.keySet().containsAll(row.keySet()), "包含无效字段");
            for (Field f : fields) {
                Object v = row.get(f.id);
                String prefix = "第 " + (i + 1) + " 条 · " + f.label + "：";
                if (v == null || v instanceof String && ((String)v).isBlank() || v instanceof List && ((List<?>)v).isEmpty()) {
                    check(!submit || !f.required, prefix + "必填");
                    continue;
                }
                if ("multi".equals(f.type)) {
                    check(v instanceof List && ((List<?>)v).size() <= 300 && ((List<?>)v).stream().allMatch(x -> x instanceof String && f.dict.contains(x)), prefix + "选项无效");
                    continue;
                }
                check(v instanceof String || v instanceof Number, prefix + "值格式错误");
                String s = v.toString().trim();
                check(s.length() <= 32000, prefix + "内容过长");
                if (!submit) continue;
                BigDecimal n;
                try {
                    switch (f.type) {
                        case "single": check(f.dict.contains(s), prefix + "选项无效"); continue;
                        case "integer": check(s.matches("[+-]?\\d+"), prefix + "请输入整数"); n = new BigDecimal(s); break;
                        case "decimal": case "percent": n = new BigDecimal(s); break;
                        case "date": n = BigDecimal.valueOf(LocalDate.parse(s).toEpochDay()); break;
                        case "month": n = BigDecimal.valueOf(YearMonth.parse(s).atDay(1).toEpochDay()); break;
                        default:
                            if ("email".equals(f.type)) check(s.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"), prefix + "邮箱格式不正确");
                            n = BigDecimal.valueOf(s.length());
                    }
                } catch (IllegalArgumentException | java.time.DateTimeException ex) { throw error(prefix + "格式不正确"); }
                BigDecimal lo = bound(f, f.min), hi = bound(f, f.max);
                check((lo == null || n.compareTo(lo) >= 0) && (hi == null || n.compareTo(hi) <= 0), prefix + "超出配置范围");
            }
        }
    }
    public static BizException error(String message) { return new BizException("200001", message); }
    private static void check(boolean ok, String message) { if (!ok) throw error(message); }
}
