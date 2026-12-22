package com.szkingdom.module.dataReport.service.impl;

import com.szkingdom.module.dataReport.vo.response.DictItemInfo;
import com.szkingdom.module.dataReport.vo.response.ReportImportPreview;
import com.szkingdom.module.dataReport.vo.response.ReportImportPreview.Problem;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.xmlbeans.impl.values.XmlValueOutOfRangeException;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;

/** 定义数据报送 Excel 的页签、列映射和字典范围，并读取带单元格位置的业务行。 */
final class ReportImportSheets {
    static final String FULL_TEMPLATE = "template/dataReport/科技资产底数填报模板_全量表单.xlsx";
    private static final int DEFAULT_STORAGE_ROW = 279;
    private static final int STORAGE_LOCATION_COLUMN = 8;
    private static final String DEFAULT_STORAGE_LOCATION = "境内";
    private static final Set<String> AUXILIARY = Set.of("字典值", "字段说明", "_下拉列表");
    private static final Pattern ISO_DATE_CELL = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}(?:T.*)?$");

    // Column specifications use the stored DTO property, dictionary key and optional conversion.
    static final Spec ORG = spec("表1 机构基本信息", CATEGORY_ORG_BASIC, 3,
            "- - - - - - - haveSub:! companyName coversAllInformationSystems:! systemNameLv0 participated:!");
    static final Spec STAFF = spec("表2.1.人员投入", CATEGORY_STAFF_INPUT, 4,
            "employees itEmployees securityEmployees outsourcingEmployees trainingCount remark");
    static final Spec GOVERNANCE = spec("表2.2.信息技术治理委员会或类似机构", CATEGORY_IT_GOV_COMMITTEE, 3,
            "committeeMembers committeeItMembers committeeMeetingCount time:date mainTopics");
    static final Spec LEADER = spec("表2.3.分管信息技术的公司领导", CATEGORY_IT_LEADER, 3,
            "name position workPhone mobilePhone email");
    static final Spec DEPARTMENT = spec("表2.4.信息科技部门信息", CATEGORY_IT_DEPARTMENT, 3,
            "name type:DEPT_DUTY_TYPE:list description ownerName ownerPosition ownerWorkPhone ownerPhone ownerEmail");
    static final Spec INVESTMENT = spec("表3 资金投入", CATEGORY_CAPITAL_INVESTMENT, 4,
            "lastYearItInvestmentAmount:money lastYearNetProfit:money lastYearOperatingIncome:money lastYearNetworkSecurityInvestment:money itAssetTotalValue:money remark");
    static final Spec ROOM = spec("表4.1.机房", CATEGORY_COMPUTER_ROOM, 3,
            "roomName roomLevels:COMPUTER_ROOM_LEVEL:tree operateMode:ROOM_OPERATE_MODE address cabinetCount");
    static final Spec CLOUD = spec("表4.2.云平台", CATEGORY_CLOUD_PLATFORM, 4,
            "cloudName cloudType:CLOUD_TYPE brand:CLOUD_VENDOR brandValue creditCode isDomestic:@");
    static final Spec INTERNET = spec("表4.3.互联网资源信息", CATEGORY_INTERNET_RESOURCE, 4,
            "addressSegment addressRemark - mainDomain");
    static final Spec DEVICE = spec("表4.4.网络设备", CATEGORY_NETWORK_DEVICE, 4,
            "type:NETWORK_DEVICE_TYPE typeValue vendor:NETWORK_DEV_VENDOR vendorValue creditCode isDomestic:@");
    static final Spec SECURITY = spec("表4.5.网络安全防护", CATEGORY_NETWORK_SECURITY, 4,
            "productCategory type typeValue vendor:NETWORK_SEC_DEVICE_VENDOR vendorValue creditCode isDomestic:@");
    static final Spec LEVEL = spec("表5.1网络安全等级保护", CATEGORY_LEVEL_PROTECTION, 4,
            "filedSystemName filingCertificateNo classificationLevel:ISOP_LEVEL classificationDate:month assessmentReportDate:month");
    static final Spec CRYPTO = spec("表5.2.商用密码应用安全评估（等保三级以上的系统必填）", CATEGORY_CRYPTO_ASSESSMENT, 4,
            "systemName assessmentDone:CRYPTO_ASSESSMENT assessmentOrg assessmentResult assessmentDate:month");
    static final Spec CRITICAL = spec("表5.3.关基保护评估情况（限关基单位填）", CATEGORY_CRITICAL_ASSESSMENT, 3,
            "assessmentOrg assessmentResult assessmentDate:month");
    static final Spec DRILL = spec("表5.4.攻防演练情况", CATEGORY_CYBER_DRILL, 3,
            "drillLevel:ATTACK_DEFENSE_DRILL_LEVEL drillPeriod:date drillEnd:date drillResult issues rectification");
    static final Spec AUDIT = spec("表5.5.信息技术审计", CATEGORY_RISK_AUDIT, 4,
            "type:IT_AUDIT_TYPE scope:IT_AUDIT_SCOPE:csv scopeValue period:month endMonth:month");
    static final Spec SYSTEM = system("表6.1.重要信息系统基本情况", 3,
            "name category:SYS_CATEGORY:csv businessTypeParent businessType businessTypeValue critical:! realTimeSystem:! protectionLevel:ISOP_LEVEL certificateNo onlineDate:month devMode:DEV_MODE vendorName vendorCode");
    static final Spec SYSTEM_CHANGE = system("表6.2.重要信息系统变更情况", 3,
            "name changeCount majorChangeCount emergencyChangeCount productionChangeSuccessCount");
    static final Spec BACKUP = system("表6.3.重要信息系统的灾备建设", 3,
            "name mainRoom localDrRoom localDrCapacity:percent remoteDrRoom remoteDrCapacity:percent backupType:DATA_BACKUP_TYPE:csv backupTypeValue backupFrequency:BACKUP_FREQ backupVerifyFrequency:BACKUP_FREQ backupLevel:SYS_BACKUP_CAP_LEVEL faultResponseLevel:SYS_BACKUP_CAP_LEVEL faultRto faultRpo disasterResponseLevel:SYS_BACKUP_CAP_LEVEL disasterRto disasterRpo majorDisasterResponseLevel:SYS_BACKUP_CAP_LEVEL majorDisasterRto majorDisasterRpo");
    static final Spec SUPPLY = system("表6.4.重要信息系统基础软硬件供应链", 8,
            "name productType dictValue actualValue version isDomestic:@");
    static final Spec LOG = system("表6.5.重要信息系统日志管理", 3,
            "name businessLogRetention systemLogRetention");
    static final Spec STRESS = system("表6.6.重要信息系统压力测试情况", 4,
            "name tradingSettlement:! systemCategories:SYS_STRESS_TEST_CATEGORY:list stressTestCount lastTestDate:month peakOrderRateMax peakOrderRateMaxStressTestResult totalOrderMax totalOrderMaxStressTestResult totalTradeMax totalTradeMaxStressTestResult dailySettlementMax dailySettlementMaxStressTestResult dailyAccountOpenMax dailyAccountOpenMaxStressTestResult peakOrderRateMax2 peakOrderRateMax2StressTestResult totalOrderMax2 totalOrderMax2StressTestResult totalTradeMax2 totalTradeMax2StressTestResult totalTradeMax3 totalTradeMax3StressTestResult totalPositionMax dailySettlementCapacityStressTestResult dailyAccountOpenMax2 dailyAccountOpenMax2StressTestResult");
    static final Spec SECURITY_CHECK = system("表6.7.重要信息系统安全检查情况", 3,
            "name vulnScanFrequency:SEC_CHECK_FREQ vulnScanFrequencyValue pentestFrequency:SEC_CHECK_FREQ pentestFrequencyValue");
    static final Spec EMERGENCY = system("表6.8.重要信息系统应急演练", 3,
            "name drillDate:month drillScope:EMER_DRILL_SCENE:csv drillScopeValue");
    static final Spec WEBSITE = spec("表7 门户网站", CATEGORY_WEBSITE, 3,
            "url devMode:DEV_MODE vendorName vendorCode tamperProofVendorName tamperProofVendorCode");
    static final Spec AI = spec("表8 生成式人工智能（大语言模型）", CATEGORY_AI_MODEL, 3,
            "appName name buildMode:BUILD_MODE isDomestic:@ vendorName vendorCode mainFunction:AI_MAIN_FUNC:list mainFunctionValue scenario:AI_APPLY_SCENE:list scenarioValue appMode:AI_APPLY_SER_MOD:list serviceScale:SERVICE_OBJECT_SCALE tradingExecution:! customerCount onlineDate:month securityAssessmentDone:! evaluationOrg evaluationOrgCode evaluationDate:month evaluationResult filed:! filingNo filingDate:month");
    static final Spec DATA = spec("表9 重要及核心数据", CATEGORY_IMPORTANT_DATA, 3,
            "name:DATA_NAME_TYPE nameValue category totalGb:money personalInfoTotal storageSystems protectionLevel cloudPlatform:DATA_STORE_CLOUD storageLocation external:! externalName entrusted:! entrustedName joint:! jointName exportSecurityAssessmentFiled:! exportSecurityAssessmentDate:month riskAssessmentDone:! riskAssessmentDate:month riskAssessmentOrg riskAssessmentOrgCode riskAssessmentResult");
    static final Spec PLAN = spec("表10.1.年度重大变更计划（限核心机构填报）", CATEGORY_CHANGE_PLAN, 3,
            "name critical:! type:SYS_CHANGE_TYPE typeValue content period:month");
    static final Spec CHANGE = spec("表10.2.重大变更记录（限核心机构填报）", CATEGORY_CHANGE_RECORD, 3,
            "yearStartPlannedChange:! type:SYS_CHANGE_TYPE typeValue name summary result emergency:! actualPeriod:date actualEnd:date");

    static final List<Spec> SYSTEM_SHEETS = List.of(SYSTEM, SYSTEM_CHANGE, BACKUP, SUPPLY, LOG, STRESS, SECURITY_CHECK, EMERGENCY);
    static final List<Spec> SHEETS = List.of(ORG, STAFF, GOVERNANCE, LEADER, DEPARTMENT, INVESTMENT, ROOM,
            CLOUD, INTERNET, DEVICE, SECURITY, LEVEL, CRYPTO, CRITICAL, DRILL, AUDIT, SYSTEM, SYSTEM_CHANGE,
            BACKUP, SUPPLY, LOG, STRESS, SECURITY_CHECK, EMERGENCY, WEBSITE, AI, DATA, PLAN, CHANGE);

    /** 描述页签名称、所属表单、业务起始行和按列排列的映射。 */
    record Spec(String name, String category, int firstRow, List<Column> columns) {
        /** 按从零开始的列索引取得映射配置。 */
        Column column(int index) { return columns.get(index); }
    }

    /** 描述单列对应的表单属性、转换规则和多选值存储结构。 */
    record Column(String field, String conversion, String shape) {}

    /** 配置归属重要信息系统表单的工作表。 */
    private static Spec system(String name, int row, String fields) {
        return spec(name, CATEGORY_IMPORTANT_SYSTEM, row, fields);
    }

    /** 将列定义拆成属性、转换规则和存储结构，按 Excel 原始列顺序保存。 */
    private static Spec spec(String name, String category, int row, String fields) {
        return new Spec(name, category, row, Arrays.stream(fields.split(" ")).map(value -> {
            String[] parts = value.split(":");
            return new Column(parts[0], parts.length > 1 ? parts[1] : "", parts.length > 2 ? parts[2] : "");
        }).toList());
    }

    /** 按列确定表 1 的归属表单，使各表单只读取任务范围内的内容。 */
    static String fieldCategory(Spec spec, int column) {
        if (spec != ORG || column < 9) return spec.category();
        return column < 11 ? CATEGORY_LEVEL_PROTECTION : CATEGORY_CYBER_DRILL;
    }

    /** 按任务的表单编码计算适用页签，表 1 由任一所属表单触发。 */
    static List<Spec> applicableSheets(Set<String> categories) {
        return SHEETS.stream().filter(spec -> spec == ORG
                ? categories.contains(CATEGORY_ORG_BASIC) || categories.contains(CATEGORY_LEVEL_PROTECTION)
                    || categories.contains(CATEGORY_CYBER_DRILL)
                : categories.contains(spec.category())).toList();
    }

    /** 汇总适用页签及联动字段所需的字典编码，供预检批量查询。 */
    static Set<String> dictionaryCodes(Set<String> categories) {
        Set<String> codes = new TreeSet<>();
        for (Spec spec : applicableSheets(categories)) {
            for (Column column : spec.columns()) {
                if (column.conversion().matches("[A-Z_]+")) codes.add(column.conversion());
                if ("@".equals(column.conversion())) codes.add("D_051");
            }
        }
        if (categories.contains(CATEGORY_IMPORTANT_SYSTEM)) {
            codes.addAll(List.of("SYS_BUSINESS_TYPE", "OS_PROD", "DB_PROD", "MID_PROD", "CPU_PROD", "SERVER_VENDOR"));
        }
        if (categories.contains(CATEGORY_NETWORK_SECURITY)) {
            codes.addAll(List.of("NETWORK_SEC_DEVICE_TYPE", "HOST_SEC_TYPE", "DATA_SEC_TYPE", "DEVELOP_SEC_TYPE",
                    "CLOUD_SEC_TYPE", "APP_SEC_TYPE", "SEC_OPERA_TYPE", "SEC_SER_TYPE"));
        }
        if (categories.contains(CATEGORY_IMPORTANT_DATA)) codes.addAll(List.of("DATA_STORE_LOC", "ISOP_LEVEL", "DATA_PROC_INTERACT"));
        return codes;
    }

    /** 保存正式业务行的页签、原始行号和按原列排序的值。 */
    record ExcelRow(Spec sheet, int number, List<String> values) {
        /** 按原始零基列号取值，跳过的列保留空字符串。 */
        String value(int column) { return values.get(column); }
        /** 判断指定列是否有参与导入的业务值。 */
        boolean has(int column) { return !value(column).isEmpty(); }
        /** 检查指定列区间是否存在业务值，结束列索引不含在内。 */
        boolean hasAny(int from, int to) {
            return values.subList(from, to).stream().anyMatch(value -> !value.isEmpty());
        }
    }

    /** 构造起始行的空记录，用于定位其他工作表联动要求补填的单元格。 */
    static ExcelRow firstRow(Spec spec) {
        return new ExcelRow(spec, spec.firstRow(), Collections.nCopies(spec.columns().size(), ""));
    }

    /** 以全量模板核对已上传页签的表头，读取任务内的正式数据，并检查缺少的页签。 */
    static Map<Spec, List<ExcelRow>> read(InputStream input, Set<String> scope, ReportImportPreview result)
            throws IOException {
        DataFormatter formatter = new DataFormatter(Locale.ROOT);
        Map<Spec, List<ExcelRow>> records = new LinkedHashMap<>();
        try (XSSFWorkbook workbook = new XSSFWorkbook(input);
             InputStream template = new ClassPathResource(FULL_TEMPLATE).getInputStream();
             XSSFWorkbook reference = new XSSFWorkbook(template)) {
            Set<String> recognized = new HashSet<>();
            SHEETS.forEach(spec -> recognized.add(spec.name()));
            for (Sheet sheet : workbook) {
                String name = sheet.getSheetName();
                if ((workbook.getSheetIndex(sheet) == 0 && "填报说明".equals(name)) || AUXILIARY.contains(name)) continue;
                if (!recognized.contains(name) && hasContent(sheet, formatter)) {
                    result.getErrors().add(new Problem(name, null, null, null, "UNKNOWN_SHEET", "无法识别的页签"));
                }
            }
            for (Spec spec : applicableSheets(scope)) {
                Sheet sheet = workbook.getSheet(spec.name());
                if (sheet == null) continue;
                Row expected = reference.getSheet(spec.name()).getRow(0);
                Row actual = sheet.getRow(0);
                boolean validHeader = true;
                for (int col = 0; col < spec.columns().size(); col++) {
                    if (!header(expected, col, formatter).equals(header(actual, col, formatter))) {
                        problem(result, spec, 1, col, null, "HEADER", "表头应为「" + header(expected, col, formatter) + "」");
                        validHeader = false;
                    }
                }
                if (!validHeader) continue;
                List<ExcelRow> rows = new ArrayList<>();
                for (Row row : sheet) {
                    if (row.getRowNum() + 1 < spec.firstRow()) continue;
                    List<String> values = new ArrayList<>(spec.columns().size());
                    List<Integer> formulas = new ArrayList<>();
                    boolean hasData = false;
                    for (int col = 0; col < spec.columns().size(); col++) {
                        Cell cell = row.getCell(col);
                        Column field = spec.column(col);
                        boolean include = !"-".equals(field.field()) && scope.contains(fieldCategory(spec, col));
                        if (include && cell != null && cellType(cell) == CellType.FORMULA
                                && !(spec == DATA && col == 2)) formulas.add(col);
                        String value = include ? text(cell, field.conversion(), formatter) : "";
                        values.add(value);
                        hasData |= !value.isEmpty();
                    }
                    int number = row.getRowNum() + 1;
                    if (spec == DATA && number == DEFAULT_STORAGE_ROW
                            && DEFAULT_STORAGE_LOCATION.equals(values.get(STORAGE_LOCATION_COLUMN))
                            && values.stream().filter(value -> !value.isBlank()).count() == 1) continue;
                    if (hasData) {
                        ExcelRow record = new ExcelRow(spec, number, values);
                        for (int col : formulas) {
                            problem(result, spec, number, col, ReportImportConversion.indicator(record, col), "FORMAT", spec == CRYPTO && col == 0
                                    ? "请填写表5.1的实际备案系统名称" : "请填写实际业务值");
                        }
                        rows.add(record);
                    }
                }
                records.put(spec, rows);
            }
            checkMissingSheets(workbook, scope, records, result);
        }
        return records;
    }

    /** 按正式填报行及表 6.1 H 列决定哪些缺页需要阻止确认。 */
    private static void checkMissingSheets(Workbook workbook, Set<String> scope, Map<Spec, List<ExcelRow>> records,
                                           ReportImportPreview result) {
        Map<Spec, String> dependencies = new LinkedHashMap<>();
        var systemRows = records.getOrDefault(SYSTEM, List.of());
        if (!systemRows.isEmpty()) {
            dependencies.put(ROOM, "表6.1有填报数据时，必须提供此页签");
            dependencies.put(CLOUD, "表6.1有填报数据时，必须提供此页签");
            systemRows.stream().filter(row -> requiresCertificate(row.value(7)))
                    .findFirst().ifPresent(row -> dependencies.put(LEVEL,
                            "表6.1第" + row.number() + "行H列的等保级别需要关联此页签"));
        }
        if (!records.getOrDefault(CRYPTO, List.of()).isEmpty()) {
            dependencies.putIfAbsent(LEVEL, "表5.2有填报数据时，必须提供此页签");
        }
        dependencies.forEach((spec, message) -> {
            if (workbook.getSheet(spec.name()) == null) {
                result.getErrors().add(new Problem(spec.name(), null, null, null, "MISSING_RELATED_SHEET", message));
            }
        });
        for (Spec spec : applicableSheets(scope)) {
            if (workbook.getSheet(spec.name()) == null && !dependencies.containsKey(spec)) {
                result.getWarnings().add(new Problem(spec.name(), null, null, null, "MISSING_SHEET", "未上传此页签"));
            }
        }
    }

    static boolean requiresCertificate(String level) {
        return !level.isEmpty() && !"一级".equals(level) && !"未定级".equals(level);
    }

    /** 清除下载模板中表 9 的旧存储位置默认值，避免被识别为正式填报数据。 */
    static void removeStorageLocationDefault(Workbook workbook) {
        Sheet sheet = workbook.getSheet(DATA.name());
        if (sheet == null) return;
        Row row = sheet.getRow(DEFAULT_STORAGE_ROW - 1);
        Cell cell = row == null ? null : row.getCell(STORAGE_LOCATION_COLUMN);
        if (cell != null && cellType(cell) == CellType.STRING
                && DEFAULT_STORAGE_LOCATION.equals(display(cell, new DataFormatter(Locale.ROOT)))) {
            cell.setCellType(CellType.BLANK);
        }
    }

    /** 以单元格显示值读取表头，空表头按空字符串参与比较。 */
    private static String header(Row row, int col, DataFormatter formatter) {
        return row == null ? "" : display(row.getCell(col), formatter);
    }

    /** 识别未知页签是否含有实际内容，公式及纯样式不计入。 */
    private static boolean hasContent(Sheet sheet, DataFormatter formatter) {
        for (Row row : sheet) {
            for (Cell cell : row) {
                if (cellType(cell) != CellType.FORMULA && !display(cell, formatter).isBlank()) return true;
            }
        }
        return false;
    }

    /** 规范化日期、百分比等单元格值，保留 Excel 格式显示的编号前导零。 */
    private static String text(Cell cell, String conversion, DataFormatter formatter) {
        if (cell == null) return "";
        CellType type = cellType(cell);
        if (type == CellType.FORMULA) return "";
        String isoDate = isoDateValue(cell);
        if (isoDate != null) return formatIsoDate(isoDate, conversion);
        if (type == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                var date = cell.getDateCellValue().toInstant()
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                return "month".equals(conversion) ? YearMonth.from(date).toString() : date.toString();
            }
            if ("percent".equals(conversion)) {
                return BigDecimal.valueOf(cell.getNumericCellValue()).movePointRight(2).stripTrailingZeros().toPlainString() + "%";
            }
            String display = formatter.formatCellValue(cell).strip();
            if (display.matches("-?[0-9]+")) return display;
            return BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString();
        }
        return display(cell, formatter).strip();
    }

    /** 读取单元格类型，兼容旧版 XMLBeans 无法枚举 OOXML 日期类型 d 的情况。 */
    private static CellType cellType(Cell cell) {
        if (cell == null) return CellType.BLANK;
        try {
            return cell.getCellTypeEnum();
        } catch (XmlValueOutOfRangeException exception) {
            if (cell instanceof XSSFCell) return CellType.STRING;
            throw exception;
        }
    }

    /** 读取 OOXML t="d" 日期单元格的原始 ISO 日期值，避免调用不支持 d 的单元格类型枚举。 */
    private static String isoDateValue(Cell cell) {
        if (!(cell instanceof XSSFCell xssfCell)) return null;
        String raw = xssfCell.getRawValue();
        if (raw == null || !ISO_DATE_CELL.matcher(raw).matches() || raw.length() < 10) return null;
        try {
            LocalDate.parse(raw.substring(0, 10));
            return raw;
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    /** 将 OOXML ISO 日期转换成导入约定的日期或年月格式。 */
    private static String formatIsoDate(String value, String conversion) {
        if (!"date".equals(conversion) && !"month".equals(conversion)) return value.strip();
        LocalDate date = LocalDate.parse(value.substring(0, 10));
        return "month".equals(conversion) ? YearMonth.from(date).toString() : date.toString();
    }

    /** 以显示值读取普通单元格，同时绕过旧版 POI 对 t="d" 的枚举解析。 */
    private static String display(Cell cell, DataFormatter formatter) {
        if (cell == null) return "";
        CellType type = cellType(cell);
        if (type == CellType.FORMULA) return formatter.formatCellValue(cell);
        String isoDate = isoDateValue(cell);
        if (isoDate != null) return isoDate;
        try {
            return formatter.formatCellValue(cell);
        } catch (XmlValueOutOfRangeException exception) {
            return cell instanceof XSSFCell xssfCell && xssfCell.getRawValue() != null
                    ? xssfCell.getRawValue() : "";
        }
    }

    /** 把工作表行号和零基列索引转换为预检界面可显示的错误位置。 */
    static void problem(ReportImportPreview result, Spec spec, int row, int col, String indicator, String type, String message) {
        result.getErrors().add(new Problem(spec.name(), row, CellReference.convertNumToColString(col), indicator, type, message));
    }

    /** 使用单次预检加载的字典条目进行单选、多选和父子联动匹配。 */
    static final class Dictionary {
        private final Map<String, List<DictItemInfo>> byCode = new HashMap<>();

        /** 按字典编码索引本批查到的候选项。 */
        Dictionary(Collection<DictItemInfo> values) {
            for (DictItemInfo value : values) {
                byCode.computeIfAbsent(value.getDictCode(), key -> new ArrayList<>()).add(value);
            }
        }

        /** 在允许的父项范围内按选项名称匹配字典条目。 */
        DictItemInfo find(String code, String name, String parent) {
            return items(code, parent).stream().filter(item -> name.equals(item.getItemName())).findFirst().orElse(null);
        }

        /** 将历史记录中的条目编码还原为名称，保留已存名称及当前字典未收录的值。 */
        String label(String code, String value) {
            List<DictItemInfo> items = byCode.getOrDefault(code, List.of());
            if (value.isEmpty() || items.stream().anyMatch(item -> value.equals(item.getItemName()))) return value;
            return items.stream().filter(item -> value.equals(item.getItemCode())).map(DictItemInfo::getItemName)
                    .filter(Objects::nonNull).findFirst().orElse(value);
        }

        /** 按已保存的业务子类取得父类名称。 */
        String parentName(String code, String childName) {
            return items(code, null).stream().filter(item -> childName.equals(item.getItemName()))
                    .map(DictItemInfo::getParentItemName).filter(Objects::nonNull).findFirst().orElse("");
        }

        /** 取得某字典的候选条目，需要时按父项编码过滤。 */
        List<DictItemInfo> items(String code, String parent) {
            return byCode.getOrDefault(code, List.of()).stream()
                    .filter(item -> parent == null || parent.equals(item.getParentItemCode())).toList();
        }

        /** 根据父项名称查找编码，供联动子项校验使用。 */
        String parentCode(String code, String name) {
            return items(code, null).stream().filter(item -> name.equals(item.getParentItemName()))
                    .map(DictItemInfo::getParentItemCode).filter(Objects::nonNull).findFirst().orElse(null);
        }

        /** 解析逗号分隔的多选值。启用最长匹配时优先识别自带逗号的完整字典项，保留空项供后续校验。 */
        List<String> split(String text, String code, boolean longestMatch) {
            if (!longestMatch) return Arrays.stream(text.split("[,，]", -1)).map(String::strip).toList();
            String options = items(code, null).stream().map(DictItemInfo::getItemName).filter(Objects::nonNull)
                    .filter(name -> !name.isBlank()).distinct().sorted(Comparator.comparingInt(String::length).reversed())
                    .map(Pattern::quote).reduce((left, right) -> left + "|" + right).orElse("(?!)");
            Matcher matcher = Pattern.compile("\\s*(" + options + ")(?=\\s*[,，]|\\s*$)").matcher(text);
            List<String> values = new ArrayList<>();
            int start = 0;
            while (start <= text.length()) {
                matcher.region(start, text.length());
                if (matcher.lookingAt()) {
                    values.add(matcher.group(1));
                    start = matcher.end();
                    while (start < text.length() && Character.isWhitespace(text.charAt(start))) start++;
                } else {
                    int end = start;
                    while (end < text.length() && text.charAt(end) != ',' && text.charAt(end) != '，') end++;
                    values.add(text.substring(start, end).strip());
                    start = end;
                }
                if (start == text.length()) break;
                start++;
                if (start == text.length()) {
                    values.add("");
                    break;
                }
            }
            return values;
        }
    }

    private ReportImportSheets() {}
}
