package com.szkingdom.module.dataReport.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.szkingdom.module.dataReport.dto.form.*;
import com.szkingdom.module.dataReport.dto.form.LevelSon.*;
import com.szkingdom.module.dataReport.dto.form.netSec.*;
import com.szkingdom.module.dataReport.service.IndicatorDataService;
import com.szkingdom.module.dataReport.validator.IndicatorValidatable;
import com.szkingdom.module.dataReport.validator.ReportFieldValidation;
import com.szkingdom.module.dataReport.vo.response.DictItemInfo;
import com.szkingdom.module.dataReport.vo.response.ReportImportPreview;
import com.szkingdom.module.dataReport.vo.response.ReportImportPreview.Impact;
import com.szkingdom.module.dataReport.vo.response.ReportImportPreview.Problem;

import org.apache.poi.ss.util.CellReference;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;
import static com.szkingdom.module.dataReport.service.impl.ReportImportSheets.*;
import static com.szkingdom.module.dataReport.service.impl.ReportImportSheets.Dictionary;

/** 将上传工作表转换为数据报送表单，按底稿合并规则计算草稿和预检影响。 */
final class ReportImportConversion {
    private static final Map<Spec, Class<? extends IndicatorValidatable>> ROW_TYPES = Map.ofEntries(
            Map.entry(STAFF, StaffInput.class), Map.entry(GOVERNANCE, ItGovCommittee.class),
            Map.entry(LEADER, ItLeaderInfo.class), Map.entry(DEPARTMENT, DepartmentDutyInfo.class),
            Map.entry(INVESTMENT, CapitalInvestmentDTO.class), Map.entry(ROOM, ComputerRoomDTO.class),
            Map.entry(CLOUD, CloudPlatformInfo.class), Map.entry(DEVICE, NetDeviceInfo.class),
            Map.entry(LEVEL, LevelProtectionSystemInfo.class), Map.entry(CRYPTO, CryptoAssessmentDTO.class),
            Map.entry(CRITICAL, CriticalAssessmentDTO.class), Map.entry(DRILL, CyberDrillDetailDTO.class),
            Map.entry(AUDIT, RiskAuditDTO.class), Map.entry(WEBSITE, WebsiteDTO.class),
            Map.entry(AI, AiModelInfo.class), Map.entry(DATA, ImportantDataInfo.class),
            Map.entry(PLAN, ChangePlanDTO.class), Map.entry(CHANGE, ChangeRecordDTO.class));

    private static final Set<Spec> SINGLE_ROW = Set.of(STAFF, LEADER, INVESTMENT);
    private static final List<Spec> REGULAR = List.of(STAFF, LEADER, DEPARTMENT, INVESTMENT, ROOM,
            CLOUD, DEVICE, CRITICAL, AUDIT, WEBSITE, AI, DATA, PLAN, CHANGE);
    private static final Set<String> VENDOR_MODES = Set.of("联合开发", "外包开发", "外购");
    static final Map<String, Supply> SUPPLIES = Map.of(
            "操作系统", new Supply("os", "OS_PROD"), "数据库", new Supply("db", "DB_PROD"),
            "中间件", new Supply("middleware", "MID_PROD"), "中央处理器", new Supply("cpu", "CPU_PROD"),
            "服务器", new Supply("serverVendor", "SERVER_VENDOR"), "云平台", new Supply("cloudVendor", ""));

    static final Map<String, SecurityProduct> PRODUCTS = Map.of(
            "网络安全产品", new SecurityProduct("networkSecurityProducts", "networkSecurity", "NETWORK_SEC_DEVICE_TYPE", NetworkSecurityProductInfo.class),
            "主机/终端安全产品", new SecurityProduct("endpointSecurityProducts", "endpointSecurity", "HOST_SEC_TYPE", EndpointSecurityProductInfo.class),
            "数据安全产品", new SecurityProduct("dataSecurityProducts", "dataSecurity", "DATA_SEC_TYPE", DataSecurityProductInfo.class),
            "开发安全产品", new SecurityProduct("developmentSecurityProducts", "developmentSecurity", "DEVELOP_SEC_TYPE", DevelopmentSecurityProductInfo.class),
            "云安全产品", new SecurityProduct("cloudSecurityProducts", "cloudSecurity", "CLOUD_SEC_TYPE", CloudSecurityProductInfo.class),
            "应用安全产品", new SecurityProduct("applicationSecurityProducts", "applicationSecurity", "APP_SEC_TYPE", ApplicationSecurityProductInfo.class),
            "安全管理和运营产品", new SecurityProduct("securityManagementOperationProducts", "securityManagementOperation", "SEC_OPERA_TYPE", SecurityManagementOperationProductInfo.class),
            "安全服务", new SecurityProduct("securityServices", "securityService", "SEC_SER_TYPE", SecurityServiceInfo.class));
    static final List<String> INTERACTION_TYPES = List.of("对外提供给_", "委托_处理", "与_共同处理");

    private final ObjectMapper mapper;
    private final IndicatorDataService dataService;
    private final IndicatorReportRecordServiceImpl reports;
    private final OrgBasicInfoDTO org;
    private final Set<String> scope;
    private final Map<String, JsonNode> base;
    private final Dictionary dictionary;
    private final Map<Spec, List<ExcelRow>> sheets;
    private final ReportImportPreview result;
    private final Map<String, JsonNode> changes = new LinkedHashMap<>();
    private final Map<String, String> dataCategories = new HashMap<>();
    private final Map<ExcelRow, Set<Integer>> invalid = new HashMap<>();
    private final Map<Spec, List<Located>> converted = new LinkedHashMap<>();
    private final Map<String, Map<Spec, List<ExcelRow>>> systemOrigins = new LinkedHashMap<>();

    /** 关联转换后的业务数据与原始工作表行，供后续校验定位单元格。 */
    record Located(ExcelRow row, ObjectNode data) {}
    /** 软硬件类型对应的系统子表属性及产品字典编码。 */
    record Supply(String property, String dictionaryCode) {}
    /** 安全防护大类对应的结果属性、字段前缀、分类字典和校验类型。 */
    record SecurityProduct(String property, String prefix, String dictionaryCode,
                           Class<? extends IndicatorValidatable> type) {}

    /** 为一次预检绑定任务范围、底稿、字典和工作表数据。 */
    ReportImportConversion(ObjectMapper mapper, IndicatorDataService dataService,
                           IndicatorReportRecordServiceImpl reports, OrgBasicInfoDTO org,
                           Set<String> scope, Map<String, JsonNode> base, Dictionary dictionary,
                           Map<Spec, List<ExcelRow>> sheets, ReportImportPreview result) {
        this.mapper = mapper;
        this.dataService = dataService;
        this.reports = reports;
        this.org = org;
        this.scope = scope;
        this.base = base;
        this.dictionary = dictionary;
        this.sheets = sheets;
        this.result = result;
    }

