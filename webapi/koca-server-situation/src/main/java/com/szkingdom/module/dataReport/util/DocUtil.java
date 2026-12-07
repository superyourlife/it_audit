package com.szkingdom.module.dataReport.util;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.annotation.IndicatorCode;
import com.szkingdom.module.dataReport.dto.orgAsset.DictionaryLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 文档下载工具类。
 * <p>
 * 当前用于指标填报数据下载，提供 xlsx 文件构建、响应头封装、DTO 注解表头解析和值格式化能力。
 */
public final class DocUtil {

    private static final String EXCEL_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private static final String ZIP_CONTENT_TYPE = "application/zip";

    private static final int MAX_SHEET_NAME_LENGTH = 31;

    private static final int MIN_COLUMN_WIDTH = 10;

    private static final int MAX_COLUMN_WIDTH = 50;

    private static final int COLUMN_WIDTH_PADDING = 2;

    private DocUtil() {
    }

    /**
     * 将下载文件封装为 Spring 文件响应。
     *
     * @param downloadFile 下载文件对象
     * @return 文件下载响应
     */
    public static ResponseEntity<byte[]> buildDownloadResponse(DownloadFile downloadFile) {
        return buildDownloadResponse(downloadFile, EXCEL_CONTENT_TYPE);
    }

    /**
     * 将 ZIP 下载文件封装为 Spring 文件响应。
     *
     * @param downloadFile 下载文件对象
     * @return 文件下载响应
     */
    public static ResponseEntity<byte[]> buildZipDownloadResponse(DownloadFile downloadFile) {
        return buildDownloadResponse(downloadFile, ZIP_CONTENT_TYPE);
    }

