package com.szkingdom.module.dataReport.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.MissingNode;
import com.szkingdom.module.dataReport.dto.form.CryptoAssessmentDTO;
import com.szkingdom.module.dataReport.dto.form.CyberDrillDTO;
import com.szkingdom.module.dataReport.dto.form.LevelProtectionDTO;
import com.szkingdom.module.dataReport.dto.form.LevelProtectionSystemInfo;
import com.szkingdom.module.dataReport.dto.form.LevelSon.DataInteractionInfo;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.dataReport.util.IndicatorRemark;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;
import static com.szkingdom.module.dataReport.service.impl.ReportImportConversion.INTERACTION_TYPES;
import static com.szkingdom.module.dataReport.service.impl.ReportImportConversion.PRODUCTS;
import static com.szkingdom.module.dataReport.service.impl.ReportImportConversion.SUPPLIES;
import static com.szkingdom.module.dataReport.service.impl.ReportImportConversion.elements;
import static com.szkingdom.module.dataReport.service.impl.ReportImportConversion.text;
import static com.szkingdom.module.dataReport.service.impl.ReportImportSheets.*;
import static com.szkingdom.module.dataReport.service.impl.ReportImportSheets.Dictionary;

/** 将已按任务筛选的报送快照写入全量模板中的业务列。 */
final class ReportRecordWorkbook {
    private static final String COMMA = "，";
    private static final String YES = "是";
    private static final String NO = "否";
    private static final Pattern MONTH_RANGE = Pattern.compile("(\\d{4}-\\d{2})\\s*[-—~～至]\\s*(\\d{4}-\\d{2})");
    private static final Pattern DATE_RANGE =
            Pattern.compile("(\\d{4}-\\d{2}-\\d{2})\\s*[-—~～至]\\s*(\\d{4}-\\d{2}-\\d{2})");
    private static final List<String> ORG_FIELDS = List.of("orgFullName", "orgShortName", "unifiedSocialCreditCode",
            "orgType", "establishmentDate", "registeredCapital", "regionName");
    private static final Map<Spec, List<Integer>> OTHER_COLUMNS = Map.ofEntries(
            Map.entry(CLOUD, List.of(2)), Map.entry(DEVICE, List.of(0, 2)),
            Map.entry(AUDIT, List.of(1)), Map.entry(SYSTEM, List.of(3)), Map.entry(BACKUP, List.of(6)),
            Map.entry(SECURITY_CHECK, List.of(1, 3)),
            Map.entry(EMERGENCY, List.of(2)), Map.entry(AI, List.of(6, 8)), Map.entry(DATA, List.of(0)),
            Map.entry(PLAN, List.of(2)), Map.entry(CHANGE, List.of(1)));

    private final Map<String, JsonNode> forms = new HashMap<>();
    private final Dictionary dictionary;

    /** 解析下载快照，供共享页签及明细表从各自归属的表单取值。 */
    private ReportRecordWorkbook(Map<String, String> data, ObjectMapper mapper, Dictionary dictionary)
            throws IOException {
        this.dictionary = dictionary;
        for (var entry : data.entrySet()) {
            if (StringUtils.isNotBlank(entry.getValue())) {
                forms.put(entry.getKey(), mapper.readTree(entry.getValue()));
            }
        }
    }

    /** 保留说明页和含有记录的业务页，并沿用模板页签的顺序。 */
    static DocUtil.DownloadFile build(Map<String, String> data, String orgName, String year, ObjectMapper mapper,
                                     Dictionary dictionary) throws IOException {
        var report = new ReportRecordWorkbook(data, mapper, dictionary);
        try (InputStream input = new ClassPathResource(FULL_TEMPLATE).getInputStream();
             XSSFWorkbook workbook = new XSSFWorkbook(input);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            XSSFSheet instructions = workbook.getSheetAt(0);
            instructions.getRow(0).getCell(1).setCellValue(StringUtils.defaultString(orgName));
            instructions.getRow(0).getCell(3).setCellValue(StringUtils.defaultString(year));

            // 填写用的下拉和命名区域引用完整模板，裁剪前移除以避免对已删除页签的引用。
            new ArrayList<>(workbook.getAllNames()).forEach(workbook::removeName);
            Map<String, Spec> specs = applicableSheets(data.keySet()).stream()
                    .collect(Collectors.toMap(Spec::name, spec -> spec));
            for (int index = workbook.getNumberOfSheets() - 1; index > 0; index--) {
                XSSFSheet sheet = workbook.getSheetAt(index);
                Spec spec = specs.get(sheet.getSheetName());
                List<List<String>> rows = spec == null ? List.of() : report.rows(spec);
                if (rows.isEmpty()) {
                    workbook.removeSheetAt(index);
                } else {
                    writeRows(sheet, spec, rows);
                }
            }
            workbook.setActiveSheet(0);
            workbook.setSelectedTab(0);
            workbook.write(output);
            return new DocUtil.DownloadFile("填报数据.xlsx", output.toByteArray());
        }
    }