    /** 先转换单元格，再组装各表单和系统子表，最后检查跨表引用并生成预检摘要。 */
    Map<String, JsonNode> convert() throws com.fasterxml.jackson.core.JsonProcessingException {
        for (var entry : sheets.entrySet()) {
            var spec = entry.getKey();
            if (spec == ORG) {
                entry.getValue().stream().filter(row -> row.number() != spec.firstRow())
                        .forEach(row -> error(row, firstOrgColumn(), "FORMAT", "请在第3行填写机构基本信息"));
            } else if (SINGLE_ROW.contains(spec)) {
                entry.getValue().stream().skip(1)
                        .forEach(row -> error(row, 0, "FORMAT", "该表单只接受一行数据"));
            }
            converted.put(spec, entry.getValue().stream().map(row -> new Located(row, fields(row))).toList());
        }
        for (Spec spec : REGULAR) regular(spec);
        orgAndAssessments();
        governance();
        internet();
        security();
        systems();
        new ReportImportRelations(this).check();
        summarize();
        return changes;
    }

    /** 取得本次上传的正式数据行及其转换结果，空表直接返回空清单。 */
    List<Located> rows(Spec spec) {
        return converted.getOrDefault(spec, List.of());
    }

    boolean hasSheet(Spec spec) {
        return sheets.containsKey(spec);
    }

    /** 返回已按任务下发范围和机构适用条件筛选的表单编码。 */
    Set<String> scope() { return scope; }

    /** 读取本次合并后的表单，优先使用本批替换数据，其次使用底稿。 */
    JsonNode form(String code) {
        return changes.getOrDefault(code, base.getOrDefault(code, mapper.nullNode()));
    }

    /** 判断本次是否明确替换或联动清空该表单，空页签继承底稿时返回否。 */
    boolean replaced(String code) { return changes.containsKey(code); }

    /** 按子表查询系统数据的原始填报行，用于区分上传内容与继承内容。 */
    Map<Spec, List<ExcelRow>> origins(String system) {
        return systemOrigins.getOrDefault(system, Map.of());
    }

    /** 保存拟替换的表单内容，并在首次登记时加入覆盖预览。 */
    void replace(String code, Spec spec, JsonNode data) {
        if (changes.put(code, data) == null) impact(code, spec, "REPLACE", null);
    }

    /** 将整表替换、记录移除或子表清空的影响写入预检清单。 */
    void impact(String code, Spec spec, String type, String record) {
        result.getImpacts().add(new Impact(code, spec.name(), type, record));
    }

    /** 用底稿业务记录名称定位关联冲突，底稿记录没有 Excel 行号。 */
    void inheritedError(Spec spec, int col, String record, String message) {
        result.getErrors().add(new Problem(spec.name(), null, column(col), indicator(spec, col), "RELATION", record + "：" + message));
    }

    /** 从工作表和列推导指标编码，登记可定位的预检错误。 */
    void error(ExcelRow row, int col, String type, String message) {
        error(row, col, indicator(row, col), type, message);
    }

    /** 记录带指标编码的错误，并标记该单元格供后续条件校验使用。 */
    private void error(ExcelRow row, int col, String code, String type, String message) {
        invalid.computeIfAbsent(row, key -> new HashSet<>()).add(col);
        problem(result, row.sheet(), row.number(), col, code, type, message);
    }

    /** 判断该单元格是否尚未出现错误，避免格式错误引发重复提示。 */
    boolean valid(ExcelRow row, int col) {
        return !invalid.getOrDefault(row, Set.of()).contains(col);
    }

    /** 定位当前任务最靠前的表 1 业务列，便于提示误填的数据行。 */
    private int firstOrgColumn() {
        if (scope.contains(CATEGORY_ORG_BASIC)) return 7;
        return scope.contains(CATEGORY_LEVEL_PROTECTION) ? 9 : 11;
    }

    /** 按列配置转换固定选项、字典、多选值和数值，保留可供后续联动使用的字段。 */
    private ObjectNode fields(ExcelRow row) {
        ObjectNode data = mapper.createObjectNode();
        for (int col = 0; col < row.sheet().columns().size(); col++) {
            if (!row.has(col)) continue;
            Column field = row.sheet().column(col);
            String value = row.value(col);
            String conversion = field.conversion();
            switch (conversion) {
                case "!" -> {
                    if (!Set.of("是", "否").contains(value)) error(row, col, "DICTIONARY", "请填写「是」或「否」");
                    else data.put(field.field(), value);
                }
                case "@" -> {
                    String domestic = switch (value) {
                        case "国内" -> "是";
                        case "国外" -> "否";
                        default -> null;
                    };
                    if (domestic == null || (!dictionary.items("D_051", null).isEmpty()
                            && dictionary.find("D_051", domestic, null) == null)) {
                        error(row, col, "DICTIONARY", "请选择「国内」或「国外」");
                    } else data.put(field.field(), domestic);
                }
                case "money", "percent" -> numeric(row, col, data, field);
                default -> {
                    if (conversion.matches("[A-Z_]+")) {
                        var selected = dictionaryValues(row, col, conversion, field.shape());
                        switch (field.shape()) {
                            case "tree" -> {
                                ArrayNode list = data.putArray(field.field());
                                for (DictItemInfo item : selected) {
                                    list.addObject().put("itemName", item.getItemName()).put("parentItemName", item.getParentItemName());
                                }
                            }
                            case "list" -> {
                                ArrayNode list = data.putArray(field.field());
                                selected.forEach(item -> list.add(item.getItemName()));
                            }
                            case "csv" -> data.put(field.field(), String.join(",", selected.stream().map(DictItemInfo::getItemName).toList()));
                            default -> {
                                if (!selected.isEmpty()) data.put(field.field(), selected.get(0).getItemName());
                            }
                        }
                    } else data.put(field.field(), value);
                }
            }
        }
        return data;
    }

    /** 按列配置匹配单选或多选字典，支持包含逗号的完整字典项。 */
    private List<DictItemInfo> dictionaryValues(ExcelRow row, int col, String code, String shape) {
        if (shape.isEmpty()) {
            var selected = lookup(row, col, code, row.value(col), null);
            return selected == null ? List.of() : List.of(selected);
        }
        boolean longest = Set.of(DEPARTMENT, ROOM, STRESS).contains(row.sheet()) || (row.sheet() == AI && col == 10);
        List<String> values = dictionary.split(row.value(col), code, longest);
        if (!validateItems(row, col, values)) return List.of();
        return values.stream().map(item -> lookup(row, col, code, item, null)).filter(Objects::nonNull).toList();
    }

    /** 在指定字典及父项范围内精确匹配选项，并定位未匹配的单元格。 */
    private DictItemInfo lookup(ExcelRow row, int col, String code, String value, String parent) {
        if (value.isEmpty()) return null;
        DictItemInfo item = dictionary.find(code, value, parent);
        if (item == null) error(row, col, "DICTIONARY", "字典中无适用选项「" + value + "」");
        return item;
    }

    /** 检查多值单元格中是否包含空项或重复项。 */
    private boolean validateItems(ExcelRow row, int col, List<String> values) {
        if (values.stream().anyMatch(String::isEmpty) || new HashSet<>(values).size() != values.size()) {
            error(row, col, "FORMAT", "多选项不能留空或重复");
            return false;
        }
        return true;
    }

