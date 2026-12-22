package com.szkingdom.module.dataReport.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.dao.IndicatorDataDao;
import com.szkingdom.module.dataReport.http.vo.HttpReport.Option;
import com.szkingdom.module.dataReport.http.vo.HttpReport.Problem;
import com.szkingdom.module.dataReport.util.DictionarySelection;
import com.szkingdom.module.dataReport.util.IndicatorReportExportConfigUtil;
import com.szkingdom.module.dataReport.vo.response.DictItemInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;

/** 查询与预检共享字段路径；同一字典可以被多个不同指标引用。 */
@Component
@RequiredArgsConstructor
public class ReportDictionaries {
    private final IndicatorDataDao dao;

    private record Field(String form, String path, String name, String indicator, String dictionary,
                         String customField) {
        Field(String form, String path, String name, String indicator, String dictionary) {
            this(form, path, name, indicator, dictionary, findCustomField(form, path));
        }

        // 初始化时只解析一次 DTO 注解，嵌套产品的补充字段由 customValueField 指定。
        private static String findCustomField(String form, String path) {
            Class<?> type = IndicatorReportExportConfigUtil.getCategoryExportConfig(form).targetType();
            try {
                for (String part : path.substring(path.indexOf('.') + 1).split("\\.")) {
                    var field = type.getDeclaredField(part.replace("[]", ""));
                    if (part.endsWith("[]")) {
                        type = ResolvableType.forField(field).getGeneric(0).toClass();
                        continue;
                    }
                    var code = field.getAnnotation(IndicatorCode.class);
                    if (code == null || !code.customValueWhenOther()) return null;
                    return code.customValueField().isBlank() ? part + "Value" : code.customValueField();
                }
                return null;
            } catch (NoSuchFieldException e) {
                throw new IllegalStateException("字典字段未匹配表单 DTO：" + form + " " + path, e);
            }
        }
    }

