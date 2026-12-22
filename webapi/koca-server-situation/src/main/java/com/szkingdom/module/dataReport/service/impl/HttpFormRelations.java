package com.szkingdom.module.dataReport.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.szkingdom.module.dataReport.http.vo.HttpReport.Problem;

import java.util.*;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;
import static com.szkingdom.module.dataReport.service.impl.HttpFormValidator.problem;
import static com.szkingdom.module.dataReport.service.impl.ReportImportConversion.elements;
import static com.szkingdom.module.dataReport.service.impl.ReportImportConversion.text;

/** 同批依赖按原始请求判断，跨表引用按合并后的草稿判断。只读底稿，不联动清空未传表单。 */
record HttpFormRelations(Set<String> scope, Map<String, JsonNode> base, Map<String, JsonNode> changes,
                         Map<String, String> paths, List<Problem> errors) {
    void check() {
        boolean systemsChanged = changes.containsKey(CATEGORY_IMPORTANT_SYSTEM);
        boolean levelsChanged = changes.containsKey(CATEGORY_LEVEL_PROTECTION);
        boolean cryptoChanged = changes.containsKey(CATEGORY_CRYPTO_ASSESSMENT);
        List<JsonNode> systems = rows(CATEGORY_IMPORTANT_SYSTEM);
        if (systemsChanged) {
            for (String code : List.of(CATEGORY_COMPUTER_ROOM, CATEGORY_CLOUD_PLATFORM)) {
                if (scope.contains(code)) require(CATEGORY_IMPORTANT_SYSTEM, code);
            }
            unique(CATEGORY_IMPORTANT_SYSTEM, systems, "name", "1060101");
        }
        if (cryptoChanged) require(CATEGORY_CRYPTO_ASSESSMENT, CATEGORY_LEVEL_PROTECTION);
        if (systemsChanged && systems.stream().anyMatch(this::needsCertificate)) {
            require(CATEGORY_IMPORTANT_SYSTEM, CATEGORY_LEVEL_PROTECTION);
        }
        if (levelsChanged) checkLevels(systems, systemsChanged, cryptoChanged);
        if (needsReferenceCheck(systemsChanged, CATEGORY_COMPUTER_ROOM)) {
            var rooms = unique(CATEGORY_COMPUTER_ROOM, rows(CATEGORY_COMPUTER_ROOM), "roomName", "1120101");
            checkNames(systems, rooms, "mainRoom", "1060301", "主机房");
            checkNames(systems, rooms, "localDrRoom", "1060302", "同城灾备机房");
            checkNames(systems, rooms, "remoteDrRoom", "1060304", "异地灾备机房");
        }
        if (needsReferenceCheck(systemsChanged, CATEGORY_CLOUD_PLATFORM)) {
            var clouds = unique(CATEGORY_CLOUD_PLATFORM, rows(CATEGORY_CLOUD_PLATFORM), "cloudName", "1120201");
            checkNames(systems, clouds, "cloudVendor", "1060409", "云平台");
        }
    }

    // 已提示同批缺表时不再逐行重复报错。任务未下发的来源表仍可引用底稿。
    private boolean needsReferenceCheck(boolean systemsChanged, String source) {
        return changes.containsKey(source) || (systemsChanged && !scope.contains(source));
    }

    private boolean needsCertificate(JsonNode row) {
        return ReportImportSheets.requiresCertificate(text(row, "protectionLevel"));
    }

    private void require(String source, String dependency) {
        if (changes.containsKey(dependency)) return;
        String label = categoryName(dependency) + "（" + dependency + "）";
        boolean assigned = scope.contains(dependency);
        errors.add(problem(source, paths.get(source), null, assigned ? "MISSING_RELATED_FORM" : "TASK_SCOPE",
                (assigned ? "请同批报送" : "当前任务须下发") + label));
    }

    private List<JsonNode> rows(String code) {
        return elements(changes.getOrDefault(code, base.get(code)));
    }

    private void checkLevels(List<JsonNode> systems, boolean systemsChanged, boolean cryptoChanged) {
        var levels = elements(changes.get(CATEGORY_LEVEL_PROTECTION).path("levelProtectionSystems"));
        Map<String, String> certificates = new HashMap<>();
        Set<String> eligible = new LinkedHashSet<>();
        for (int i = 0; i < levels.size(); i++) {
            var row = levels.get(i);
            String cert = text(row, "filingCertificateNo");
            String level = text(row, "classificationLevel");
            String name = text(row, "filedSystemName");
            String path = paths.get(CATEGORY_LEVEL_PROTECTION) + ".levelProtectionSystems[" + i + "].";
            if (!cert.isEmpty() && !"无".equals(cert) && certificates.putIfAbsent(cert, level) != null) {
                errors.add(problem(CATEGORY_LEVEL_PROTECTION, path + "filingCertificateNo", "2010103",
                        "RELATION", "备案证书编号重复"));
            }
            if (LEVEL3_LIST.contains(level) && !name.isEmpty() && !eligible.add(name)) {
                errors.add(problem(CATEGORY_LEVEL_PROTECTION, path + "filedSystemName", "2010102",
                        "RELATION", "三级及以上备案系统名称重复"));
            }
        }
        if (scope.contains(CATEGORY_IMPORTANT_SYSTEM)) {
            for (int i = 0; i < systems.size(); i++) {
                JsonNode system = systems.get(i);
                if (!needsCertificate(system)) continue;
                String level = certificates.get(text(system, "certificateNo"));
                if (!text(system, "protectionLevel").equals(level)) {
                    relation(CATEGORY_IMPORTANT_SYSTEM, i, level == null ? "certificateNo" : "protectionLevel",
                            level == null ? "1060106" : "1060105",
                            (systemsChanged ? "" : "底稿") + "系统的证书编号或级别与等保明细不匹配");
                }
            }
        }
        if (!scope.contains(CATEGORY_CRYPTO_ASSESSMENT)) {
            if (!eligible.isEmpty()) require(CATEGORY_LEVEL_PROTECTION, CATEGORY_CRYPTO_ASSESSMENT);
            return;
        }
        var assessments = rows(CATEGORY_CRYPTO_ASSESSMENT);
        var assessed = unique(CATEGORY_CRYPTO_ASSESSMENT, assessments, "systemName", "2010201");
        for (int i = 0; i < assessments.size(); i++) {
            if (!eligible.contains(text(assessments.get(i), "systemName"))) {
                relation(CATEGORY_CRYPTO_ASSESSMENT, i, "systemName", "2010201",
                        "商密评估系统须匹配等保三级及以上备案系统");
            }
        }
        if (cryptoChanged && !assessed.containsAll(eligible)) {
            errors.add(problem(CATEGORY_CRYPTO_ASSESSMENT, paths.get(CATEGORY_CRYPTO_ASSESSMENT),
                    "2010201", "RELATION", "商密评估未覆盖全部三级及以上备案系统"));
        }
    }

    private Set<String> unique(String code, List<JsonNode> rows, String field, String indicator) {
        Set<String> keys = new HashSet<>();
        for (int i = 0; i < rows.size(); i++) {
            String key = text(rows.get(i), field);
            if (!key.isEmpty() && !keys.add(key)) relation(code, i, field, indicator, categoryName(code) + "名称重复");
        }
        return keys;
    }

    private void checkNames(List<JsonNode> systems, Set<String> names, String field, String indicator, String label) {
        if (!scope.contains(CATEGORY_IMPORTANT_SYSTEM)) return;
        for (int i = 0; i < systems.size(); i++) {
            String name = text(systems.get(i), field);
            if (name.isEmpty() || names.contains(name) || !"mainRoom".equals(field) && "无".equals(name)) continue;
            relation(CATEGORY_IMPORTANT_SYSTEM, i, field, indicator, label + "名称在报送后的清单中不存在");
        }
    }

    private void relation(String code, int index, String field, String indicator, String message) {
        String path = paths.getOrDefault(code, "base." + code);
        errors.add(problem(code, path + "[" + index + "]." + field, indicator, "RELATION", message));
    }
}