    /** 规范化金额和百分比的精度，并检查百分比范围。 */
    private void numeric(ExcelRow row, int col, ObjectNode data, Column field) {
        String raw = row.value(col);
        if ("无".equals(raw)) {
            data.put(field.field(), raw);
            return;
        }
        try {
            boolean percent = "percent".equals(field.conversion());
            String number = percent && raw.endsWith("%") ? raw.substring(0, raw.length() - 1) : raw;
            BigDecimal value = new BigDecimal(number);
            if (!number.matches("[+-]?[0-9]{1,30}(\\.[0-9]{1,16})?")) throw new NumberFormatException();
            value = value.setScale(2, RoundingMode.UNNECESSARY);
            if (percent && (value.signum() < 0 || value.compareTo(BigDecimal.valueOf(100)) > 0)) {
                throw new NumberFormatException();
            }
            data.put(field.field(), value.toPlainString() + (percent ? "%" : ""));
        } catch (IllegalArgumentException | ArithmeticException e) {
            error(row, col, "FORMAT", "请填写最多两位小数的有效" + ("percent".equals(field.conversion()) ? "百分比" : "数值"));
        }
    }

    /** 逐行应用普通表单的业务规则，输出单条对象或明细数组。 */
    private void regular(Spec spec) {
        if (rows(spec).isEmpty()) return;
        ArrayNode values = mapper.createArrayNode();
        for (Located item : rows(spec)) {
            ExcelRow row = item.row();
            ObjectNode data = item.data();
            if (spec == STAFF) {
                zeroRemark(row, data, 1, 5, "itEmployeesRemark");
                zeroRemark(row, data, 2, 5, "securityEmployeesRemark");
                if (!zero(row.value(1)) && !zero(row.value(2))) inapplicable(row, 5, false);
            } else if (spec == INVESTMENT) {
                zeroRemark(row, data, 0, 5, "lastYearItInvestmentAmountRemark");
                zeroRemark(row, data, 3, 5, "lastYearNetworkSecurityInvestmentRemark");
                if (!zero(row.value(0)) && !zero(row.value(3))) inapplicable(row, 5, false);
            } else if (spec == ROOM) {
                Set<String> standards = new HashSet<>();
                for (JsonNode level : elements(data.path("roomLevels"))) {
                    String standard = text(level, "parentItemName");
                    if (standard.isBlank() || !standards.add(standard)) {
                        error(row, 1, "DICTIONARY", "每种机房等级标准只能选择一个具体等级");
                    }
                }
            } else if (spec == CLOUD) {
                other(row, data, 2, 3);
            } else if (spec == DEVICE) {
                other(row, data, 0, 1);
                other(row, data, 2, 3);
            } else if (spec == AUDIT) {
                if ("未开展".equals(text(data, "type"))) {
                    for (int col = 1; col < 5; col++) inapplicable(row, col, false);
                    data.remove("endMonth");
                } else if (valid(row, 0)) {
                    other(row, data, 1, 2);
                    range(row, data, 3, 4, "—");
                } else {
                    data.remove("endMonth");
                }
            } else if (spec == WEBSITE) {
                vendors(row, data, 1, 2, 3, VENDOR_MODES, false);
            } else if (spec == AI) {
                ai(row, data);
            } else if (spec == DATA) {
                importantData(row, data);
            } else if (spec == PLAN || spec == CHANGE) {
                int typeColumn = spec == PLAN ? 2 : 1;
                other(row, data, typeColumn, typeColumn + 1);
                if (spec == CHANGE) range(row, data, 7, 8, "-");
            }
            if (spec == STAFF || spec == INVESTMENT) data.remove("remark");
            validateRow(item, ROW_TYPES.get(spec));
            values.add(data);
        }
        if (spec == ROOM || spec == CLOUD) unique(rows(spec), 0);
        replace(spec.category(), spec, SINGLE_ROW.contains(spec) ? values.get(0) : values);
    }

    /** 对应指标为零时要求填写说明，并把说明写入该指标的备注字段。 */
    private void zeroRemark(ExcelRow row, ObjectNode data, int amount, int remark, String property) {
        if (!zero(row.value(amount))) return;
        require(row, remark, "对应指标为零时须填写备注");
        if (row.has(remark)) data.put(property, row.value(remark));
    }

    /** 识别带符号或小数位的零值文本，供备注条件判断使用。 */
    private static boolean zero(String amount) {
        return amount.matches("[+-]?0+(\\.0+)?");
    }

    /** 校验分列填报的起止日期或月份，再转换为表单保存的区间格式。 */
    private void range(ExcelRow row, ObjectNode data, int start, int end, String separator) {
        require(row, start, "请填写开始日期或月份");
        require(row, end, "请填写结束日期或月份");
        data.remove(row.sheet().column(end).field());
        if (row.has(start) && row.has(end)) {
            String format = "—".equals(separator) ? "DATE_YYYY_MM" : "DATE_YYYY_MM_DD";
            for (int col : List.of(start, end)) {
                if (!com.szkingdom.module.dataReport.util.RegexValidateUtils.validate(row.value(col), format)) {
                    error(row, col, "FORMAT", "日期格式不符合要求");
                }
            }
            if (valid(row, start) && valid(row, end) && row.value(start).compareTo(row.value(end)) > 0) {
                error(row, end, "FORMAT", "结束时间不能早于开始时间");
            }
            data.put(row.sheet().column(start).field(), row.value(start) + separator + row.value(end));
        }
    }

    /** 标记尚未报错的空单元格为必填缺失。 */
    private void require(ExcelRow row, int col, String message) {
        if (!row.has(col) && valid(row, col)) error(row, col, "REQUIRED", message);
    }

    /** 校验条件不适用的列是否留空，按字段规则允许使用「无」。 */
    private void inapplicable(ExcelRow row, int col, boolean allowNone) {
        if (row.has(col) && !(allowNone && "无".equals(row.value(col)))) {
            error(row, col, "NOT_APPLICABLE", "当前选项下该字段不适用，请留空");
        }
    }

    /** 校验字典选中「其他」时的补充说明，并检查说明列的适用条件。 */
    private void other(ExcelRow row, ObjectNode data, int selection, int description) {
        if (!valid(row, selection) || !row.has(selection)) return;
        String property = row.sheet().column(selection).field();
        JsonNode selected = data.path(property);
        boolean chooseOther = selected.isArray()
                ? elements(selected).stream().anyMatch(value -> isOther(value.asText()))
                : Arrays.stream(selected.asText().split(",")).anyMatch(ReportImportConversion::isOther);
        if (chooseOther) require(row, description, "选择「其他」时须填写具体内容");
        else inapplicable(row, description, false);
    }

    /** 沿用线上表单识别字典「其他」选项的规则。 */
    private static boolean isOther(String value) {
        return com.szkingdom.module.dataReport.util.DictionarySelection.hasOther(value);
    }

    /** 根据开发或建设模式检查服务商名称及统一社会信用代码。 */
    private void vendors(ExcelRow row, ObjectNode data, int mode, int name, int code, Set<String> modes, boolean fillNone) {
        if (!valid(row, mode) || !row.has(mode)) return;
        if (modes.contains(row.value(mode))) {
            require(row, name, "当前模式须填写信息技术服务商名称");
            require(row, code, "当前模式须填写信息技术服务商统一社会信用代码");
        } else {
            inapplicable(row, name, true);
            inapplicable(row, code, true);
            if (fillNone) {
                data.put(row.sheet().column(name).field(), "无");
                data.put(row.sheet().column(code).field(), "无");
            }
        }
    }