    // 对应 docs/frontend-form-field-mapping.md。产品容器和 dictValue 合并，null 字典表示固定是/否。
    private static final List<Field> FIELDS = List.of(
        new Field("1010000", "data.haveSub", "是否有科技子公司", "1010108", null),
        new Field("1020400", "data[].type", "部门职责类型", "1020402", "DEPT_DUTY_TYPE"),
        new Field("1120100", "data[].roomLevels", "机房等级", "1120102", "COMPUTER_ROOM_LEVEL"),
        new Field("1120100", "data[].operateMode", "机房运营模式", "1120103", "ROOM_OPERATE_MODE"),
        new Field("1120200", "data[].cloudType", "云类型", "1120202", "CLOUD_TYPE"),
        new Field("1120200", "data[].brand", "云平台信息技术服务商名称", "1120203", "CLOUD_VENDOR"),
        new Field("1120200", "data[].isDomestic", "是否国产", "1120205", null),
        new Field("1120400", "data[].type", "网络设备类型", "1120401", "NETWORK_DEVICE_TYPE"),
        new Field("1120400", "data[].vendor", "网络设备供应商名称", "1120402", "NETWORK_DEV_VENDOR"),
        new Field("1120400", "data[].isDomestic", "是否国产", "1120404", null),
        new Field("1120500", "data.networkSecurityProducts[].networkSecurityType", "网络安全产品类型", "1120501", "NETWORK_SEC_DEVICE_TYPE"),
        new Field("1120500", "data.networkSecurityProducts[].networkSecurityVendor", "网络安全产品供应商名称", "1120502", "NETWORK_SEC_DEVICE_VENDOR"),
        new Field("1120500", "data.networkSecurityProducts[].isDomestic", "是否国产", "1120525", null),
        new Field("1120500", "data.endpointSecurityProducts[].endpointSecurityType", "主机/终端安全产品类型", "1120504", "HOST_SEC_TYPE"),
        new Field("1120500", "data.endpointSecurityProducts[].endpointSecurityVendor", "主机/终端安全产品供应商名称", "1120505", "NETWORK_SEC_DEVICE_VENDOR"),
        new Field("1120500", "data.endpointSecurityProducts[].isDomestic", "是否国产", "1120526", null),
        new Field("1120500", "data.dataSecurityProducts[].dataSecurityType", "数据安全产品类型", "1120507", "DATA_SEC_TYPE"),
        new Field("1120500", "data.dataSecurityProducts[].dataSecurityVendor", "数据安全产品供应商名称", "1120508", "NETWORK_SEC_DEVICE_VENDOR"),
        new Field("1120500", "data.dataSecurityProducts[].isDomestic", "是否国产", "1120527", null),
        new Field("1120500", "data.developmentSecurityProducts[].developmentSecurityType", "开发安全产品类型", "1120510", "DEVELOP_SEC_TYPE"),
        new Field("1120500", "data.developmentSecurityProducts[].developmentSecurityVendor", "开发安全产品供应商名称", "1120511", "NETWORK_SEC_DEVICE_VENDOR"),
        new Field("1120500", "data.developmentSecurityProducts[].isDomestic", "是否国产", "1120528", null),
        new Field("1120500", "data.cloudSecurityProducts[].cloudSecurityType", "云安全产品类型", "1120513", "CLOUD_SEC_TYPE"),
        new Field("1120500", "data.cloudSecurityProducts[].cloudSecurityVendor", "云安全产品供应商名称", "1120514", "NETWORK_SEC_DEVICE_VENDOR"),
        new Field("1120500", "data.cloudSecurityProducts[].isDomestic", "是否国产", "1120529", null),
        new Field("1120500", "data.applicationSecurityProducts[].applicationSecurityType", "应用安全产品类型", "1120516", "APP_SEC_TYPE"),
        new Field("1120500", "data.applicationSecurityProducts[].applicationSecurityVendor", "应用安全产品供应商名称", "1120517", "NETWORK_SEC_DEVICE_VENDOR"),
        new Field("1120500", "data.applicationSecurityProducts[].isDomestic", "是否国产", "1120530", null),
        new Field("1120500", "data.securityManagementOperationProducts[].securityManagementOperationType", "安全管理和运营产品类型", "1120519", "SEC_OPERA_TYPE"),
        new Field("1120500", "data.securityManagementOperationProducts[].securityManagementOperationVendor", "安全管理和运营产品供应商名称", "1120520", "NETWORK_SEC_DEVICE_VENDOR"),
        new Field("1120500", "data.securityManagementOperationProducts[].isDomestic", "是否国产", "1120531", null),
        new Field("1120500", "data.securityServices[].securityServiceType", "安全服务类型", "1120522", "SEC_SER_TYPE"),
        new Field("1120500", "data.securityServices[].securityServiceVendor", "安全服务供应商名称", "1120523", "NETWORK_SEC_DEVICE_VENDOR"),
        new Field("1120500", "data.securityServices[].isDomestic", "是否国产", "1120532", null),
        new Field("1060000", "data[].category", "重要信息系统系统类别", "1060102", "SYS_CATEGORY"),
        new Field("1060000", "data[].businessType", "重要信息系统的业务类别", "1060111", "SYS_BUSINESS_TYPE"),
        new Field("1060000", "data[].critical", "是否是关基", "1060103", null),
        new Field("1060000", "data[].realTimeSystem", "是否是实时信息系统", "1060104", null),
        new Field("1060000", "data[].protectionLevel", "等级保护级别", "1060105", "ISOP_LEVEL"),
        new Field("1060000", "data[].devMode", "开发模式", "1060108", "DEV_MODE"),
        new Field("1060000", "data[].backupType", "数据备份类型", "1060306", "DATA_BACKUP_TYPE"),
        new Field("1060000", "data[].backupFrequency", "数据备份频率", "1060307", "BACKUP_FREQ"),
        new Field("1060000", "data[].backupVerifyFrequency", "备份验证频率", "1060308", "BACKUP_FREQ"),
        new Field("1060000", "data[].backupLevel", "系统备份能力等级", "1060309", "SYS_BACKUP_CAP_LEVEL"),
        new Field("1060000", "data[].faultResponseLevel", "故障应对能力分级", "1060316", "SYS_BACKUP_CAP_LEVEL"),
        new Field("1060000", "data[].disasterResponseLevel", "灾难应对能力分级", "1060317", "SYS_BACKUP_CAP_LEVEL"),
        new Field("1060000", "data[].majorDisasterResponseLevel", "重大灾难应对能力分级", "1060318", "SYS_BACKUP_CAP_LEVEL"),
        new Field("1060000", "data[].os[].dictValue", "操作系统", "os", "OS_PROD"),
        new Field("1060000", "data[].os[].isDomestic", "是否国产", null, null),
        new Field("1060000", "data[].db[].dictValue", "数据库", "db", "DB_PROD"),
        new Field("1060000", "data[].db[].isDomestic", "是否国产", null, null),
        new Field("1060000", "data[].middleware[].dictValue", "中间件", "middleware", "MID_PROD"),
        new Field("1060000", "data[].middleware[].isDomestic", "是否国产", null, null),
        new Field("1060000", "data[].cpu[].dictValue", "中央处理器", "cpu", "CPU_PROD"),
        new Field("1060000", "data[].cpu[].isDomestic", "是否国产", null, null),
        new Field("1060000", "data[].serverVendor[].dictValue", "服务器厂商", "serverVendor", "SERVER_VENDOR"),
        new Field("1060000", "data[].serverVendor[].isDomestic", "是否国产", null, null),
        new Field("1060000", "data[].tradingSettlement", "是否属于交易结算类系统", "1060601", null),
        new Field("1060000", "data[].systemCategories", "系统类别", "1060602", "SYS_STRESS_TEST_CATEGORY"),
        new Field("1060000", "data[].vulnScanFrequency", "漏洞扫描频率", "1060701", "SEC_CHECK_FREQ"),
        new Field("1060000", "data[].pentestFrequency", "渗透测试频率", "1060702", "SEC_CHECK_FREQ"),
        new Field("1060000", "data[].emergencyDrill[].drillScope", "应急演练场景范围", "1060802", "EMER_DRILL_SCENE"),
        new Field("1080000", "data[].devMode", "开发模式", "1080102", "DEV_MODE"),
        new Field("1090000", "data[].buildMode", "建设模式", "1090102", "BUILD_MODE"),
        new Field("1090000", "data[].isDomestic", "是否国产", "1090113", null),
        new Field("1090000", "data[].mainFunction", "主要功能", "1090104", "AI_MAIN_FUNC"),
        new Field("1090000", "data[].scenario", "应用场景", "1090105", "AI_APPLY_SCENE"),
        new Field("1090000", "data[].appMode", "应用模式", "1090106", "AI_APPLY_SER_MOD"),
        new Field("1090000", "data[].serviceScale", "服务对象数量级", "1090107", "SERVICE_OBJECT_SCALE"),
        new Field("1090000", "data[].tradingExecution", "是否涉及交易执行", "1090108", null),
        new Field("1090000", "data[].securityAssessmentDone", "是否开展安全评估", "1090201", null),
        new Field("1090000", "data[].filed", "是否已向监管部门备案", "1090301", null),
        new Field("1100000", "data[].name", "数据名称", "1100101", "DATA_NAME_TYPE"),
        new Field("1100000", "data[].category", "数据分类", "1100102", "CORE_DATA_CATEGORY"),
        new Field("1100000", "data[].storageSystems[].protectionLevel", "该系统的等保定级", "1100202", "ISOP_LEVEL"),
        new Field("1100000", "data[].cloudPlatform", "数据存储的云平台", "1100203", "DATA_STORE_CLOUD"),
        new Field("1100000", "data[].storageLocation", "数据存储的位置", "1100204", "DATA_STORE_LOC"),
        new Field("1100000", "data[].interactionDetails[].interaction", "与其他数据处理者的交互情况", "1100205", "DATA_PROC_INTERACT"),
        new Field("1100000", "data[].exportSecurityAssessmentFiled", "是否涉及数据出境", "1100301", null),
        new Field("1100000", "data[].riskAssessmentDone", "是否开展数据安全风险评估", "1100401", null),
        new Field("2010100", "data.coversAllInformationSystems", "是否覆盖公司所有信息系统", "2010101", null),
        new Field("2010100", "data.levelProtectionSystems[].classificationLevel", "等级保护定级级别", "2010104", "ISOP_LEVEL"),
        new Field("2010200", "data[].assessmentDone", "开展商用密码应用安全评估情况", "2010202", "CRYPTO_ASSESSMENT"),
        new Field("2010400", "data.participated", "是否参加攻防演习", "2010406", null),
        new Field("2010400", "data.drillDetails[].drillLevel", "参加的攻防演习活动级别", "2010401", "ATTACK_DEFENSE_DRILL_LEVEL"),
        new Field("2010500", "data[].type", "信息技术审计类型", "2010501", "IT_AUDIT_TYPE"),
        new Field("2010500", "data[].scope", "信息技术审计范围", "2010502", "IT_AUDIT_SCOPE"),
        new Field("2020100", "data[].critical", "是否为关键信息基础设施", "2020102", null),
        new Field("2020100", "data[].type", "变更类型", "2020103", "SYS_CHANGE_TYPE"),
        new Field("2020200", "data[].yearStartPlannedChange", "是否是年初计划变更事项", "2020208", null),
        new Field("2020200", "data[].type", "重大变更类型", "2020201", "SYS_CHANGE_TYPE"),
        new Field("2020200", "data[].emergency", "是否紧急变更", "2020205", null)
    );

