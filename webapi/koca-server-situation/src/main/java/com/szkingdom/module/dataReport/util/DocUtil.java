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
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 将指标填报数据和 DTO 注解转换为 Excel 工作表，并生成 XLSX、ZIP 下载文件及 HTTP 响应。
 */
public final class DocUtil {

    private static final String EXCEL_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private static final String ZIP_CONTENT_TYPE = "application/zip";

    private static final int MAX_SHEET_NAME_LENGTH = 31;

    private static final int MIN_COLUMN_WIDTH = 10;

    private static final int MAX_COLUMN_WIDTH = 50;

    private static final int COLUMN_WIDTH_PADDING = 2;

    /** 此工具类仅提供静态方法。 */
    private DocUtil() {
    }

    /**
     * 将 XLSX 下载文件封装为 Spring 文件响应。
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

    /**
     * 按文件类型构建附件下载响应，并以 UTF-8 编码响应头中的文件名。
     *
     * @param downloadFile 下载文件及内容
     * @param contentType 响应的媒体类型
     * @return 包含附件响应头和文件内容的 HTTP 响应
     */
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
     * @throws BizException 写入 ZIP 失败时抛出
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
     * @param detailSheet          是否为列表明细 sheet，是则在行首添加“序号”和“明细编号”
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
     * @throws BizException 写入 XLSX 失败时抛出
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