    private static ResponseEntity<byte[]> buildDownloadResponse(DownloadFile downloadFile, String contentType) {
        String encodedFileName = URLEncoder.encode(downloadFile.getFileName(), StandardCharsets.UTF_8)
                .replace("+", "%20");
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + encodedFileName)
                .body(downloadFile.getContent());
    }

    /**
     * 构建 xlsx 下载文件。
     *
     * @param fileName 文件名
     * @param sheets   sheet 数据列表
     * @return 下载文件对象
     */
    public static DownloadFile buildXlsxDownloadFile(String fileName, List<SheetData> sheets) {
        return new DownloadFile(fileName, buildXlsx(sheets));
    }

    /**
     * 构建 ZIP 下载文件。
     *
     * @param fileName 下载文件名
     * @param files    ZIP 内文件列表
     * @return 下载文件对象
     */
    public static DownloadFile buildZipDownloadFile(String fileName, List<DownloadFile> files) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             ZipOutputStream zipOutputStream = new ZipOutputStream(outputStream, StandardCharsets.UTF_8)) {
            for (DownloadFile file : files == null ? List.<DownloadFile>of() : files) {
                if (file == null) {
                    continue;
                }
                putEntry(zipOutputStream, file.getFileName(), file.getContent());
            }
            zipOutputStream.finish();
            return new DownloadFile(fileName, outputStream.toByteArray());
        } catch (IOException e) {
            throw new BizException("200001", "生成下载文件失败");
        }
    }

    /**
     * 根据 DTO 对象行构建 sheet 数据。
     *
     * @param sheetName            sheet 名称
     * @param objectRows           DTO 对象行列表
     * @param targetTypes          DTO 类型列表，多个类型会合并为同一行表头
     * @param indicatorCodeMatcher 指标代码筛选器，空值表示导出全部指标字段
     * @param detailSheet          是否为列表明细 sheet，是则追加“序号”和“明细编号”
     * @param primaryIndicatorCode 主标识指标代码，当前 sheet 未包含时自动补充该列
     * @return sheet 数据
     */
    public static SheetData buildObjectSheet(
            String sheetName,
            List<ObjectRow> objectRows,
            List<Class<?>> targetTypes,
            Predicate<String> indicatorCodeMatcher,
            boolean detailSheet,
            String primaryIndicatorCode
    ) {
        List<ExportColumn> columns = resolveExportColumns(targetTypes, indicatorCodeMatcher, primaryIndicatorCode);
        List<String> headers = new ArrayList<>();
        if (detailSheet) {
            headers.add("序号");
            headers.add("明细编号");
        }
        headers.addAll(columns.stream().map(ExportColumn::getHeader).collect(Collectors.toList()));

        List<List<String>> rows = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(objectRows)) {
            int index = 1;
            for (ObjectRow objectRow : objectRows) {
                List<String> row = new ArrayList<>();
                if (detailSheet) {
                    row.add(String.valueOf(index++));
                    row.add(StringUtils.defaultString(objectRow.getDetailNo()));
                }
                for (ExportColumn column : columns) {
                    row.add(readColumnValue(objectRow, column));
                }
                rows.add(row);
            }
        }
        return new SheetData(sheetName, headers, rows);
    }

    /**
     * 按指标代码前缀构建 sheet 数据。
     *
     * @param sheetName            sheet 名称
     * @param objectRows           DTO 对象行列表
     * @param targetTypes          DTO 类型列表
     * @param indicatorCodePrefix  指标代码前缀
     * @param detailSheet          是否为列表明细 sheet
     * @param primaryIndicatorCode 主标识指标代码
     * @return sheet 数据
     */
    public static SheetData buildObjectSheetByPrefix(
            String sheetName,
            List<ObjectRow> objectRows,
            List<Class<?>> targetTypes,
            String indicatorCodePrefix,
            boolean detailSheet,
            String primaryIndicatorCode
    ) {
        return buildObjectSheet(sheetName, objectRows, targetTypes,
                code -> StringUtils.startsWith(code, indicatorCodePrefix),
                detailSheet, primaryIndicatorCode);
    }

    /**
     * 按指定指标代码集合构建 sheet 数据。
     *
     * @param sheetName            sheet 名称
     * @param objectRows           DTO 对象行列表
     * @param targetTypes          DTO 类型列表
     * @param indicatorCodes       需要导出的指标代码集合
     * @param detailSheet          是否为列表明细 sheet
     * @param primaryIndicatorCode 主标识指标代码
     * @return sheet 数据
     */
    public static SheetData buildObjectSheetByCodes(
            String sheetName,
            List<ObjectRow> objectRows,
            List<Class<?>> targetTypes,
            Collection<String> indicatorCodes,
            boolean detailSheet,
            String primaryIndicatorCode
    ) {
        Set<String> indicatorCodeSet = indicatorCodes == null ? Set.of() : new HashSet<>(indicatorCodes);
        return buildObjectSheet(sheetName, objectRows, targetTypes,
                code -> indicatorCodeSet.contains(code),
                detailSheet, primaryIndicatorCode);
    }

    /**
     * 创建单 DTO 对象行。
     *
     * @param value    DTO 对象
     * @param detailNo 明细编号
     * @return DTO 对象行
     */
    public static ObjectRow objectRow(Object value, String detailNo) {
        List<Object> values = new ArrayList<>();
        values.add(value);
        return new ObjectRow(values, detailNo);
    }

    /**
     * 创建多 DTO 合并对象行。
     *
     * @param values   DTO 对象列表
     * @param detailNo 明细编号
     * @return DTO 对象行
     */
    public static ObjectRow objectRow(List<?> values, String detailNo) {
        return new ObjectRow(new ArrayList<>(values), detailNo);
    }

    /**
     * 输出 xlsx 字节。
     *
     * @param sourceSheets sheet 数据列表
     * @return xlsx 文件字节
     */
    public static byte[] buildXlsx(List<SheetData> sourceSheets) {
        List<SheetData> sheets = normalizeSheets(sourceSheets);
        boolean multiline = sheets.stream().anyMatch(sheet -> sheet.multilineCells);
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             ZipOutputStream zipOutputStream = new ZipOutputStream(outputStream, StandardCharsets.UTF_8)) {
            putEntry(zipOutputStream, "[Content_Types].xml", buildContentTypesXml(sheets.size(), multiline));
            putEntry(zipOutputStream, "_rels/.rels", buildRootRelsXml());
            putEntry(zipOutputStream, "xl/workbook.xml", buildWorkbookXml(sheets));
            putEntry(zipOutputStream, "xl/_rels/workbook.xml.rels", buildWorkbookRelsXml(sheets.size(), multiline));
            if (multiline) {
                putEntry(zipOutputStream, "xl/styles.xml", buildMultilineStylesXml());
            }
            for (int i = 0; i < sheets.size(); i++) {
                putEntry(zipOutputStream, "xl/worksheets/sheet" + (i + 1) + ".xml",
                        buildWorksheetXml(sheets.get(i)));
            }
            zipOutputStream.finish();
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new BizException("200001", "生成下载文件失败");
        }
    }

    private static List<ExportColumn> resolveExportColumns(
            List<Class<?>> targetTypes,
            Predicate<String> indicatorCodeMatcher,
            String primaryIndicatorCode
    ) {
        List<ExportColumn> columns = new ArrayList<>();
        for (int targetIndex = 0; targetIndex < targetTypes.size(); targetIndex++) {
            Field previousIndicatorField = null;
            boolean previousIncluded = false;
            for (Field field : targetTypes.get(targetIndex).getDeclaredFields()) {
                IndicatorCode indicatorCode = field.getAnnotation(IndicatorCode.class);
                if (indicatorCode != null) {
                    boolean included = indicatorCodeMatcher == null
                            || indicatorCodeMatcher.test(indicatorCode.value());
                    if (included) {
                        columns.add(new ExportColumn(targetIndex, field, indicatorCode.value()));
                    }
                    previousIndicatorField = field;
                    previousIncluded = included;
                    continue;
                }

                // 自定义值字段按“指标字段名 + Value”约定保存，导出时跟随原指标列。
                if (previousIncluded
                        && previousIndicatorField != null
                        && Objects.equals(field.getName(), previousIndicatorField.getName() + "Value")) {
                    columns.add(new ExportColumn(targetIndex, field, null));
                }
            }
        }

        if (StringUtils.isNotBlank(primaryIndicatorCode)
                && columns.stream().noneMatch(column -> primaryIndicatorCode.equals(column.getIndicatorCode()))) {
            ExportColumn primaryColumn = findIndicatorColumn(targetTypes, primaryIndicatorCode);
            if (primaryColumn != null) {
                columns.add(0, primaryColumn);
            }
        }
        return columns;
    }

    private static ExportColumn findIndicatorColumn(List<Class<?>> targetTypes, String indicatorCode) {
        for (int targetIndex = 0; targetIndex < targetTypes.size(); targetIndex++) {
            for (Field field : targetTypes.get(targetIndex).getDeclaredFields()) {
                IndicatorCode annotation = field.getAnnotation(IndicatorCode.class);
                if (annotation != null && indicatorCode.equals(annotation.value())) {
                    return new ExportColumn(targetIndex, field, annotation.value());
                }
            }
        }
        return null;
    }

    private static String readColumnValue(ObjectRow objectRow, ExportColumn column) {
        if (objectRow == null || objectRow.getValues().size() <= column.getTargetIndex()) {
            return "";
        }
        Object target = objectRow.getValues().get(column.getTargetIndex());
        if (target == null) {
            return "";
        }

        try {
            Field field = column.getField();
            field.setAccessible(true);
            return formatCellValue(field.get(target));
        } catch (IllegalAccessException e) {
            throw new BizException("200001", "读取导出字段失败：" + column.getField().getName());
        }
    }

    private static String formatCellValue(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof DictionaryLevel dictionaryLevel) {
            return formatDictionaryLevel(dictionaryLevel);
        }
        if (value instanceof Collection<?> collection) {
            return collection.stream()
                    .map(DocUtil::formatCellValue)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.joining("、"));
        }
        return String.valueOf(value);
    }

    private static String formatDictionaryLevel(DictionaryLevel dictionaryLevel) {
        if (dictionaryLevel == null) {
            return "";
        }
        if (StringUtils.isBlank(dictionaryLevel.getParentItemName())) {
            return StringUtils.defaultString(dictionaryLevel.getItemName());
        }
        if (StringUtils.isBlank(dictionaryLevel.getItemName())) {
            return dictionaryLevel.getParentItemName();
        }
        return dictionaryLevel.getParentItemName() + "\\" + dictionaryLevel.getItemName();
    }

    private static List<SheetData> normalizeSheets(List<SheetData> sourceSheets) {
        List<SheetData> sheets = CollectionUtils.isEmpty(sourceSheets)
                ? List.of(new SheetData("Sheet1", List.of(), List.of()))
                : sourceSheets;
        Map<String, Integer> nameCountMap = new HashMap<>();
        List<SheetData> normalizedSheets = new ArrayList<>();
        for (SheetData sheet : sheets) {
            String sheetName = uniqueSheetName(sheet.getSheetName(), nameCountMap);
            normalizedSheets.add(new SheetData(sheetName, sheet.getHeaders(), sheet.getRows(),
                    sheet.getTitle(), sheet.getFrozenRows(), sheet.multilineCells));
        }
        return normalizedSheets;
    }

    private static String uniqueSheetName(String sheetName, Map<String, Integer> nameCountMap) {
        String normalizedName = normalizeSheetName(sheetName);
        int count = nameCountMap.getOrDefault(normalizedName, 0);
        nameCountMap.put(normalizedName, count + 1);
        if (count == 0) {
            return normalizedName;
        }

        String suffix = "(" + (count + 1) + ")";
        int maxBaseLength = MAX_SHEET_NAME_LENGTH - suffix.length();
        String baseName = normalizedName.length() > maxBaseLength
                ? normalizedName.substring(0, maxBaseLength)
                : normalizedName;
        return baseName + suffix;
    }

    private static String normalizeSheetName(String sheetName) {
        String normalizedName = StringUtils.defaultIfBlank(sheetName, "Sheet")
                .replaceAll("[\\\\/?*\\[\\]:]", "_")
                .trim();
        if (StringUtils.isBlank(normalizedName)) {
            normalizedName = "Sheet";
        }
        return normalizedName.length() > MAX_SHEET_NAME_LENGTH
                ? normalizedName.substring(0, MAX_SHEET_NAME_LENGTH)
                : normalizedName;
    }

    private static void putEntry(ZipOutputStream zipOutputStream, String entryName, String content)
            throws IOException {
        zipOutputStream.putNextEntry(new ZipEntry(entryName));
        zipOutputStream.write(content.getBytes(StandardCharsets.UTF_8));
        zipOutputStream.closeEntry();
    }

    private static void putEntry(ZipOutputStream zipOutputStream, String entryName, byte[] content)
            throws IOException {
        zipOutputStream.putNextEntry(new ZipEntry(entryName));
        zipOutputStream.write(content == null ? new byte[0] : content);
        zipOutputStream.closeEntry();
    }

    private static String buildContentTypesXml(int sheetCount, boolean multiline) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
                .append("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">")
                .append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>")
                .append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>")
                .append("<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>");
        for (int i = 1; i <= sheetCount; i++) {
            xml.append("<Override PartName=\"/xl/worksheets/sheet")
                    .append(i)
                    .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
        }
        if (multiline) {
            xml.append("<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>");
        }
        xml.append("</Types>");
        return xml.toString();
    }

    private static String buildRootRelsXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>";
    }

    private static String buildWorkbookXml(List<SheetData> sheets) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
                .append("<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" ")
                .append("xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">")
                .append("<sheets>");
        for (int i = 0; i < sheets.size(); i++) {
            xml.append("<sheet name=\"")
                    .append(escapeXmlAttribute(sheets.get(i).getSheetName()))
                    .append("\" sheetId=\"")
                    .append(i + 1)
                    .append("\" r:id=\"rId")
                    .append(i + 1)
                    .append("\"/>");
        }
        xml.append("</sheets></workbook>");
        return xml.toString();
    }

    private static String buildWorkbookRelsXml(int sheetCount, boolean multiline) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
                .append("<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for (int i = 1; i <= sheetCount; i++) {
            xml.append("<Relationship Id=\"rId")
                    .append(i)
                    .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
                    .append(i)
                    .append(".xml\"/>");
        }
        if (multiline) {
            xml.append("<Relationship Id=\"rId").append(sheetCount + 1)
                    .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>");
        }
        xml.append("</Relationships>");
        return xml.toString();
    }

    private static String buildMultilineStylesXml() {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                  <fonts count="1"><font><sz val="11"/><name val="Calibri"/></font></fonts>
                  <fills count="2"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill></fills>
                  <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
                  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
                  <cellXfs count="2">
                    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
                    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0" applyAlignment="1">
                      <alignment vertical="top" wrapText="1"/>
                    </xf>
                  </cellXfs>
                  <cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles>
                </styleSheet>
                """;
    }

    private static String buildWorksheetXml(SheetData sheet) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
                .append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        if (sheet.getFrozenRows() > 0) {
            String firstScrollableCell = "A" + (sheet.getFrozenRows() + 1);
            xml.append("<sheetViews><sheetView workbookViewId=\"0\"><pane ySplit=\"")
                    .append(sheet.getFrozenRows())
                    .append("\" topLeftCell=\"").append(firstScrollableCell)
                    .append("\" activePane=\"bottomLeft\" state=\"frozen\"/>")
                    .append("<selection pane=\"bottomLeft\" activeCell=\"").append(firstScrollableCell)
                    .append("\" sqref=\"").append(firstScrollableCell)
                    .append("\"/></sheetView></sheetViews>");
        }
        List<Integer> columnWidths = calculateColumnWidths(sheet);
        appendColumns(xml, columnWidths);
        xml.append("<sheetData>");
        boolean hasTitle = StringUtils.isNotBlank(sheet.getTitle());
        int headerRow = hasTitle ? 2 : 1;
        if (hasTitle) {
            appendRow(xml, 1, List.of(sheet.getTitle()), List.of());
        }
        appendRow(xml, headerRow, sheet.getHeaders(), List.of());
        List<List<String>> rows = sheet.getRows();
        List<Integer> multilineColumnWidths = sheet.multilineCells ? columnWidths : List.of();
        for (int i = 0; i < rows.size(); i++) {
            appendRow(xml, i + headerRow + 1, rows.get(i), multilineColumnWidths);
        }
        xml.append("</sheetData>");
        if (hasTitle && sheet.getHeaders().size() > 1) {
            xml.append("<mergeCells count=\"1\"><mergeCell ref=\"A1:")
                    .append(columnName(sheet.getHeaders().size())).append("1\"/></mergeCells>");
        }
        xml.append("</worksheet>");
        return xml.toString();
    }

    /**
     * 根据 sheet 表头和内容写入列宽配置。
     *
     * @param xml          worksheet XML
     * @param columnWidths 每一列的宽度
     */
    private static void appendColumns(StringBuilder xml, List<Integer> columnWidths) {
        if (CollectionUtils.isEmpty(columnWidths)) {
            return;
        }

        xml.append("<cols>");
        for (int i = 0; i < columnWidths.size(); i++) {
            int columnIndex = i + 1;
            xml.append("<col min=\"")
                    .append(columnIndex)
                    .append("\" max=\"")
                    .append(columnIndex)
                    .append("\" width=\"")
                    .append(columnWidths.get(i))
                    .append("\" customWidth=\"1\" bestFit=\"1\"/>");
        }
        xml.append("</cols>");
    }

    /**
     * 计算每一列的展示宽度。
     *
     * @param sheet sheet 数据
     * @return 每一列的宽度
     */
    private static List<Integer> calculateColumnWidths(SheetData sheet) {
        int columnCount = sheet.getHeaders().size();
        for (List<String> row : sheet.getRows()) {
            columnCount = Math.max(columnCount, row.size());
        }
        if (columnCount == 0) {
            return Collections.emptyList();
        }

        List<Integer> columnWidths = new ArrayList<>();
        for (int i = 0; i < columnCount; i++) {
            int contentWidth = displayLength(getCellValue(sheet.getHeaders(), i));
            for (List<String> row : sheet.getRows()) {
                contentWidth = Math.max(contentWidth, displayLength(getCellValue(row, i)));
            }
            columnWidths.add(normalizeColumnWidth(contentWidth));
        }
        return columnWidths;
    }

    private static String getCellValue(List<String> row, int index) {
        if (row == null || row.size() <= index) {
            return "";
        }
        return StringUtils.defaultString(row.get(index));
    }

    private static int normalizeColumnWidth(int contentWidth) {
        return Math.min(MAX_COLUMN_WIDTH, Math.max(MIN_COLUMN_WIDTH, contentWidth + COLUMN_WIDTH_PADDING));
    }

    private static int displayLength(String value) {
        if (StringUtils.isBlank(value)) {
            return 0;
        }

        int maxLineLength = 0;
        int currentLineLength = 0;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '\r') {
                continue;
            }
            if (ch == '\n') {
                maxLineLength = Math.max(maxLineLength, currentLineLength);
                currentLineLength = 0;
                continue;
            }
            currentLineLength += ch > 0x7F ? 2 : 1;
        }
        return Math.max(maxLineLength, currentLineLength);
    }

    private static void appendRow(StringBuilder xml, int rowIndex, List<String> row,
                                  List<Integer> multilineColumnWidths) {
        xml.append("<row r=\"").append(rowIndex).append('"');
        int rowLines = 1;
        for (int i = 0; i < multilineColumnWidths.size() && i < row.size(); i++) {
            String value = getCellValue(row, i);
            if (value.indexOf('\n') >= 0) {
                int width = multilineColumnWidths.get(i) - COLUMN_WIDTH_PADDING;
                int lines = 0;
                for (String line : value.split("\n", -1)) {
                    lines += Math.max(1, (displayLength(line) + width - 1) / width);
                }
                rowLines = Math.max(rowLines, lines);
            }
        }
        if (rowLines > 1) {
            xml.append(" ht=\"").append(Math.min(409, rowLines * 15)).append("\" customHeight=\"1\"");
        }
        xml.append('>');
        for (int columnIndex = 0; columnIndex < row.size(); columnIndex++) {
            String cellReference = columnName(columnIndex + 1) + rowIndex;
            String value = row.get(columnIndex);
            boolean wrap = !multilineColumnWidths.isEmpty() && StringUtils.contains(value, '\n');
            xml.append("<c r=\"").append(cellReference).append('"');
            if (wrap) {
                xml.append(" s=\"1\"");
            }
            xml.append(" t=\"inlineStr\"><is><t")
                    .append(wrap ? " xml:space=\"preserve\">" : ">")
                    .append(escapeXmlText(value))
                    .append("</t></is></c>");
        }
        xml.append("</row>");
    }

    private static String columnName(int columnIndex) {
        StringBuilder columnName = new StringBuilder();
        int currentIndex = columnIndex;
        while (currentIndex > 0) {
            currentIndex--;
            columnName.insert(0, (char) ('A' + currentIndex % 26));
            currentIndex /= 26;
        }
        return columnName.toString();
    }

    private static String escapeXmlText(String value) {
        return escapeXml(value);
    }

    private static String escapeXmlAttribute(String value) {
        return escapeXml(value);
    }

    private static String escapeXml(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '&':
                    result.append("&amp;");
                    break;
                case '<':
                    result.append("&lt;");
                    break;
                case '>':
                    result.append("&gt;");
                    break;
                case '"':
                    result.append("&quot;");
                    break;
                case '\'':
                    result.append("&apos;");
                    break;
                default:
                    if (isValidXmlChar(ch)) {
                        result.append(ch);
                    }
                    break;
            }
        }
        return result.toString();
    }

    private static boolean isValidXmlChar(char ch) {
        return ch == 0x9 || ch == 0xA || ch == 0xD || ch >= 0x20;
    }

    private static final class ExportColumn {
        private final int targetIndex;
        private final Field field;
        private final String indicatorCode;
        private final String header;

        private ExportColumn(int targetIndex, Field field, String indicatorCode) {
            this.targetIndex = targetIndex;
            this.field = field;
            this.indicatorCode = indicatorCode;
            this.header = resolveHeader(field);
        }

        private int getTargetIndex() {
            return targetIndex;
        }

        private Field getField() {
            return field;
        }

        private String getIndicatorCode() {
            return indicatorCode;
        }

        private String getHeader() {
            return header;
        }

        private static String resolveHeader(Field field) {
            Schema schema = field.getAnnotation(Schema.class);
            return schema == null || StringUtils.isBlank(schema.description())
                    ? field.getName()
                    : schema.description();
        }
    }

    public static final class SheetData {
        private final String sheetName;
        private final List<String> headers;
        private final List<List<String>> rows;
        private final String title;
        private final int frozenRows;
        private final boolean multilineCells;

        public SheetData(String sheetName, List<String> headers, List<List<String>> rows) {
            this(sheetName, headers, rows, null, 0);
        }

        /** 可选合并标题、冻结行；原有三参数构造器的导出行为保持不变。 */
        public SheetData(String sheetName, List<String> headers, List<List<String>> rows,
                         String title, int frozenRows) {
            this(sheetName, headers, rows, title, frozenRows, false);
        }

        private SheetData(String sheetName, List<String> headers, List<List<String>> rows,
                          String title, int frozenRows, boolean multilineCells) {
            if (frozenRows < 0 || frozenRows >= 1048576) {
                throw new IllegalArgumentException("冻结行数超出Excel范围");
            }
            this.sheetName = sheetName;
            this.headers = headers == null ? List.of() : new ArrayList<>(headers);
            this.rows = rows == null ? List.of() : new ArrayList<>(rows);
            this.title = title;
            this.frozenRows = frozenRows;
            this.multilineCells = multilineCells;
        }

        public SheetData withMultilineCells() {
            return new SheetData(sheetName, headers, rows, title, frozenRows, true);
        }

        public String getSheetName() {
            return sheetName;
        }

        public List<String> getHeaders() {
            return headers;
        }

        public List<List<String>> getRows() {
            return rows;
        }

        public String getTitle() {
            return title;
        }

        public int getFrozenRows() {
            return frozenRows;
        }
    }

    public static final class ObjectRow {
        private final List<Object> values;
        private final String detailNo;

        private ObjectRow(List<Object> values, String detailNo) {
            this.values = values == null ? List.of() : values;
            this.detailNo = detailNo;
        }

        public List<Object> getValues() {
            return values;
        }

        public String getDetailNo() {
            return detailNo;
        }
    }

    public static final class DownloadFile {
        private final String fileName;
        private final byte[] content;

        public DownloadFile(String fileName, byte[] content) {
            this.fileName = fileName;
            this.content = content;
        }

        public String getFileName() {
            return fileName;
        }

        public byte[] getContent() {
            return content;
        }
    }
}