    private static final Set<String> CSV = Set.of("SYS_CATEGORY", "IT_AUDIT_SCOPE", "DATA_BACKUP_TYPE",
            "EMER_DRILL_SCENE", "DATA_STORE_LOC");

    public List<Option> options(String orgCode, String code) {
        if (code == null || !INDICATOR_CODE_COLUMN_MAP.containsKey(code)) throw new BizException("200001", "表单代码不存在");
        var index = load(orgCode, Set.of(code));
        List<Option> result = new ArrayList<>();
        for (Field field : FIELDS) {
            if (!code.equals(field.form)) continue;
            for (Choice choice : index.getOrDefault(field.dictionary, Set.of())) {
                result.add(new Option(code, categoryName(code), field.name, choice.name, field.path,
                        field.indicator, field.dictionary, choice.parent));
            }
        }
        return result;
    }

    private record Choice(String name, String parent) {}

    /** 每次请求只查一次适用字典，避免跨机构缓存。 */
    private Map<String, Set<Choice>> load(String orgCode, Set<String> categories) {
        Set<String> codes = FIELDS.stream().filter(f -> categories.contains(f.form))
                .map(Field::dictionary).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, Set<Choice>> values = new HashMap<>();
        if (!codes.isEmpty()) {
            var items = new ArrayList<>(dao.selectImportDictionaries(orgCode, codes));
            items.sort(Comparator.comparing(DictItemInfo::getOrd, Comparator.nullsLast(Integer::compareTo))
                    .thenComparing(DictItemInfo::getItemCode, Comparator.nullsLast(String::compareTo)));
            for (DictItemInfo item : items) {
                if (item.getItemName() == null || item.getItemName().isBlank()) continue;
                if ("COMPUTER_ROOM_LEVEL".equals(item.getDictCode()) &&
                        (item.getParentItemName() == null || item.getParentItemName().isBlank())) continue;
                if ("CORE_DATA_CATEGORY".equals(item.getDictCode()) && item.getParentItemCode() != null) continue;
                values.computeIfAbsent(item.getDictCode(), key -> new LinkedHashSet<>())
                        .add(new Choice(item.getItemName(), item.getParentItemName()));
            }
        }
        values.put(null, new LinkedHashSet<>(List.of(new Choice("是", null), new Choice("否", null))));
        return values;
    }