    /** 检查表 8 的建设模式、其他说明、安全评估及备案字段之间的条件关系。 */
    private void ai(ExcelRow row, ObjectNode data) {
        Set<String> external = Set.of("合作开发", "外购");
        vendors(row, data, 2, 4, 5, external, true);
        if (valid(row, 2) && row.has(2)) {
            if (external.contains(row.value(2))) require(row, 3, "当前建设模式须填写产品或厂商归属地");
            else inapplicable(row, 3, false);
        }
        other(row, data, 6, 7);
        other(row, data, 8, 9);
        if ("否".equals(text(data, "securityAssessmentDone"))) {
            for (int col = 16; col <= 19; col++) inapplicable(row, col, false);
        }
        if ("否".equals(text(data, "filed"))) {
            inapplicable(row, 21, false);
            inapplicable(row, 22, true);
            if ("无".equals(row.value(22))) data.remove("filingDate");
        }
    }

    /** 组装表 9 的数据分类、存储系统和处理者交互明细，并校验条件字段。 */
    private void importantData(ExcelRow row, ObjectNode data) {
        other(row, data, 0, 1);
        if (valid(row, 0) && row.has(0)) {
            String category = dataCategories.computeIfAbsent(row.value(0), dataService::getDataTypeByName);
            if (row.has(2) && !Objects.equals(category, row.value(2))) {
                error(row, 2, "RELATION", "数据分类由数据名称推导，应为「" + category + "」");
            }
            data.put("category", category);
        }
        List<String> names = dictionary.split(row.value(5), "", false);
        List<String> levels = dictionary.split(row.value(6), "", false);
        ArrayNode storage = data.putArray("storageSystems");
        data.remove("protectionLevel");
        if (names.size() != levels.size() || names.contains("") || levels.contains("")) {
            String message = "表9 重要及核心数据，F列和G列无法配对";
            error(row, 5, "FORMAT", message);
            error(row, 6, "FORMAT", message);
        } else if (validateItems(row, 5, names)) {
            for (int i = 0; i < names.size(); i++) {
                var level = lookup(row, 6, "ISOP_LEVEL", levels.get(i), null);
                if (level != null) storage.addObject().put("systemName", names.get(i)).put("protectionLevel", level.getItemName());
            }
        }
        if ("境内外都有".equals(row.value(8))) {
            lookup(row, 8, "DATA_STORE_LOC", "境内", null);
            lookup(row, 8, "DATA_STORE_LOC", "境外", null);
            data.put("storageLocation", "境内,境外");
        } else if (row.has(8)) {
            lookup(row, 8, "DATA_STORE_LOC", row.value(8), null);
        }
        ArrayNode interactions = data.putArray("interactionDetails");
        boolean allNo = true;
        for (int i = 0; i < INTERACTION_TYPES.size(); i++) {
            int col = 9 + 2 * i;
            require(row, col, "请选择「是」或「否」");
            allNo &= "否".equals(row.value(col));
            if ("是".equals(row.value(col))) {
                require(row, col + 1, "请填写其他数据处理者名称");
                var item = lookup(row, col, "DATA_PROC_INTERACT", INTERACTION_TYPES.get(i), null);
                if (item != null) interactions.addObject().put("interaction", item.getItemName()).put("otherDataProcessor", row.value(col + 1));
            } else if ("否".equals(row.value(col))) {
                inapplicable(row, col + 1, false);
            }
            data.remove(List.of(row.sheet().column(col).field(), row.sheet().column(col + 1).field()));
        }
        if (allNo) {
            var item = lookup(row, 9, "DATA_PROC_INTERACT", "无交互", null);
            if (item != null) interactions.addObject().put("interaction", item.getItemName()).put("otherDataProcessor", "");
        }
        if ("否".equals(text(data, "exportSecurityAssessmentFiled"))) {
            inapplicable(row, 16, true);
            if ("无".equals(row.value(16))) data.remove("exportSecurityAssessmentDate");
        }
        if ("否".equals(text(data, "riskAssessmentDone"))) {
            for (int col = 18; col <= 21; col++) inapplicable(row, col, false);
        }
    }

    /** 将表 1 的分栏数据与表 5.1、5.4 的明细合并，并组装表 5.2 的评估记录。 */
    private void orgAndAssessments() throws com.fasterxml.jackson.core.JsonProcessingException {
        Located orgRow = rows(ORG).stream().filter(item -> item.row().number() == 3).findFirst()
                .orElse(new Located(firstRow(ORG), mapper.createObjectNode()));
        ExcelRow row = orgRow.row();
        if (row.hasAny(7, 9)) {
            ObjectNode data = mapper.createObjectNode();
            take(orgRow.data(), data, "haveSub");
            if ("是".equals(row.value(7))) require(row, 8, "有科技子公司时须填写公司名称");
            if ("否".equals(row.value(7))) inapplicable(row, 8, false);
            if (row.has(8)) {
                List<String> names = Arrays.stream(row.value(8).split("；", -1)).map(String::strip).toList();
                if (row.value(8).contains(";")) error(row, 8, "FORMAT", "多个公司名称须使用中文分号分隔");
                else if (validateItems(row, 8, names)) names.forEach(data.putArray("companyName")::add);
            }
            JsonNode enriched = mapper.readTree(reports.fillOrgBasicInfoFromOwner(data, org));
            validateFields(new Located(row, (ObjectNode) enriched), OrgBasicInfoDTO.class, 7, 9);
            replace(CATEGORY_ORG_BASIC, ORG, enriched);
        }
        if (row.hasAny(9, 11) || !rows(LEVEL).isEmpty()) {
            ObjectNode data = objectForm(CATEGORY_LEVEL_PROTECTION);
            if (hasSheet(ORG)) {
                require(row, 9, "请补填是否覆盖公司所有信息系统");
                take(orgRow.data(), data, "coversAllInformationSystems");
                if ("否".equals(row.value(9))) {
                    require(row, 10, "请填写未定级系统名称");
                    if (row.has(10)) validateItems(row, 10, dictionary.split(row.value(10), "", false));
                }
                if ("是".equals(row.value(9))) inapplicable(row, 10, false);
                if (row.has(10)) take(orgRow.data(), data, "systemNameLv0");
                else data.putNull("systemNameLv0");
            }
            if (!rows(LEVEL).isEmpty()) {
                ArrayNode systems = data.putArray("levelProtectionSystems");
                for (Located item : rows(LEVEL)) {
                    if ("未定级".equals(text(item.data(), "classificationLevel"))) {
                        for (int col = 1; col < 5; col++) {
                            if (col == 2) continue;
                            inapplicable(item.row(), col, true);
                            item.data().remove(LEVEL.column(col).field());
                        }
                    }
                    validateRow(item, LevelProtectionSystemInfo.class);
                    systems.add(item.data());
                }
            }
            replace(CATEGORY_LEVEL_PROTECTION, rows(LEVEL).isEmpty() ? ORG : LEVEL, data);
        }
        if (row.has(11) || !rows(DRILL).isEmpty()) {
            ObjectNode data = objectForm(CATEGORY_CYBER_DRILL);
            if (hasSheet(ORG)) {
                require(row, 11, "请补填是否参加攻防演习");
                take(orgRow.data(), data, "participated");
            } else if ("否".equals(text(data, "participated"))) {
                data.remove("participated");
            }
            if ("是".equals(row.value(11)) && hasSheet(DRILL) && rows(DRILL).isEmpty()) {
                error(row, 11, "REQUIRED", "请在表5.4至少填一条演练明细");
            }
            if ("否".equals(row.value(11)) && !rows(DRILL).isEmpty()) {
                error(row, 11, "RELATION", "未参加演习时请清空表5.4");
                error(rows(DRILL).get(0).row(), 0, "RELATION", "表1 L列为「否」，演练明细不适用");
            }
            if (hasSheet(DRILL) || "否".equals(row.value(11))) {
                ArrayNode details = data.putArray("drillDetails");
                for (Located item : rows(DRILL)) {
                    range(item.row(), item.data(), 1, 2, "-");
                    item.data().put("rectificationType", "txt");
                    validateRow(item, CyberDrillDetailDTO.class);
                    details.add(item.data());
                }
            }
            replace(CATEGORY_CYBER_DRILL, DRILL, data);
        }
        if (!rows(CRYPTO).isEmpty()) {
            ArrayNode details = mapper.createArrayNode();
            for (Located item : rows(CRYPTO)) {
                if (valid(item.row(), 1) && item.row().has(1) && !CryptoAssessmentDTO.requiresAssessmentDetails(item.row().value(1))) {
                    for (int col = 2; col <= 4; col++) inapplicable(item.row(), col, false);
                }
                validateRow(item, CryptoAssessmentDTO.class);
                details.add(item.data());
            }
            replace(CATEGORY_CRYPTO_ASSESSMENT, CRYPTO, details);
        }
    }