    /** 取得当前页签的业务行，按导入起止列处理单对象、列表与组合表单。 */
    private List<List<String>> rows(Spec spec) {
        JsonNode form = form(spec.category());
        List<List<String>> rows = new ArrayList<>();
        if (spec == ORG) {
            rows.add(orgRow());
        } else if (spec == GOVERNANCE) {
            rows.addAll(governanceRows(form));
        } else if (spec == INTERNET) {
            rows.addAll(internetRows(form));
        } else if (spec == SECURITY) {
            rows.addAll(securityRows(form));
        } else if (SYSTEM_SHEETS.contains(spec)) {
            for (JsonNode system : elements(form)) {
                rows.addAll(systemRows(spec, system));
            }
        } else if (spec == LEVEL) {
            elements(form.path("levelProtectionSystems")).forEach(detail -> rows.add(cells(spec, detail)));
        } else if (spec == DRILL) {
            if (CyberDrillDTO.requiresDrillDetails(text(form, "participated"))) {
                elements(form.path("drillDetails")).forEach(detail -> rows.add(cells(spec, detail)));
            }
        } else {
            if (form.isObject()) {
                rows.add(cells(spec, form));
            } else {
                elements(form).forEach(record -> rows.add(cells(spec, record)));
            }
        }
        return rows.stream().filter(row -> row.stream().anyMatch(StringUtils::isNotBlank)).toList();
    }

    /** 从机构、等保和攻防演习三份表单填充表 1 各自负责的列。 */
    private List<String> orgRow() {
        List<String> row = new ArrayList<>(Collections.nCopies(ORG.columns().size(), ""));
        for (int col = 0; col < ORG_FIELDS.size(); col++) {
            row.set(col, text(form(CATEGORY_ORG_BASIC), ORG_FIELDS.get(col)));
        }
        for (int col = 7; col < row.size(); col++) {
            JsonNode form = form(fieldCategory(ORG, col));
            row.set(col, value(form.path(ORG.column(col).field()), ORG.column(col)));
        }
        row.set(8, join(form(CATEGORY_ORG_BASIC).path("companyName"), "", "；", null));
        if (LevelProtectionDTO.requiresUnclassifiedSystemName(row.get(9))) {
            row.set(10, join(form(CATEGORY_LEVEL_PROTECTION).path("systemNameLv0"), "", COMMA, null));
        } else {
            row.set(10, "");
        }
        return row;
    }

    /** 首行写委员会汇总，会议时间和议题按一会一行写入相邻列。 */
    private List<List<String>> governanceRows(JsonNode form) {
        List<List<String>> meetings = elements(form.path("committeeMeetings")).stream()
                .map(meeting -> cells(GOVERNANCE, meeting))
                .filter(row -> StringUtils.isNotBlank(row.get(3)) || StringUtils.isNotBlank(row.get(4)))
                .collect(Collectors.toCollection(ArrayList::new));
        if (meetings.isEmpty()) return List.of(cells(GOVERNANCE, form));
        List<String> summary = cells(GOVERNANCE, form);
        for (int col = 0; col < 3; col++) {
            meetings.get(0).set(col, summary.get(col));
        }
        return meetings;
    }

    /** 从独立的出口地址、主域名清单取数，始终跳过模板 C 列。 */
    private List<List<String>> internetRows(JsonNode form) {
        List<JsonNode> exits = elements(form.path("exitAddresses")).stream()
                .filter(exit -> !text(exit, "addressSegment").isEmpty() || !text(exit, "addressRemark").isEmpty()).toList();
        List<String> domains = elements(form.path("mainDomain")).stream().map(ReportRecordWorkbook::scalar)
                .filter(StringUtils::isNotBlank).toList();
        List<List<String>> rows = new ArrayList<>();
        for (int i = 0; i < Math.max(exits.size(), domains.size()); i++) {
            List<String> row = cells(INTERNET, i < exits.size() ? exits.get(i) : MissingNode.getInstance());
            if (i < domains.size()) row.set(3, domains.get(i));
            rows.add(row);
        }
        return rows;
    }