    /**
     * 按 DTO 顺序解析指标列及其备注列。输出列缺少主标识指标时，将找到的主标识列补到最前面。
     *
     * @param targetTypes DTO 类型列表，顺序与对象行中的值一致
     * @param indicatorCodeMatcher 指标代码筛选器，{@code null} 表示保留所有指标列
     * @param primaryIndicatorCode 可选的主标识指标代码
     * @return 按输出顺序排列的导出列
     */
    private static List<ExportColumn> resolveExportColumns(
            List<Class<?>> targetTypes,
            Predicate<String> indicatorCodeMatcher,
            String primaryIndicatorCode
    ) {
        List<ExportColumn> columns = new ArrayList<>();
        for (int targetIndex = 0; targetIndex < targetTypes.size(); targetIndex++) {
            Field previousIndicatorField = null;
            String remarkFieldName = null;
            for (Field field : targetTypes.get(targetIndex).getDeclaredFields()) {
                IndicatorCode indicatorCode = field.getAnnotation(IndicatorCode.class);
                if (indicatorCode != null) {
                    boolean included = indicatorCodeMatcher == null
                            || indicatorCodeMatcher.test(indicatorCode.value());
                    if (included) {
                        columns.add(new ExportColumn(targetIndex, field, indicatorCode.value()));
                    }
                    previousIndicatorField = field;
                    remarkFieldName = included ? IndicatorRemark.fieldName(field.getName(), indicatorCode) : null;
                    continue;
                }

                if (field.getName().equals(remarkFieldName)) {
                    columns.add(new ExportColumn(targetIndex, field, null, previousIndicatorField));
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

    /**
     * 在 DTO 声明的字段中查找指定指标编码的第一列。
     *
     * @param targetTypes DTO 类型列表
     * @param indicatorCode 待查找的指标编码
     * @return 匹配的导出列，找不到时返回 {@code null}
     */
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

    /**
     * 从对象行中读取并格式化字段，备注列按关联指标的取值规则输出。
     *
     * @param objectRow 待读取的 DTO 对象行
     * @param column 列定义，包含 DTO 的位置和字段
     * @return 单元格文本，缺少对应对象或备注不适用时返回空字符串
     * @throws BizException 反射读取字段失败时抛出
     */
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
            String value = formatCellValue(field.get(target));
            Field sourceField = column.remarkSourceField;
            if (sourceField == null) {
                return value;
            }
            sourceField.setAccessible(true);
            String remark = IndicatorRemark.resolve(
                    sourceField.getAnnotation(IndicatorCode.class), sourceField.get(target), value);
            return StringUtils.defaultString(remark);
        } catch (IllegalAccessException e) {
            throw new BizException("200001", "读取导出字段失败：" + column.getField().getName());
        }
    }

    /**
     * 将字段值转换为单元格文本，集合中的非空白项使用顿号连接，分级字典保留层级名称。
     *
     * @param value 待格式化的字段值
     * @return 单元格文本，字段值为 {@code null} 时返回空字符串
     */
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

    /**
     * 将分级字典的父级名称和当前项名称用反斜杠连接，缺少其中一级时使用已有名称。
     *
     * @param dictionaryLevel 分级字典选项
     * @return 格式化后的层级名称，选项为空时返回空字符串
     */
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

    /**
     * 复制工作表数据并规范名称，没有工作表时创建空白的 {@code Sheet1}。
     *
     * @param sourceSheets 原始工作表列表
     * @return 按原顺序排列的工作表列表
     */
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

    /**
     * 为重复出现的规范化名称添加序号后缀，并为后缀预留长度。
     *
     * @param sheetName 原始工作表名称
     * @param nameCountMap 按规范化名称累计出现次数的映射
     * @return 含必要序号后缀的工作表名称
     */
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

    /**
     * 替换 Excel 不允许的工作表名称字符，并按最大长度截断。
     *
     * @param sheetName 原始工作表名称
     * @return 规范化名称，原名称为空白时使用 {@code Sheet}
     */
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

    /**
     * 以 UTF-8 编码向 ZIP 写入一项文本内容。
     *
     * @param zipOutputStream ZIP 输出流
     * @param entryName ZIP 条目名称
     * @param content 文本内容
     * @throws IOException 创建、写入或关闭条目失败时抛出
     */
    private static void putEntry(ZipOutputStream zipOutputStream, String entryName, String content)
            throws IOException {
        zipOutputStream.putNextEntry(new ZipEntry(entryName));
        zipOutputStream.write(content.getBytes(StandardCharsets.UTF_8));
        zipOutputStream.closeEntry();
    }

    /**
     * 向 ZIP 写入一项二进制内容，内容为 {@code null} 时写入空条目。
     *
     * @param zipOutputStream ZIP 输出流
     * @param entryName ZIP 条目名称
     * @param content 文件字节
     * @throws IOException 创建、写入或关闭条目失败时抛出
     */
    private static void putEntry(ZipOutputStream zipOutputStream, String entryName, byte[] content)
            throws IOException {
        zipOutputStream.putNextEntry(new ZipEntry(entryName));
        zipOutputStream.write(content == null ? new byte[0] : content);
        zipOutputStream.closeEntry();
    }

    /**
     * 生成 XLSX 包的内容类型声明，包含工作簿、工作表和按需生成的样式文件。
     *
     * @param sheetCount 工作表数量
     * @param multiline 是否包含换行样式
     * @return {@code [Content_Types].xml} 的内容
     */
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

    /** 生成 XLSX 包的根关系 XML，使 Excel 能定位工作簿文件。 */
    private static String buildRootRelsXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>";
    }

    /**
     * 生成工作簿 XML，按顺序登记各工作表的名称和关系 ID。
     *
     * @param sheets 工作表列表
     * @return 工作簿 XML 内容
     */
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

    /**
     * 生成工作簿关系 XML，将关系 ID 指向工作表文件和可选的样式文件。
     *
     * @param sheetCount 工作表数量
     * @param multiline 是否包含换行样式
     * @return 工作簿关系 XML 内容
     */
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

    /** 生成包含默认样式和顶端对齐、自动换行样式的 XML。 */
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

    /**
     * 生成单张工作表的 XML，按配置写入冻结行、列宽、可选合并标题、表头和数据行。
     *
     * @param sheet 工作表数据及布局参数
     * @return 工作表 XML 内容
     */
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
     * 将已计算的列宽逐列写入工作表 XML。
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

    /**
     * 按从零开始的列索引读取文本，行或单元格缺失时返回空字符串。
     *
     * @param row 单行数据
     * @param index 从零开始的列索引
     * @return 单元格文本，缺失或为 {@code null} 时返回空字符串
     */
    private static String getCellValue(List<String> row, int index) {
        if (row == null || row.size() <= index) {
            return "";
        }
        return StringUtils.defaultString(row.get(index));
    }

    /**
     * 为内容宽度留出边距，再将列宽限制在允许的范围内。
     *
     * @param contentWidth 按文本估算的内容宽度
     * @return 实际写入导出文件的列宽
     */
    private static int normalizeColumnWidth(int contentWidth) {
        return Math.min(MAX_COLUMN_WIDTH, Math.max(MIN_COLUMN_WIDTH, contentWidth + COLUMN_WIDTH_PADDING));
    }

    /**
     * 估算文本最宽一行的显示宽度，忽略回车，按换行拆行，非 ASCII 字符按两个宽度单位计算。
     *
     * @param value 待测量的单元格文本
     * @return 最宽一行的估算宽度，文本为空白时返回零
     */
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

    /**
     * 将一行写为内联字符串单元格，并在启用多行模式时为带换行符的单元格设置样式和估算行高。
     *
     * @param xml 工作表 XML 的构建器
     * @param rowIndex 从一开始的行号
     * @param row 待写入的单元格文本
     * @param multilineColumnWidths 用于估算换行和行高的列宽，空列表表示禁用多行模式
     */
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

    /**
     * 将从一开始的列号转换为 Excel 列名。
     *
     * @param columnIndex 列号
     * @return 列名，例如 1 对应 {@code A}，27 对应 {@code AA}
     */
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

    /** 将单元格文本转义为可写入 XML 元素的内容。 */
    private static String escapeXmlText(String value) {
        return escapeXml(value);
    }

    /** 将工作表名称转义为可写入 XML 属性的内容。 */
    private static String escapeXmlAttribute(String value) {
        return escapeXml(value);
    }

    /**
     * 转义 XML 的五个保留字符，并去除除制表符、换行和回车之外的低位控制字符。
     *
     * @param value 原始文本
     * @return 转义后的文本，输入为 {@code null} 时返回空字符串
     */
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

    /**
     * 判断字符是否通过 XML 写入前的低位控制字符过滤。
     *
     * @param ch 待检查的字符
     * @return 字符为制表符、换行、回车或其值至少为 {@code 0x20} 时返回 {@code true}
     */
    private static boolean isValidXmlChar(char ch) {
        return ch == 0x9 || ch == 0xA || ch == 0xD || ch >= 0x20;
    }

    /**
     * 描述导出列对应的 DTO 位置、字段、表头以及可选的备注来源字段。
     */
    private static final class ExportColumn {
        private final int targetIndex;
        private final Field field;
        private final String indicatorCode;
        private final Field remarkSourceField;
        private final String header;

        /**
         * 创建直接读取指标字段的列。
         *
         * @param targetIndex DTO 在对象行中的位置，从零开始
         * @param field 要读取的 DTO 字段
         * @param indicatorCode 字段的指标代码
         */
        private ExportColumn(int targetIndex, Field field, String indicatorCode) {
            this(targetIndex, field, indicatorCode, null);
        }

        /**
         * 创建导出列并解析表头，备注列可关联用于判断备注是否适用的指标字段。
         *
         * @param targetIndex DTO 在对象行中的位置，从零开始
         * @param field 要读取的 DTO 字段
         * @param indicatorCode 指标代码，备注列可为空
         * @param remarkSourceField 备注所关联的指标字段，直接读取指标时可为空
         */
        private ExportColumn(int targetIndex, Field field, String indicatorCode, Field remarkSourceField) {
            this.targetIndex = targetIndex;
            this.field = field;
            this.indicatorCode = indicatorCode;
            this.remarkSourceField = remarkSourceField;
            this.header = resolveHeader(field);
        }

        /** 返回 DTO 在对象行中从零开始的位置。 */
        private int getTargetIndex() {
            return targetIndex;
        }

        /** 返回导出时读取的 DTO 字段。 */
        private Field getField() {
            return field;
        }

        /** 返回指标代码，备注列可返回 {@code null}。 */
        private String getIndicatorCode() {
            return indicatorCode;
        }

        /** 返回写入工作表的表头文本。 */
        private String getHeader() {
            return header;
        }

        /**
         * 优先使用 {@link Schema} 注解中的描述作为表头。
         *
         * @param field 导出字段
         * @return 注解描述，缺少注解或描述为空白时返回 Java 字段名
         */
        private static String resolveHeader(Field field) {
            Schema schema = field.getAnnotation(Schema.class);
            return schema == null || StringUtils.isBlank(schema.description())
                    ? field.getName()
                    : schema.description();
        }
    }

    /**
     * 保存单张工作表的名称、表头、数据行和可选布局参数。
     */
    public static final class SheetData {
        private final String sheetName;
        private final List<String> headers;
        private final List<List<String>> rows;
        private final String title;
        private final int frozenRows;
        private final boolean multilineCells;

        /**
         * 创建仅包含表头和数据的工作表。
         *
         * @param sheetName 工作表名称
         * @param headers 表头列列表
         * @param rows 数据行列表，每行由单元格文本组成
         */
        public SheetData(String sheetName, List<String> headers, List<List<String>> rows) {
            this(sheetName, headers, rows, null, 0);
        }

        /**
         * 创建可带顶部标题和冻结行的工作表，数据单元格默认采用常规样式。
         *
         * @param sheetName 工作表名称
         * @param headers 表头列列表
         * @param rows 数据行列表
         * @param title 顶部标题，为空白时直接从首行写入表头
         * @param frozenRows 从顶部冻结的行数，零表示不冻结
         * @throws IllegalArgumentException 冻结行数超出 Excel 允许范围时抛出
         */
        public SheetData(String sheetName, List<String> headers, List<List<String>> rows,
                         String title, int frozenRows) {
            this(sheetName, headers, rows, title, frozenRows, false);
        }

        /**
         * 创建带完整布局参数的工作表，并复制表头和外层数据行列表。
         *
         * @param sheetName 工作表名称
         * @param headers 表头列列表，为 {@code null} 时使用空列表
         * @param rows 数据行列表，为 {@code null} 时使用空列表
         * @param title 顶部标题
         * @param frozenRows 从顶部冻结的行数
         * @param multilineCells 是否对带换行符的数据单元格使用换行样式
         * @throws IllegalArgumentException 冻结行数小于零或达到 Excel 的工作表行数上限时抛出
         */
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

        /**
         * 为含换行符的数据单元格启用换行样式和行高计算。
         *
         * @return 启用多行模式的新工作表对象
         */
        public SheetData withMultilineCells() {
            return new SheetData(sheetName, headers, rows, title, frozenRows, true);
        }

        /**
         * @return 工作表的原始名称，写入 XLSX 时会规范化
         */
        public String getSheetName() {
            return sheetName;
        }

        /**
         * @return 按列顺序排列的表头文本列表
         */
        public List<String> getHeaders() {
            return headers;
        }

        /**
         * @return 数据行列表，每行的字符串按单元格顺序排列
         */
        public List<List<String>> getRows() {
            return rows;
        }

        /**
         * @return 工作表顶部的可选标题，未设置时可能为 {@code null}
         */
        public String getTitle() {
            return title;
        }

        /**
         * @return 从工作表顶部冻结的行数，零表示不冻结
         */
        public int getFrozenRows() {
            return frozenRows;
        }
    }

    /**
     * 表示一行导出数据，支持从多个 DTO 读取字段，并携带可选的明细编号。
     */
    public static final class ObjectRow {
        private final List<Object> values;
        private final String detailNo;

        /**
         * 组装导出行中的 DTO 值和明细编号。
         *
         * @param values DTO 对象列表，顺序与导出配置中的 DTO 类型一致
         * @param detailNo 可选的明细编号
         */
        private ObjectRow(List<Object> values, String detailNo) {
            this.values = values == null ? List.of() : values;
            this.detailNo = detailNo;
        }

        /**
         * @return 按导出配置顺序排列的 DTO 对象列表
         */
        public List<Object> getValues() {
            return values;
        }

        /**
         * @return 明细编号，未设置时可能为 {@code null}
         */
        public String getDetailNo() {
            return detailNo;
        }
    }

    /**
     * 保存生成的下载文件名和二进制内容，可用于 HTTP 下载或打包为 ZIP 条目。
     */
    public static final class DownloadFile {
        private final String fileName;
        private final byte[] content;

        /**
         * 封装待下载的文件名和内容。
         *
         * @param fileName 文件名
         * @param content 文件字节数组
         */
        public DownloadFile(String fileName, byte[] content) {
            this.fileName = fileName;
            this.content = content;
        }

        /**
         * @return 用于响应头或 ZIP 条目的原始文件名
         */
        public String getFileName() {
            return fileName;
        }

        /**
         * @return 构造时传入的文件字节数组
         */
        public byte[] getContent() {
            return content;
        }
    }
}