    /** 汇总治理委员会的基本数据和多行会议信息。 */
    private void governance() {
        if (rows(GOVERNANCE).isEmpty()) return;
        ObjectNode data = mapper.createObjectNode();
        ArrayNode meetings = data.putArray("committeeMeetings");
        for (Located item : rows(GOVERNANCE)) {
            if (item.row().number() == GOVERNANCE.firstRow()) {
                for (String property : List.of("committeeMembers", "committeeItMembers", "committeeMeetingCount")) {
                    take(item.data(), data, property);
                }
            } else if (item.row().hasAny(0, 3)) {
                error(item.row(), 0, "FORMAT", "委员会汇总数据应填写在第3行");
            }
            if (item.row().hasAny(3, 5)) {
                ObjectNode meeting = mapper.createObjectNode();
                take(item.data(), meeting, "time");
                take(item.data(), meeting, "mainTopics");
                validateFields(new Located(item.row(), meeting), CommitteeMeetingInfo.class, 3, 5);
                meetings.add(meeting);
            }
        }
        validateFields(new Located(rows(GOVERNANCE).get(0).row(), data), ItGovCommittee.class, 0, 3);
        replace(CATEGORY_IT_GOV_COMMITTEE, GOVERNANCE, data);
    }

    /** 把表 4.3 中各行的出口地址和主域名分别组装为两个清单。 */
    private void internet() {
        if (rows(INTERNET).isEmpty()) return;
        ObjectNode data = mapper.createObjectNode();
        ArrayNode exits = data.putArray("exitAddresses");
        ArrayNode domains = data.putArray("mainDomain");
        for (Located item : rows(INTERNET)) {
            ExcelRow row = item.row();
            if (row.hasAny(0, 2)) {
                ObjectNode address = mapper.createObjectNode();
                take(item.data(), address, "addressSegment");
                take(item.data(), address, "addressRemark");
                exits.add(address);
                require(row, 0, "请填写互联网出口地址");
                for (int col : List.of(0, 1)) {
                    if (row.value(col).length() > 500) error(row, col, "FORMAT", "长度不能超过500");
                }
            }
            if (row.has(3)) domains.add(row.value(3));
        }
        List<ReportFieldValidation.Failure> failures = failures(data, InternetResourceInfoDTO.class);
        for (var issue : failures) {
            ExcelRow row = rows(INTERNET).stream().map(Located::row).filter(cell -> cell.has(3)).findFirst()
                    .orElse(rows(INTERNET).get(0).row());
            if (issue.message().contains("域名") || exits.isEmpty()) {
                error(row, exits.isEmpty() && !issue.message().contains("域名") ? 0 : 3, "VALIDATION", issue.message());
            }
        }
        replace(CATEGORY_INTERNET_RESOURCE, INTERNET, data);
    }

    /** 按安全防护大类写入对应明细组，并校验每类产品和供应商。 */
    private void security() {
        if (rows(SECURITY).isEmpty()) return;
        ObjectNode data = mapper.createObjectNode();
        for (Located item : rows(SECURITY)) {
            require(item.row(), 0, "请选择安全产品类别");
            SecurityProduct product = PRODUCTS.get(item.row().value(0));
            if (product == null) {
                if (item.row().has(0)) error(item.row(), 0, "DICTIONARY", "安全产品类别无效");
                continue;
            }
            require(item.row(), 1, "请选择产品或服务类型");
            var type = lookup(item.row(), 1, product.dictionaryCode(), item.row().value(1), null);
            if (type != null) other(item.row(), item.data(), 1, 2);
            other(item.row(), item.data(), 3, 4);
            ObjectNode details = mapper.createObjectNode();
            if (type != null) details.put(product.prefix() + "Type", type.getItemName());
            for (String field : List.of("TypeValue", "Vendor", "VendorValue", "CreditCode")) {
                String source = Character.toLowerCase(field.charAt(0)) + field.substring(1);
                if (item.data().has(source)) details.set(product.prefix() + field, item.data().get(source));
            }
            take(item.data(), details, "isDomestic");
            validateSecurity(item.row(), details, product);
            array(data, product.property()).add(details);
        }
        PRODUCTS.forEach((label, product) -> {
            if (!data.has(product.property())) result.getIncompleteForms().add(new Problem(
                    SECURITY.name(), null, "A", CATEGORY_NETWORK_SECURITY, "INCOMPLETE", "请补填" + label));
        });
        replace(CATEGORY_NETWORK_SECURITY, SECURITY, data);
    }

    /** 按系统名称合并表 6.1 至表 6.8。已填写的子表整表替换，留空的子表随原有系统继承。 */
    private void systems() {
        if (SYSTEM_SHEETS.stream().allMatch(spec -> rows(spec).isEmpty())) return;
        Map<String, ObjectNode> oldSystems = new LinkedHashMap<>();
        for (JsonNode old : elements(form(CATEGORY_IMPORTANT_SYSTEM))) {
            String name = text(old, "name").strip();
            if (!(old instanceof ObjectNode object) || name.isEmpty()) continue;
            if (oldSystems.putIfAbsent(name, object) != null && rows(SYSTEM).isEmpty()) {
                inheritedError(SYSTEM, 0, name, "底稿系统名称重复");
            }
        }
        Map<String, ObjectNode> systems = new LinkedHashMap<>();
        oldSystems.forEach((name, data) -> systems.put(name, data.deepCopy()));
        if (!rows(SYSTEM).isEmpty()) {
            unique(rows(SYSTEM), 0);
            systems.clear();
            for (Located item : rows(SYSTEM)) {
                ExcelRow row = item.row();
                String name = row.value(0);
                require(row, 0, "请填写系统名称");
                if (name.isEmpty()) continue;
                ObjectNode system = oldSystems.containsKey(name) ? oldSystems.get(name).deepCopy() : mapper.createObjectNode();
                clear(system, SYSTEM);
                systemBasics(item);
                system.setAll(item.data());
                systems.put(name, system);
                track(name, item);
            }
            oldSystems.keySet().stream().filter(name -> !systems.containsKey(name))
                    .forEach(name -> {
                        impact(CATEGORY_IMPORTANT_SYSTEM, SYSTEM, "REMOVE", name);
                        for (Spec spec : SYSTEM_SHEETS.subList(1, SYSTEM_SHEETS.size())) {
                            if (hasSheetData(oldSystems.get(name), spec)) impact(CATEGORY_IMPORTANT_SYSTEM, spec, "CLEAR", name);
                        }
                    });
        }
        for (Spec spec : SYSTEM_SHEETS.subList(1, SYSTEM_SHEETS.size())) {
            if (rows(spec).isEmpty()) continue;
            if (spec != SUPPLY && spec != EMERGENCY) unique(rows(spec), 0);
            for (ObjectNode system : systems.values()) clear(system, spec);
            for (Located item : rows(spec)) {
                String name = item.row().value(0);
                ObjectNode system = systems.get(name);
                if (system == null) {
                    error(item.row(), 0, "RELATION", "系统名称未在导入后的系统清单中找到");
                    continue;
                }
                track(name, item);
                applySystemRow(system, item);
            }
            systems.forEach((name, data) -> {
                if (!origins(name).containsKey(spec) && hasSheetData(oldSystems.get(name), spec)) {
                    impact(CATEGORY_IMPORTANT_SYSTEM, spec, "CLEAR", name);
                }
            });
        }
        ArrayNode data = mapper.createArrayNode();
        systems.forEach((name, system) -> {
            validateSystem(name, system);
            data.add(system);
        });
        replace(CATEGORY_IMPORTANT_SYSTEM, SYSTEM, data);
    }