    /** 按模板大类汇总网络安全防护，并把各类专有字段写到统一列。 */
    private List<List<String>> securityRows(JsonNode form) {
        List<List<String>> rows = new ArrayList<>();
        for (var entry : PRODUCTS.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
            var product = entry.getValue();
            String prefix = product.prefix();
            for (JsonNode detail : elements(form.path(product.property()))) {
                String type = dictionary.label(product.dictionaryCode(), text(detail, prefix + "Type"));
                String vendor = dictionary.label("NETWORK_SEC_DEVICE_VENDOR", text(detail, prefix + "Vendor"));
                List<String> row = List.of(type, other(type, text(detail, prefix + "TypeValue")), vendor,
                        other(vendor, text(detail, prefix + "VendorValue")), text(detail, prefix + "CreditCode"),
                        domestic(text(detail, "isDomestic")));
                if (row.stream().allMatch(String::isBlank)) continue;
                List<String> result = new ArrayList<>();
                result.add(entry.getKey());
                result.addAll(row);
                rows.add(result);
            }
        }
        return rows;
    }

    /** 按系统名称关联各子表，只有子表业务字段存在时才输出该行。 */
    private List<List<String>> systemRows(Spec spec, JsonNode system) {
        String name = text(system, "name");
        if (spec == SUPPLY) return supplyRows(system, name);
        if (spec == EMERGENCY) {
            List<List<String>> rows = new ArrayList<>();
            for (JsonNode detail : elements(system.path("emergencyDrill"))) {
                List<String> row = cells(spec, detail);
                if (row.subList(1, row.size()).stream().allMatch(String::isBlank)) continue;
                row.set(0, name);
                rows.add(row);
            }
            return rows;
        }
        List<String> row = cells(spec, system);
        if (spec == SYSTEM) {
            row.set(2, StringUtils.defaultIfBlank(dictionary.parentName("SYS_BUSINESS_TYPE", row.get(3)), row.get(2)));
        } else if (row.subList(1, row.size()).stream().allMatch(String::isBlank)) {
            return List.of();
        }
        return List.of(row);
    }

    /** 展开供应链产品，云平台与服务器仅填写模板为该类型定义的列。 */
    private List<List<String>> supplyRows(JsonNode system, String name) {
        List<List<String>> rows = new ArrayList<>();
        for (var entry : SUPPLIES.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
            var supply = entry.getValue();
            if ("cloudVendor".equals(supply.property())) {
                String cloud = text(system, supply.property());
                if (!cloud.isEmpty()) rows.add(List.of(name, entry.getKey(), cloud, "", "", ""));
                continue;
            }
            for (JsonNode detail : elements(system.path(supply.property()))) {
                String product = dictionary.label(supply.dictionaryCode(), text(detail, "dictValue"));
                String custom = other(product, text(detail, "actualValue"));
                String version = "serverVendor".equals(supply.property()) ? "" : text(detail, "version");
                String location = domestic(text(detail, "isDomestic"));
                if (List.of(product, custom, version, location).stream().anyMatch(StringUtils::isNotBlank)) {
                    rows.add(List.of(name, entry.getKey(), product, custom, version, location));
                }
            }
        }
        return rows;
    }