    public void validate(String orgCode, Map<String, JsonNode> forms, Map<String, String> paths, List<Problem> errors) {
        var index = load(orgCode, forms.keySet());
        for (Field f : FIELDS) {
            if (!forms.containsKey(f.form)) continue;
            String[] parts = f.path.split("\\.");
            check(f, forms.get(f.form), paths.get(f.form), parts, 0, index.getOrDefault(f.dictionary, Set.of()), errors);
        }
    }

    private void check(Field f, JsonNode node, String path, String[] parts, int depth,
                       Set<Choice> choices, List<Problem> errors) {
        if (node == null || node.isNull()) return;
        if (parts[depth].endsWith("[]")) {
            if (!node.isArray()) return;
            for (int i = 0; i < node.size(); i++) {
                child(f, node.get(i), path + "[" + i + "]", parts, depth, choices, errors);
            }
        } else if (depth < parts.length - 1) {
            child(f, node, path, parts, depth, choices, errors);
        } else if (node.isArray()) {
            Set<String> seen = new HashSet<>();
            boolean tree = "COMPUTER_ROOM_LEVEL".equals(f.dictionary);
            for (int i = 0; i < node.size(); i++) {
                JsonNode value = node.get(i);
                Choice choice = tree
                        ? new Choice(value.path("itemName").asText(""), value.path("parentItemName").textValue())
                        : new Choice(value.asText(""), null);
                // 同一机房等级标准只能选一个等级。
                if (!seen.add(tree ? choice.parent : choice.name)
                        || !(tree ? choices.contains(choice) : matches(choices, choice.name))) {
                    invalid(f, path + "[" + i + "]", errors);
                }
            }
        } else if (!node.isTextual() || !node.asText().isBlank() && !validValue(f, choices, node.asText())) {
            invalid(f, path, errors);
        }
    }