    /** 登记系统子表的上传行及替换范围，同一子表的替换提示只显示一次。 */
    private void track(String name, Located item) {
        systemOrigins.computeIfAbsent(name, key -> new LinkedHashMap<>())
                .computeIfAbsent(item.row().sheet(), key -> new ArrayList<>()).add(item.row());
        Impact replacement = new Impact(CATEGORY_IMPORTANT_SYSTEM, item.row().sheet().name(), "REPLACE", null);
        if (!result.getImpacts().contains(replacement)) result.getImpacts().add(replacement);
    }

    /** 校验系统业务类别的父子关系，并按等保级别和开发模式处理证书与服务商。 */
    private void systemBasics(Located item) {
        ExcelRow row = item.row();
        ObjectNode data = item.data();
        String parent = dictionary.parentCode("SYS_BUSINESS_TYPE", row.value(2));
        require(row, 2, "请选择业务类别大类");
        require(row, 3, "请选择业务类别子类");
        if (row.has(2) && parent == null) error(row, 2, "DICTIONARY", "业务类别大类不适用于当前机构");
        if (parent != null && lookup(row, 3, "SYS_BUSINESS_TYPE", row.value(3), parent) != null) {
            other(row, data, 3, 4);
        }
        data.remove("businessTypeParent");
        if (Set.of("一级", "未定级").contains(text(data, "protectionLevel"))) {
            inapplicable(row, 8, true);
            data.put("certificateNo", "无");
        }
        vendors(row, data, 10, 11, 12, VENDOR_MODES, true);
    }

    /** 将一条子表明细写入所属系统，并处理可重复填写的供应链和应急演练。 */
    private void applySystemRow(ObjectNode system, Located item) {
        ExcelRow row = item.row();
        ObjectNode data = item.data();
        Spec spec = row.sheet();
        if (spec == SUPPLY) {
            supply(system, item);
            return;
        }
        data.remove("name");
        if (spec == BACKUP) {
            for (int room : List.of(2, 4)) {
                if ("无".equals(row.value(room))) {
                    inapplicable(row, room + 1, true);
                    data.put(spec.column(room + 1).field(), "无");
                } else if (row.has(room)) {
                    require(row, room + 1, "有灾备机房时须填写灾备处理能力");
                    if ("无".equals(row.value(room + 1))) error(row, room + 1, "FORMAT", "请填写实际灾备处理能力百分比");
                }
            }
            other(row, data, 6, 7);
        } else if (spec == SECURITY_CHECK) {
            other(row, data, 1, 2);
            other(row, data, 3, 4);
        } else if (spec == STRESS) {
            stress(row, data);
        } else if (spec == EMERGENCY) {
            other(row, data, 2, 3);
            if ("无".equals(row.value(1))) {
                inapplicable(row, 2, true);
                inapplicable(row, 3, false);
            }
            validateFields(item, EmergencyDrillInfo.class, 1, 4);
            array(system, "emergencyDrill").add(data);
            return;
        }
        system.setAll(data);
    }

    /** 按机构类型和交易结算系统类别检查适用的压力测试指标。 */
    private void stress(ExcelRow row, ObjectNode data) {
        if ("否".equals(text(data, "tradingSettlement"))) inapplicable(row, 2, false);
        var categories = elements(data.path("systemCategories")).stream().map(JsonNode::asText).toList();
        String type = org.getOrgType();
        boolean trading = categories.contains("交易系统");
        boolean settlement = categories.contains("结算系统");
        boolean account = categories.contains("开户系统");
        for (int col = 5; col < STRESS.columns().size(); col++) {
            boolean applicable = switch (type == null ? "" : type) {
                case "证券交易所" -> col <= 10 && trading;
                case "中国结算", "中国结算分公司" -> (col >= 11 && col <= 12 && settlement) || (col >= 13 && col <= 14 && account);
                case "期货交易所" -> (col >= 15 && col <= 20 && trading) || (col >= 21 && col <= 22 && settlement)
                        || col == 23 || col == 24;
                case "期货市场监控中心" -> col >= 25 && account;
                default -> false;
            };
            if (!applicable && valid(row, 1) && valid(row, 2)) inapplicable(row, col, false);
        }
    }

    /** 根据软硬件类型转换表 6.4 的明细字段，并约束每个系统最多一条云平台记录。 */
    private void supply(ObjectNode system, Located item) {
        ExcelRow row = item.row();
        require(row, 1, "请选择软硬件类型");
        Supply supply = SUPPLIES.get(row.value(1));
        if (supply == null) {
            if (row.has(1)) error(row, 1, "DICTIONARY", "软硬件类型无效");
            return;
        }
        require(row, 2, "请填写产品名称或云平台名称");
        if ("cloudVendor".equals(supply.property())) {
            for (int col : List.of(3, 4, 5)) inapplicable(row, col, false);
            if (system.has("cloudVendor")) error(row, 0, "DUPLICATE", "同一系统最多填写一条云平台明细");
            system.put("cloudVendor", row.value(2));
            return;
        }
        lookup(row, 2, supply.dictionaryCode(), row.value(2), null);
        other(row, item.data(), 2, 3);
        ObjectNode data = item.data().deepCopy();
        data.remove(List.of("name", "productType"));
        if ("serverVendor".equals(supply.property())) {
            inapplicable(row, 4, false);
            data.remove("version");
        }
        validateFields(new Located(row, data), "serverVendor".equals(supply.property()) ? ProductName.class : ProductNameVersion.class, 2, 6);
        array(system, supply.property()).add(data);
    }

    /** 执行对应防护产品 DTO 的提交校验，并把错误映射到 Excel 原列。 */
    private void validateSecurity(ExcelRow row, ObjectNode data, SecurityProduct product) {
        for (var issue : failures(data, product.type())) {
            int col = locate(SECURITY, product.type(), issue, 1, 7);
            if (issue.field() != null) {
                String field = issue.field();
                if (field.contains("属地") || field.contains("国产")) col = 6;
                else if (field.contains("信用代码")) col = 5;
                else if (field.contains("其他") || field.contains("自定义")) col = 4;
                else if (field.contains("供应商")) col = 3;
            }
            if (col < 0) col = 1;
            if (valid(row, col)) error(row, col, "VALIDATION", issue.message());
        }
    }