    /** 按配置转换一条记录，补充模板中的说明、日期区间及派生列。 */
    private List<String> cells(Spec spec, JsonNode record) {
        List<String> row = new ArrayList<>(spec.columns().size());
        for (Column column : spec.columns()) {
            row.add(value(record.path(column.field()), column));
        }
        if (spec == SYSTEM) row.set(3, dictionary.label("SYS_BUSINESS_TYPE", row.get(3)));
        for (int selection : OTHER_COLUMNS.getOrDefault(spec, List.of())) {
            row.set(selection + 1, other(row.get(selection), row.get(selection + 1)));
        }
        if (spec == STAFF) {
            row.set(5, remarks(record, "itEmployees", "securityEmployees"));
        } else if (spec == INVESTMENT) {
            row.set(5, remarks(record, "lastYearItInvestmentAmount", "lastYearNetworkSecurityInvestment"));
        } else if (spec == LEVEL && !LevelProtectionSystemInfo.requiresFilingDetails(row.get(2))) {
            row.set(1, "");
            row.set(3, "");
            row.set(4, "");
        } else if (spec == CRYPTO && !CryptoAssessmentDTO.requiresAssessmentDetails(row.get(1))) {
            row.set(2, "");
            row.set(3, "");
            row.set(4, "");
        } else if (spec == AUDIT) {
            splitRange(row, 3, MONTH_RANGE);
        } else if (spec == CHANGE) {
            splitRange(row, 7, DATE_RANGE);
        } else if (spec == DRILL) {
            splitRange(row, 1, DATE_RANGE);
            if ("file".equals(text(record, "rectificationType"))) row.set(5, "");
        } else if (spec == DATA) {
            importantData(row, record);
        }
        return row;
    }

    /** 将存储系统配对写入 F/G，恢复存储位置单选值，并按交互类型展开开关和处理者。 */
    private void importantData(List<String> row, JsonNode record) {
        List<JsonNode> systems = elements(record.path("storageSystems")).stream()
                .filter(system -> !text(system, "systemName").isEmpty() || !text(system, "protectionLevel").isEmpty()).toList();
        row.set(5, systems.stream().map(system -> text(system, "systemName")).collect(Collectors.joining(COMMA)));
        row.set(6, systems.stream().map(system -> dictionary.label("ISOP_LEVEL", text(system, "protectionLevel")))
                .collect(Collectors.joining(COMMA)));
        List<String> locations = dictionary.split(row.get(8), "DATA_STORE_LOC", false).stream()
                .map(item -> dictionary.label("DATA_STORE_LOC", item)).toList();
        row.set(8, locations.containsAll(List.of("境内", "境外")) ? "境内外都有" : String.join(COMMA, locations));

        Map<String, List<String>> processors = new HashMap<>();
        for (JsonNode detail : elements(record.path("interactionDetails"))) {
            String interaction = dictionary.label("DATA_PROC_INTERACT", text(detail, "interaction"));
            if (INTERACTION_TYPES.contains(interaction) || DataInteractionInfo.NO_INTERACTION.equals(interaction)) {
                processors.computeIfAbsent(interaction, key -> new ArrayList<>()).add(text(detail, "otherDataProcessor"));
            }
        }
        if (processors.isEmpty()) return;
        for (int i = 0; i < INTERACTION_TYPES.size(); i++) {
            List<String> names = processors.get(INTERACTION_TYPES.get(i));
            row.set(9 + i * 2, names == null ? NO : YES);
            if (names != null) row.set(10 + i * 2, String.join(COMMA, names));
        }
    }

    /** 读取指定分类快照，缺失的分类视为无可导出字段。 */
    private JsonNode form(String category) {
        return forms.getOrDefault(category, MissingNode.getInstance());
    }

    /** 转换单元格显示值，字典多选统一用中文逗号连接。 */
    private String value(JsonNode node, Column column) {
        if ("-".equals(column.field())) return "";
        return switch (column.shape()) {
            case "list", "csv" -> join(node, column.conversion(), COMMA, null);
            case "tree" -> join(node, column.conversion(), COMMA, "itemName");
            default -> "@".equals(column.conversion()) ? domestic(scalar(node))
                    : dictionary.label(column.conversion(), scalar(node));
        };
    }

    /** 处理数组或历史文本多选值，保留本身含逗号的完整字典项。 */
    private String join(JsonNode node, String code, String separator, String child) {
        List<String> values;
        if (node.isArray()) {
            values = elements(node).stream().map(item -> child == null ? scalar(item) : text(item, child)).toList();
        } else if ("；".equals(separator)) {
            values = Arrays.asList(scalar(node).split("[;；]", -1));
        } else {
            values = dictionary.split(scalar(node), code, !code.isEmpty());
        }
        return values.stream().map(String::strip).filter(StringUtils::isNotBlank)
                .map(item -> dictionary.label(code, item)).collect(Collectors.joining(separator));
    }

    /** 读取标量值并兼容使用字典对象表示的历史选项。 */
    private static String scalar(JsonNode node) {
        return node.isObject() ? text(node, "itemName") : node.asText("").strip();
    }