    private void child(Field f, JsonNode parent, String path, String[] parts, int depth,
                       Set<Choice> choices, List<Problem> errors) {
        String property = parts[depth + 1].replace("[]", "");
        JsonNode value = parent.get(property);
        check(f, value, path + "." + property, parts, depth + 1, choices, errors);
        if (depth + 2 != parts.length || f.customField == null || value == null) return;
        if (CATEGORY_RISK_AUDIT.equals(f.form) && "未开展".equals(parent.path("type").asText())) return;
        boolean other = DictionarySelection.hasOther(value.textValue());
        for (JsonNode item : value) other |= DictionarySelection.hasOther(item.textValue());
        if (!other || !parent.path(f.customField).asText("").isBlank()) return;
        String customPath = path + "." + f.customField;
        if (errors.stream().noneMatch(e -> customPath.equals(e.fieldPath()))) {
            errors.add(new Problem(f.form, categoryName(f.form), customPath, f.indicator, "REQUIRED",
                    f.name + "选择「其他」时须填写具体内容"));
        }
    }

    private boolean validValue(Field f, Set<Choice> choices, String value) {
        if (matches(choices, value)) return true;
        if (f.dictionary == null || !CSV.contains(f.dictionary)) return false;
        Set<String> seen = new HashSet<>();
        for (String item : value.split("[,，]", -1)) {
            if (!seen.add(item.trim()) || !matches(choices, item.trim())) return false;
        }
        return true;
    }

    private boolean matches(Set<Choice> choices, String name) {
        return choices.stream().anyMatch(item -> item.name.equals(name));
    }

    private void invalid(Field f, String path, List<Problem> errors) {
        errors.add(new Problem(f.form, categoryName(f.form), path, f.indicator, "DICTIONARY",
                f.name + "的选项无效、重复或父项不匹配"));
    }
}