    /** 在合并后的系统上应用提交规则。上传行的缺失项阻止确认，其他缺失项提示提交前补填。 */
    private void validateSystem(String name, ObjectNode data) {
        var system = mapper.convertValue(data, ImportantSystemInfo.class);
        // Nested rows were checked against the uploaded rows with their own columns.
        system.setOs(null);
        system.setDb(null);
        system.setMiddleware(null);
        system.setCpu(null);
        system.setServerVendor(null);
        system.setEmergencyDrill(null);
        Map<Spec, List<ExcelRow>> origins = origins(name);
        var failures = ReportFieldValidation.collect(() -> system.validate("submit", org.getOrgType()));
        for (var issue : failures) {
            Spec location = SYSTEM;
            int col = 0;
            for (Spec spec : SYSTEM_SHEETS) {
                int matched = spec == SUPPLY && "云平台名称".equals(issue.field()) ? 2
                        : locate(spec, ImportantSystemInfo.class, issue, spec == SYSTEM ? 0 : 1, spec.columns().size());
                if (matched >= 0) {
                    location = spec;
                    col = matched;
                    break;
                }
            }
            List<ExcelRow> rows = origins.getOrDefault(location, List.of());
            if (location == SUPPLY) rows = rows.stream().filter(row -> "云平台".equals(row.value(1))).toList();
            if (!rows.isEmpty()) {
                ExcelRow row = rows.get(0);
                if (valid(row, col) && !invalidTrigger(row, col)) error(row, col, "VALIDATION", issue.message());
            } else {
                result.getIncompleteForms().add(new Problem(location.name(), null, column(col), indicator(location, col),
                        "INCOMPLETE", name + "：" + issue.message()));
            }
        }
    }

    /** 判断依赖的开关或字典列是否已经报错，避免在条件尚不明确时误报。 */
    private boolean invalidTrigger(ExcelRow row, int col) {
        Spec spec = row.sheet();
        if (spec == SYSTEM) return (col == 8 && !valid(row, 7)) || (col >= 11 && !valid(row, 10));
        if (spec == STRESS) return col >= 2 && (!valid(row, 1) || (col > 2 && !valid(row, 2)));
        if (spec == AI) return (col >= 3 && col <= 5 && !valid(row, 2))
                || (col == 13 && !valid(row, 12)) || (col >= 16 && col <= 19 && !valid(row, 15))
                || (col >= 21 && !valid(row, 20));
        if (spec == WEBSITE) return (col == 2 || col == 3) && !valid(row, 1);
        if (spec == CRYPTO) return col >= 2 && !valid(row, 1);
        if (spec == AUDIT) return col >= 1 && !valid(row, 0);
        if (spec == DATA) return (col == 16 && !valid(row, 15)) || (col >= 18 && !valid(row, 17));
        return false;
    }

    /** 对上传行运行对应 DTO 的提交规则，并将各项错误定位到列。 */
    private void validateRow(Located item, Class<? extends IndicatorValidatable> type) {
        validateFields(item, type, 0, item.row().sheet().columns().size());
    }

    /** 通过指定列范围定位 DTO 校验问题，供拆分为多个工作表的表单使用。 */
    private void validateFields(Located item, Class<? extends IndicatorValidatable> type, int from, int to) {
        for (var issue : failures(item.data(), type)) {
            int match = locate(item.row().sheet(), type, issue, from, to);
            if (match < 0 && (from > 0 || to < item.row().sheet().columns().size())) continue;
            int col = match < 0 ? from : match;
            if (valid(item.row(), col) && !invalidTrigger(item.row(), col)) error(item.row(), col, "VALIDATION", issue.message());
        }
    }

    /** 将转换后的字段交给现有提交校验，收集本行的问题供 Excel 定位。 */
    private List<ReportFieldValidation.Failure> failures(ObjectNode data, Class<? extends IndicatorValidatable> type) {
        return ReportFieldValidation.collect(() -> mapper.convertValue(data, type).validate("submit", org.getOrgType()));
    }

    /** 用校验字段名称匹配列对应的表单属性标签，返回匹配程度最高的列。 */
    private int locate(Spec spec, Class<?> dto, ReportFieldValidation.Failure issue, int from, int to) {
        String message = issue.field() == null ? issue.message() : issue.field();
        if (message == null) return -1;
        int bestColumn = -1;
        int bestScore = 0;
        for (int col = from; col < to; col++) {
            String property = spec.column(col).field();
            String label = ReportImportLabels.label(dto, property);
            if (label == null) continue;
            int score = ReportImportLabels.score(message, label);
            if (score > bestScore) {
                bestColumn = col;
                bestScore = score;
            }
        }
        return bestColumn;
    }

    /** 统计合并后的记录数，并列出底稿移除项和提交前需要补填的内容。 */
    private void summarize() {
        for (String code : scope) {
            JsonNode data = form(code);
            result.getRecordCounts().put(code, count(code, data));
            boolean merged = CATEGORY_LEVEL_PROTECTION.equals(code) || CATEGORY_CYBER_DRILL.equals(code);
            if ((!changes.containsKey(code) || merged) && data != null && !data.isNull() && !data.isEmpty()) {
                var failures = ReportFieldValidation.collect(() -> reports.validateCategoryRecord(code, data.toString(), org.getOrgType()));
                for (var issue : failures) {
                    result.getIncompleteForms().add(new Problem(null, null, null, code, "INCOMPLETE", issue.message()));
                }
            }
            if (!changes.containsKey(code) || CATEGORY_IMPORTANT_SYSTEM.equals(code)) continue;
            JsonNode oldData = base.get(code);
            Spec spec = applicableSheets(Set.of(code)).stream().filter(sheet -> sheet != ORG).findFirst().orElse(ORG);
            JsonNode before = detailList(code, oldData);
            JsonNode after = detailList(code, data);
            for (JsonNode old : elements(before)) {
                if (elements(after).stream().noneMatch(current -> sameRecord(current, old))) {
                    impact(code, spec, after.isEmpty() ? "CLEAR" : "REMOVE", describe(old));
                }
            }
            if (oldData != null && oldData.isObject() && before.isMissingNode() && !sameRecord(oldData, data)) {
                impact(code, spec, "REMOVE", describe(oldData));
            }
            if (CATEGORY_INTERNET_RESOURCE.equals(code) && oldData != null) {
                for (JsonNode domain : elements(oldData.path("mainDomain"))) {
                    if (!elements(data.path("mainDomain")).contains(domain)) impact(code, spec, "REMOVE", domain.asText());
                }
            }
        }
    }

    /** 按表单明细结构统计草稿记录数，单条对象按一条统计。 */
    private int count(String code, JsonNode data) {
        if (data == null || data.isNull() || data.isEmpty()) return 0;
        JsonNode details = detailList(code, data);
        if (details.isArray()) return details.size();
        return 1;
    }