    /** 只在选中其他时填充对应说明列。 */
    private static String other(String selection, String description) {
        return StringUtils.defaultString(IndicatorRemark.whenOther(selection, description));
    }

    /** 将线上是否国产还原为模板中的产品或厂商属地。 */
    private String domestic(String value) {
        return switch (dictionary.label("D_051", value)) {
            case YES -> "国内";
            case NO -> "国外";
            default -> value;
        };
    }

    /** 将同一行中两个零值指标的说明写入模板共用的备注列。 */
    private static String remarks(JsonNode record, String first, String second) {
        return List.of(first, second).stream().filter(field -> text(record, field).matches("[+-]?0+(\\.0+)?"))
                .map(field -> text(record, field + "Remark")).filter(StringUtils::isNotBlank).distinct()
                .collect(Collectors.joining("\n"));
    }

    /** 将线上保存的区间写到模板的起止列，未识别的旧值保留在起始列。 */
    private static void splitRange(List<String> row, int start, Pattern pattern) {
        var range = pattern.matcher(row.get(start));
        if (range.matches()) {
            row.set(start, range.group(1));
            row.set(start + 1, range.group(2));
        }
    }

    /** 保留业务列中的表头和示例，从配置的起始行清理模板预置值并写入正式数据。 */
    private static void writeRows(XSSFSheet sheet, Spec spec, List<List<String>> rows) {
        int columns = spec.columns().size();
        int first = spec.firstRow() - 1;
        if (sheet.getCTWorksheet().isSetDataValidations()) sheet.getCTWorksheet().unsetDataValidations();
        for (int i = sheet.getNumMergedRegions() - 1; i >= 0; i--) {
            if (sheet.getMergedRegion(i).getLastColumn() >= columns) sheet.removeMergedRegion(i);
        }
        for (Row row : sheet) {
            List<Cell> extras = new ArrayList<>();
            for (Cell cell : row) {
                if (cell.getColumnIndex() >= columns) extras.add(cell);
                else if (row.getRowNum() >= first && cell.getCellTypeEnum() != CellType.BLANK) cell.setCellType(CellType.BLANK);
            }
            extras.forEach(row::removeCell);
        }
        Row styleRow = sheet.getRow(first);
        for (int i = 0; i < rows.size(); i++) {
            Row row = sheet.getRow(first + i);
            if (row == null) {
                row = sheet.createRow(first + i);
                if (styleRow != null) row.setHeight(styleRow.getHeight());
            }
            for (int col = 0; col < columns; col++) {
                String value = rows.get(i).get(col);
                if (value.isEmpty()) continue;
                Cell cell = row.getCell(col);
                if (cell == null) {
                    cell = row.createCell(col);
                    Cell style = styleRow == null ? null : styleRow.getCell(col);
                    if (style != null) cell.setCellStyle(style.getCellStyle());
                }
                writeCell(cell, spec == ORG ? "" : spec.column(col).conversion(), value);
            }
        }
    }

    /** 用 Excel 日期和数值格式写入可计算的字段，编号及无法无损转换的历史值保留为文本。 */
    private static void writeCell(Cell cell, String conversion, String value) {
        String format = cell.getCellStyle().getDataFormatString();
        try {
            if (("date".equals(conversion) || "month".equals(conversion))
                    && DateUtil.isADateFormat(cell.getCellStyle().getDataFormat(), format)) {
                LocalDate date = "month".equals(conversion) ? YearMonth.parse(value).atDay(1) : LocalDate.parse(value);
                cell.setCellValue(java.sql.Date.valueOf(date));
                return;
            }
            if (format != null && format.matches("[#0,.]+%?") && value.matches("[+-]?(0|[1-9][0-9]*)(\\.[0-9]+)?%?")) {
                BigDecimal numeric = new BigDecimal(StringUtils.removeEnd(value, "%"));
                if (numeric.precision() <= 15 && (format.endsWith("%") || !value.endsWith("%"))) {
                    cell.setCellValue(("percent".equals(conversion) && format.endsWith("%")
                            ? numeric.movePointLeft(2) : numeric).doubleValue());
                    return;
                }
            }
        } catch (DateTimeParseException ignored) {
            // 历史草稿包含未规范的日期时，仍显示原始内容。
        }
        cell.setCellValue(value);
    }
}
