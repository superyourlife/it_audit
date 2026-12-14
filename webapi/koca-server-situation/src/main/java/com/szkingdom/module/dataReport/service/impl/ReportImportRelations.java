package com.szkingdom.module.dataReport.service.impl;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.*;
import java.util.stream.Collectors;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;
import static com.szkingdom.module.dataReport.service.impl.ReportImportConversion.*;
import static com.szkingdom.module.dataReport.service.impl.ReportImportSheets.*;

/** 检查报送文件的同批引用，并验证合并底稿后继承的系统引用是否仍然有效。 */
final class ReportImportRelations {
    private final ReportImportConversion conversion;

    /** 接收装配后的表单状态和原始工作表行，供关联校验定位问题。 */
    ReportImportRelations(ReportImportConversion conversion) {
        this.conversion = conversion;
    }

    /** 先校验证书和商密评估关系，再检查任务范围内的系统机房与云平台引用。 */
    void check() {
        checkCertificatesAndCrypto();
        if (conversion.scope().contains(CATEGORY_IMPORTANT_SYSTEM)) {
            checkRoomsAndCloud();
        }
    }

    /** 核对同批表 5.1、5.2 与 6.1 的证书和系统名称，并处理替换等保明细带来的旧引用或评估清空。 */
    private void checkCertificatesAndCrypto() {
        var levelRows = conversion.rows(LEVEL);
        var cryptoRows = conversion.rows(CRYPTO);
        var systemRows = conversion.rows(SYSTEM);
        var eligible = levelRows.stream().filter(row -> LEVEL3_LIST.contains(text(row.data(), "classificationLevel"))).toList();
        var certificates = levelRows.stream().filter(row -> {
            String value = text(row.data(), "filingCertificateNo");
            return !value.isBlank() && !"无".equals(value);
        }).toList();
        conversion.unique(certificates, 1);
        conversion.unique(eligible, 0);
        conversion.unique(cryptoRows, 0);

        Map<String, Located> certificateIndex = certificates.stream()
                .collect(Collectors.toMap(row -> row.row().value(1), row -> row, (left, right) -> left));
        for (Located system : systemRows) {
            String level = text(system.data(), "protectionLevel");
            if (!requiresCertificate(level)) continue;
            if (!conversion.scope().contains(CATEGORY_LEVEL_PROTECTION)) {
                conversion.error(system.row(), 8, "TASK_SCOPE", "校验证书须在当前任务中下发表5.1");
                continue;
            }
            String certificate = text(system.data(), "certificateNo");
            Located matched = certificateIndex.get(certificate);
            if (matched == null) {
                conversion.error(system.row(), 8, "RELATION", "证书编号须在同一工作簿的表5.1正式明细中唯一匹配");
            } else if (!level.equals(text(matched.data(), "classificationLevel"))) {
                conversion.error(system.row(), 7, "RELATION", "等保级别与表5.1第" + matched.row().number() + "行C列不一致");
                conversion.error(matched.row(), 2, "RELATION", "等保级别与表6.1第" + system.row().number() + "行H列不一致");
            }
        }

        if (!levelRows.isEmpty() && conversion.scope().contains(CATEGORY_IMPORTANT_SYSTEM)) {
            for (JsonNode system : elements(conversion.form(CATEGORY_IMPORTANT_SYSTEM))) {
                String name = text(system, "name");
                if (conversion.origins(name).containsKey(SYSTEM)) continue;
                String level = text(system, "protectionLevel");
                if (!requiresCertificate(level)) continue;
                Located matched = certificateIndex.get(text(system, "certificateNo"));
                if (matched == null || !level.equals(text(matched.data(), "classificationLevel"))) {
                    conversion.inheritedError(SYSTEM, 8, name, "沿用的等保证书编号或级别在导入后的表5.1中无匹配记录");
                }
            }
        }

        Map<String, Located> requiredNames = eligible.stream().filter(item -> item.row().has(0))
                .collect(Collectors.toMap(item -> item.row().value(0), item -> item, (left, right) -> left));
        Set<String> assessed = new HashSet<>();
        if (!levelRows.isEmpty() && eligible.isEmpty() && !conversion.scope().contains(CATEGORY_CRYPTO_ASSESSMENT)) return;
        if (!levelRows.isEmpty() && eligible.isEmpty()) {
            if (cryptoRows.isEmpty()) {
                conversion.replace(CATEGORY_CRYPTO_ASSESSMENT, CRYPTO, conversion.emptyArray());
            } else {
                conversion.error(cryptoRows.get(0).row(), 0, "RELATION",
                        "本次导入的表5.1中没有等保三级及以上系统，请清空表5.2的填报内容后重新上传。");
            }
            return;
        }
        for (Located assessment : cryptoRows) {
            String name = assessment.row().value(0);
            if (!conversion.scope().contains(CATEGORY_LEVEL_PROTECTION)) {
                conversion.error(assessment.row(), 0, "TASK_SCOPE", "当前任务须下发表5.1");
            } else if (!requiredNames.containsKey(name)) {
                conversion.error(assessment.row(), 0, "RELATION", "请填写同一工作簿表5.1中三级及以上系统备案名称");
            } else {
                assessed.add(name);
            }
        }
        if (conversion.scope().contains(CATEGORY_CRYPTO_ASSESSMENT) && !conversion.hasSheet(CRYPTO)) return;
        for (var entry : requiredNames.entrySet()) {
            if (assessed.contains(entry.getKey())) continue;
            String message = conversion.scope().contains(CATEGORY_CRYPTO_ASSESSMENT)
                    ? "请在表5.2补填该系统的商用密码应用安全评估情况" : "当前任务须下发表5.2";
            conversion.error(entry.getValue().row(), 0, "RELATION", message);
        }
    }