    /** 为不同存储结构提取可比较的业务明细，供统计和移除预览共用。 */
    private JsonNode detailList(String code, JsonNode data) {
        if (data == null) return mapper.missingNode();
        if (CATEGORY_NETWORK_SECURITY.equals(code) && data.isObject()) {
            ArrayNode details = mapper.createArrayNode();
            data.elements().forEachRemaining(group -> elements(group).forEach(details::add));
            return details;
        }
        return switch (code) {
            case CATEGORY_LEVEL_PROTECTION -> data.path("levelProtectionSystems");
            case CATEGORY_CYBER_DRILL -> data.path("drillDetails");
            case CATEGORY_INTERNET_RESOURCE -> data.path("exitAddresses");
            case CATEGORY_IT_GOV_COMMITTEE -> data.path("committeeMeetings");
            default -> data.isArray() ? data : mapper.missingNode();
        };
    }

    /** 为影响清单附上可识别的业务名称和原记录内容。 */
    static String describe(JsonNode row) {
        for (String field : List.of("name", "filedSystemName", "systemName", "roomName", "cloudName", "appName", "url", "type", "drillLevel", "assessmentOrg")) {
            if (!text(row, field).isBlank()) return text(row, field) + " " + row;
        }
        return row.toString();
    }

    /** 按 JSON 内容比较新旧明细，供移除预览使用。 */
    private boolean sameRecord(JsonNode left, JsonNode right) {
        return left.equals(right);
    }

    /** 复制已有对象表单或生成空对象，避免合并过程修改底稿。 */
    ObjectNode objectForm(String code) {
        JsonNode data = form(code);
        return data instanceof ObjectNode object ? object.deepCopy() : mapper.createObjectNode();
    }

    /** 创建空明细清单，用于保存联动清空后的结果。 */
    ArrayNode emptyArray() { return mapper.createArrayNode(); }

    /** 取得可追加的明细数组，属性缺失时在结果对象上初始化。 */
    private ArrayNode array(ObjectNode data, String property) {
        JsonNode value = data.get(property);
        return value instanceof ArrayNode array ? array : data.putArray(property);
    }

    /** 仅移除指定系统子表负责的字段，保留系统名称和其他子表内容。 */
    private static void clear(ObjectNode system, Spec spec) {
        if (spec == SUPPLY) SUPPLIES.values().forEach(supply -> system.remove(supply.property()));
        else if (spec == EMERGENCY) system.remove("emergencyDrill");
        else spec.columns().stream().map(Column::field).filter(field -> !"name".equals(field)).forEach(system::remove);
    }

    /** 检查旧系统是否保存过指定子表的数据，决定是否展示清空影响。 */
    private static boolean hasSheetData(ObjectNode system, Spec spec) {
        if (system == null) return false;
        ObjectNode copy = system.deepCopy();
        clear(copy, spec);
        return !system.equals(copy);
    }

    /** 校验指定列的关联键是否重复，并标记首次出现及后续重复的单元格。 */
    void unique(List<Located> records, int col) {
        Map<String, ExcelRow> first = new HashMap<>();
        Set<String> alreadyReported = new HashSet<>();
        for (Located item : records) {
            ExcelRow row = item.row();
            String value = row.value(col);
            if (value.isEmpty()) continue;
            ExcelRow previous = first.putIfAbsent(value, row);
            if (previous != null) {
                if (alreadyReported.add(value)) error(previous, col, "DUPLICATE", "存在重复值「" + value + "」");
                error(row, col, "DUPLICATE", "存在重复值「" + value + "」");
            }
        }
    }

    /** 将 JSON 数组转为可遍历的明细列表，缺失或非数组按空清单处理。 */
    static List<JsonNode> elements(JsonNode node) {
        List<JsonNode> elements = new ArrayList<>();
        if (node != null && node.isArray()) node.forEach(elements::add);
        return elements;
    }

    /** 读取并去除字段首尾空白，供系统名称和关联键匹配。 */
    static String text(JsonNode node, String field) {
        return node == null ? "" : node.path(field).asText("").strip();
    }

    /** 仅在来源对象包含该字段时，将其复制到目标表单。 */
    private static void take(ObjectNode source, ObjectNode target, String field) {
        if (source.has(field)) target.set(field, source.get(field));
    }

    /** 将从零开始的列索引转换成 Excel 列字母。 */
    private static String column(int col) {
        return CellReference.convertNumToColString(col);
    }

    /** 根据当前行的产品大类或供应链类型推导指标编码。 */
    static String indicator(ExcelRow row, int col) {
        if (row.sheet() == SECURITY && col > 0) {
            SecurityProduct product = PRODUCTS.get(row.value(0));
            if (product != null) {
                String field = switch (col) {
                    case 1, 2 -> product.prefix() + "Type";
                    case 3, 4 -> product.prefix() + "Vendor";
                    case 5 -> product.prefix() + "CreditCode";
                    case 6 -> "isDomestic";
                    default -> "";
                };
                return ReportImportLabels.code(product.type(), field);
            }
        }
        if (row.sheet() == SUPPLY && col >= 2) {
            int product = switch (row.value(1)) {
                case "操作系统" -> 1;
                case "数据库" -> 3;
                case "中间件" -> 5;
                case "中央处理器" -> 7;
                case "云平台" -> 9;
                case "服务器" -> 10;
                default -> 0;
            };
            int suffix = col == 4 && product < 9 && product > 0 ? product + 1
                    : col == 5 && product != 0 && product != 9 ? (product == 10 ? 16 : 11 + product / 2)
                    : product;
            return "10604" + String.format(Locale.ROOT, "%02d", suffix);
        }
        return indicator(row.sheet(), col);
    }

    /** 按工作表列配置和 DTO 指标注解定位指标编码，并处理合并列及派生列。 */
    static String indicator(Spec spec, int col) {
        String field = spec.column(col).field();
        if (spec == ORG) return switch (col) {
            case 7 -> "1010108";
            case 8 -> "1010109";
            case 9 -> "2010101";
            case 10 -> "2010107";
            case 11 -> "2010406";
            default -> null;
        };
        if (spec == DATA && col >= 9 && col <= 14) return col % 2 == 1 ? "1100205" : "1100206";
        if (spec == DATA && col == 5) return "1100201";
        if (spec == DATA && col == 6) return "1100202";
        if (spec == SYSTEM && col >= 2 && col <= 4) return "1060111";
        if (spec == SUPPLY) return col == 0 ? "1060101" : col == 2 ? "1060409" : "1060400";
        if (spec == INTERNET && col != 3) return col == 0 ? "1120301" : "1120303";
        if (spec == GOVERNANCE && col >= 3) return ReportImportLabels.code(CommitteeMeetingInfo.class, field);
        if (spec == SECURITY) return switch (col) {
            case 0 -> CATEGORY_NETWORK_SECURITY;
            case 1, 2 -> "1120501";
            case 3, 4 -> "1120502";
            case 5 -> "1120503";
            case 6 -> "1120525";
            default -> null;
        };
        if (spec == STAFF && col == 5) return "1020102";
        if (spec == INVESTMENT && col == 5) return "1030101";
        if (spec == DRILL && col == 2) field = "drillPeriod";
        if (spec == CHANGE && col == 8) field = "actualPeriod";
        if (spec == AUDIT && col == 4) field = "period";
        Class<?> dto = spec == EMERGENCY && col > 0 ? EmergencyDrillInfo.class
                : SYSTEM_SHEETS.contains(spec) ? ImportantSystemInfo.class : ROW_TYPES.get(spec);
        return ReportImportLabels.code(dto, field);
    }
}