    /** 使用合并后的机房和云平台清单检查上传行，来源表替换时也检查继承的系统引用。 */
    private void checkRoomsAndCloud() {
        boolean roomsChanged = conversion.replaced(CATEGORY_COMPUTER_ROOM);
        boolean cloudsChanged = conversion.replaced(CATEGORY_CLOUD_PLATFORM);
        Set<String> rooms = roomsChanged || !conversion.rows(BACKUP).isEmpty()
                ? sourceNames(ROOM, "roomName") : Set.of();
        Set<String> clouds = cloudsChanged || !conversion.rows(SUPPLY).isEmpty()
                ? sourceNames(CLOUD, "cloudName") : Set.of();
        for (JsonNode system : elements(conversion.form(CATEGORY_IMPORTANT_SYSTEM))) {
            String name = text(system, "name");
            var origins = conversion.origins(name);
            if (roomsChanged || origins.containsKey(BACKUP)) {
                List<ExcelRow> rows = origins.getOrDefault(BACKUP, List.of());
                reference(system, name, "mainRoom", BACKUP, 1, rooms, rows, false, "主机房");
                reference(system, name, "localDrRoom", BACKUP, 2, rooms, rows, true, "同城灾备机房");
                reference(system, name, "remoteDrRoom", BACKUP, 4, rooms, rows, true, "异地灾备机房");
            }
            if (cloudsChanged || origins.containsKey(SUPPLY)) {
                List<ExcelRow> rows = origins.getOrDefault(SUPPLY, List.of()).stream()
                        .filter(row -> "云平台".equals(row.value(1))).toList();
                reference(system, name, "cloudVendor", SUPPLY, 2, clouds, rows, true, "云平台");
            }
        }
    }

    /** 收集引用来源的名称，并报告底稿中重复的名称。 */
    private Set<String> sourceNames(Spec spec, String field) {
        Set<String> names = new HashSet<>();
        for (JsonNode data : elements(conversion.form(spec.category()))) {
            String value = text(data, field);
            if (!value.isEmpty() && !names.add(value) && !conversion.replaced(spec.category())) {
                conversion.inheritedError(spec, 0, value, "底稿关联项名称重复");
            }
        }
        return names;
    }

    /** 检查系统引用是否出现在来源清单中，并按上传单元格或底稿记录定位冲突。 */
    private void reference(JsonNode system, String name, String property, Spec spec, int col, Set<String> source,
                           List<ExcelRow> rows, boolean allowNone, String label) {
        String value = text(system, property);
        if (value.isEmpty() || (allowNone && "无".equals(value)) || source.contains(value)) return;
        String message = label + "「" + value + "」不在本次导入后的清单中";
        if (rows.isEmpty()) conversion.inheritedError(spec, col, name, message);
        else conversion.error(rows.get(0), col, "RELATION", message);
    }
}

