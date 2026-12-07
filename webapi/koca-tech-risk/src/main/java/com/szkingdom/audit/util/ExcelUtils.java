package com.szkingdom.audit.util;


import com.szkingdom.audit.util.rectificationParse.ExcelMergeCell;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.utils.DateUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.CollectionUtils;

import java.io.*;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URLEncoder;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.szkingdom.audit.util.FileUtils.toWrite;

@Slf4j
public class ExcelUtils {

    public static String getFormattedCellValue(Row row, int colNum, DataFormatter formatter) {
        Cell cell = row.getCell(colNum);
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    public static Integer parseInteger(String value, Integer defaultValue) {
        if (StringUtils.isBlank(value)) {
            return defaultValue;
        }
        try {
            return Double.valueOf(value).intValue();
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static void main(String[] args) {
        String filePath = "path/to/your/excel/file.xlsx";

        Map<String, List<Map<String, Object>>> result = readExcel(filePath);
        System.out.println(result);
    }

    /**
     * 从文件路径读取复杂对象（支持 list.xxx.field / obj.field / field 三种属性映射）。
     * 第1行为表头（中文描述），第2行为属性路径，第3行起为数据。
     * list 属性（list.auditWork.xxx）会自动处理合并单元格，将多行归并到同一主对象的 List 中。
     *
     * @param filePath 文件路径
     * @param classMap sheet名称 -> 主对象Class
     * @param <?>      主对象泛型
     * @return sheet名称 -> 主对象列表
     */
    public static Map<String, List<?>> readComplexExcel(String filePath, Map<String, Class<?>> classMap) {
        return readComplexExcel(new File(filePath), classMap);
    }

    /**
     * 从 File 读取复杂对象。
     */
    @SuppressWarnings("unchecked")
    public static Map<String, List<?>> readComplexExcel(File file, Map<String, Class<?>> classMap) {
        Map<String, List<?>> result = new LinkedHashMap<>();
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {

            for (int si = 0; si < workbook.getNumberOfSheets(); si++) {
                Sheet sheet = workbook.getSheetAt(si);
                String sheetName = sheet.getSheetName();
                Class clazz = classMap.get(sheetName);
                if (clazz == null) {
                    continue;
                }
                // 第2行（index=1）是属性路径行
                Row propRow = sheet.getRow(1);
                if (propRow == null) {
                    continue;
                }
                List<String> propPaths = getHander(propRow);
                if (propPaths.isEmpty()) {
                    continue;
                }

                // 解析列元数据
                List<ColumnMeta> columns = parseColumnMeta(propPaths);

                // 找出哪些列属于 list（用于判断合并单元格的「主行」）
                Set<Integer> listColIndexes = new HashSet<>();
                for (int ci = 0; ci < columns.size(); ci++) {
                    if (columns.get(ci).isList) {
                        listColIndexes.add(ci);
                    }
                }

                // 预先构建合并单元格映射：(行,列) -> 合并区域首行的单元格值
                Map<String, Object> mergedCellCache = buildMergedCellCache(sheet, workbook);

                List<Object> sheetResult = new ArrayList<>();
                int lastRow = sheet.getLastRowNum();

                // 逐行读取，遇到「非list列」有值的行视为新主对象
                Object currentObj = null;
                int dataStartRow = 2; // 第3行起（index=2）

                for (int ri = dataStartRow; ri <= lastRow; ri++) {
                    Row row = sheet.getRow(ri);
                    if (row == null) {
                        continue;
                    }

                    // 读取本行所有列的有效值（考虑合并单元格）
                    Map<Integer, Object> rowValues = readRowWithMerge(sheet, row, columns.size(), mergedCellCache);
                    Object cellValue = getCellValue(row.getCell(0));
                    // 如果cellValue是空的 就isNewMainRow = true
                    boolean isNewMainRow = cellValue != null && cellValue.toString().trim().length() > 0;
                    // 判断是否是新主对象行：非list列有值就代表新主对象
                    //  boolean isNewMainRow = isNewMainRow(row);

                    if (isNewMainRow) {
                        // 保存上一个主对象
                        if (currentObj != null) {
                            sheetResult.add(currentObj);
                        }
                        currentObj = newInstance(clazz);
                    }

                    if (currentObj == null) {
                        continue;
                    }

                    // 填充简单属性和1对1嵌套对象（仅在新主对象行填充，避免合并行重复写）
                    if (isNewMainRow) {
                        for (int ci = 0; ci < columns.size(); ci++) {
                            ColumnMeta meta = columns.get(ci);
                            if (!meta.isList) {
                                Object cellVal = rowValues.get(ci);
                                if (cellVal != null && !isBlankValue(cellVal)) {
                                    setNestedValue(currentObj, meta, cellVal);
                                }
                            }
                        }
                    }

                    // 填充 list 属性（每行都追加一个子对象）
                    // 按 listTypeName 分组，同一行内同一个 listTypeName 的属性组成一个子对象
                    Map<String, Map<String, Object>> listRowData = new LinkedHashMap<>();
                    for (int ci = 0; ci < columns.size(); ci++) {
                        ColumnMeta meta = columns.get(ci);
                        if (meta.isList) {
                            Object cellVal = rowValues.get(ci);
                            if (cellVal != null && !isBlankValue(cellVal)) {
                                listRowData.computeIfAbsent(meta.listTypeName, k -> new LinkedHashMap<>())
                                        .put(meta.fieldName, cellVal);
                            }
                        }
                    }

                    // 将 listRowData 追加到 currentObj 的对应 List 字段
                    for (Map.Entry<String, Map<String, Object>> entry : listRowData.entrySet()) {
                        String listTypeName = entry.getKey();
                        Map<String, Object> fieldValues = entry.getValue();
                        if (!fieldValues.isEmpty()) {
                            appendToList(currentObj, listTypeName, fieldValues);
                        }
                    }
                }

                // 保存最后一个主对象
                if (currentObj != null) {
                    sheetResult.add(currentObj);
                }

                result.put(sheetName, sheetResult);
            }
        } catch (IOException e) {
            log.error("读取复杂Excel失败", e);
        }
        return result;
    }

    // ====================== 复杂对象导出（支持 List 展开多行，合并非List列的单元格） ======================

    /**
     * 导出复杂对象到 Excel（基于模板文件，第2行为属性路径）。
     * List 属性会展开为多行，非List列（简单属性和1对1嵌套）自动合并同属一个主对象的行。
     *
     * @param data         sheet名称 -> 主对象列表
     * @param templateName 模板文件名（classpath:template/ 下）
     * @return 生成的临时文件时间戳key（与原 exportExcel 保持一致）
     */
    public static String exportComplexExcel(Map<String, List<?>> data, String templateName) {
        String filePath = "template/" + templateName;
        ClassPathResource resource = new ClassPathResource(filePath);
        long currentTimeMillis = System.currentTimeMillis();
        String outFilePath = FileUtils.getTempPath(currentTimeMillis, ".xlsx", null);
        File outFile = new File(outFilePath);
        FileUtils.handleFilePath(outFilePath);

        try (InputStream fis = resource.getInputStream();
             OutputStream out = new FileOutputStream(outFile)) {
            Workbook workbook = new XSSFWorkbook(fis);

            for (int si = 0; si < workbook.getNumberOfSheets(); si++) {
                Sheet sheet = workbook.getSheetAt(si);
                String sheetName = sheet.getSheetName();
                List<?> objects = data.get(sheetName);
                if (objects == null || objects.isEmpty()) {
                    continue;
                }

                Row propRow = sheet.getRow(1);
                if (propRow == null) {
                    continue;
                }
                List<String> propPaths = getHander(propRow);
                if (propPaths.isEmpty()) {
                    continue;
                }
                List<ColumnMeta> columns = parseColumnMeta(propPaths);

                // 获取模板第3行的样式（用于新创建的行）
                CellStyle[] templateStyles = getTemplateStyles(sheet, columns.size());

                int writeRowIndex = 2; // 从第3行（index=2）开始写

                for (Object obj : objects) {
                    // 提取所有 list 字段数据，计算需要展开的最大行数
                    Map<String, List<Map<String, Object>>> listDataMap = extractListData(obj, columns);
                    int expandRows = calcExpandRows(listDataMap);
                    if (expandRows == 0) {
                        expandRows = 1; // 没有 list 数据时，至少写1行
                    }

                    // 记录本主对象的起始行（用于合并单元格）
                    int objStartRow = writeRowIndex;

                    for (int ri = 0; ri < expandRows; ri++) {
                        Row thisRow = createRowIfNotExist(sheet, writeRowIndex);
                        // 应用模板样式
                        applyTemplateStyles(thisRow, templateStyles, columns.size());

                        for (int ci = 0; ci < columns.size(); ci++) {
                            ColumnMeta meta = columns.get(ci);
                            Cell cell = createCellIfNotExist(thisRow, ci);

                            if (!meta.isList) {
                                // 简单属性和1对1嵌套：只在第一行写值，后续行留空（后面统一合并）
                                if (ri == 0) {
                                    Object val = getNestedValue(obj, meta);
                                    setCellValue(cell, val, meta, obj.getClass());
                                }
                            } else {
                                // list 属性：按行索引取对应子对象的字段值
                                String listTypeName = meta.listTypeName;
                                List<Map<String, Object>> listRows = listDataMap.get(listTypeName);
                                if (listRows != null && ri < listRows.size()) {
                                    Object val = listRows.get(ri).get(meta.fieldName);
                                    setCellValue(cell, val, meta, null);
                                }
                            }
                        }
                        writeRowIndex++;
                    }

                    // 合并非list列（expandRows > 1 时才需要合并）
                    if (expandRows > 1) {
                        for (int ci = 0; ci < columns.size(); ci++) {
                            if (!columns.get(ci).isList) {
                                mergeRows(sheet, objStartRow, writeRowIndex - 1, ci);
                            }
                        }
                    }
                }
            }

            workbook.write(out);
        } catch (IOException e) {
            log.error("导出复杂Excel失败", e);
        }
        return String.valueOf(currentTimeMillis);
    }

    private static final Map<String, String> FIELD_MAPPING;

    static {
        FIELD_MAPPING = new HashMap<>();
        FIELD_MAPPING.put("整改问题来源", "getSourceName");
        FIELD_MAPPING.put("整改问题名称", "getIssueName");
        FIELD_MAPPING.put("整改问题基本情况", "getDescription");
        FIELD_MAPPING.put("问题重要性", "getImportance");
        FIELD_MAPPING.put("整改意见", "getIssueOpinion");
        FIELD_MAPPING.put("整改细项名称", "getItemName");
        FIELD_MAPPING.put("整改细项描述", "getDescription");
        FIELD_MAPPING.put("整改措施", "getMeasure");
        FIELD_MAPPING.put("完成时限", "getDeadlineTime");
        FIELD_MAPPING.put("涉及团队", "getRectifyTeamName");
        FIELD_MAPPING.put("整改负责人", "getResponsibleUserName");
        FIELD_MAPPING.put("措施状态", "getItemStatus");
        FIELD_MAPPING.put("整改落实情况", "getImplementStatus");
        FIELD_MAPPING.put("整改单位", "getRectifyOrgName");
    }


    public static String rectExportExcel(Map<String, List<?>> data, String templateName) {
        // 1 获取模板文件路径并读取文件资源
        String filePath = "template/" + templateName;
        ClassPathResource resource = new ClassPathResource(filePath);
        // 2 获取导出文件的绝对路径
        long currentTimeMillis = System.currentTimeMillis();
        String outFilePath = FileUtils.getTempPath(currentTimeMillis, ".xlsx", null);
        // 3 文件存储路径文件夹不存在则创建，并创建一个空文件
        FileUtils.handleFilePath(outFilePath);
        File outFile = new File(outFilePath);
        // 4 修改模板EXCEL
        try (InputStream fis = resource.getInputStream();
             OutputStream out = new FileOutputStream(outFile)) {
            Workbook workbook = new XSSFWorkbook(fis);
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                String sheetName = sheet.getSheetName();
                List<?> objects = data.get(sheetName);

                if (objects == null) {
                    continue;
                }
                Row headerRow = sheet.getRow(1);
                if (headerRow == null) {
                    continue;
                }

                List<String> headers = getHander(headerRow);
                int columnSize = headers.size();
                // 问题行数
                int rowSize = objects.size();
                Integer serialNumber = 0;
                Integer rowSizeTotal = 2;
                // 遍历问题
                for (Integer j = 1; j <= rowSize; ++j) {
                    ++serialNumber;

                    Object object = objects.get(j-1);
                    Class<?> aClass = object.getClass();
                    Method getIssueItems = aClass.getMethod("getIssueItems");
                    List<?> issueItems = (List<?>) getIssueItems.invoke(object);
                    int size = issueItems.size();
                    int k = 0;
                    do {
                        // 创建一行
                        Row thisRow = createRowIfNotExist(sheet, rowSizeTotal);
                        for (int l = 0; l < columnSize; ++l) {
                            Cell cell = createCellIfNotExist(thisRow, l);
                            String key = headers.get(l);
                            if ("序号".equals(key)) {
                                cell.setCellValue(j.toString());
                                continue;
                            }
                            String methodName = FIELD_MAPPING.get(key);
                            if (methodName == null) {
                                continue;
                            }
                            boolean isMainField = Arrays.asList(
                                    "getSourceName", "getIssueName",
                                    "getDescription", "getImportance",
                                    "getIssueOpinion"
                            ).contains(methodName);
                            Object value = null;
                            if (isMainField) {
                                // 主表字段
                                Method method = null;
                                method = aClass.getMethod(methodName);
                                value = method.invoke(object);
                            } else {
                                // 细项字段（嵌套List）
                                if (issueItems == null || issueItems.isEmpty()) {
                                    cell.setCellValue("");
                                    continue;
                                }
                                Object item = issueItems.get(k);
                                Method itemMethod = item.getClass().getMethod(methodName);
                                value = itemMethod.invoke(item);
                            }
                            if (value != null) {
                                if (value instanceof Date) {
                                    value = NewDateUtils.formatDate((Date) value, "yyyy-MM-dd HH:mm:ss");
                                } else if (value instanceof LocalDateTime) {
                                    value = ((LocalDateTime) value).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                                } else if (value instanceof LocalDate) {
                                    value = ((LocalDate) value).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                                } else if (value instanceof LocalTime) {
                                    value = ((LocalTime) value).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                                }
                                cell.setCellValue(value.toString());
                            }

                        }
                        ++k;
                        ++rowSizeTotal;
                    } while (k < size);

                    // 合并单元格
                    ExcelMergeCell.mergeSameRow(sheet, rowSizeTotal - k, rowSizeTotal-1, 0, 5);
                }

            }
            // 将修改后的Excel对象写入到输出文件out中
            workbook.write(out);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            throw new RuntimeException(e);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        return outFilePath;
    }

    public static String onSiteExportExcel(Map<String, List<?>> data) {
//        String filePath = "template/AuditItemOnSiteTemplate.xlsx";
        String filePath = "template/AuditTaskTemplate.xlsx";
        ClassPathResource resource = new ClassPathResource(filePath);
        long currentTimeMillis = System.currentTimeMillis();
        String outFilePath = FileUtils.getTempPath(currentTimeMillis, ".xlsx", null);
        FileUtils.handleFilePath(outFilePath);
        File outFile = new File(outFilePath);
        String[] fields = {"itemToc1Name", "itemName", "auditWorkContent", "auditConclusionName"};
//        String[] fields = {"sortNum", "itemToc1Name", "itemName", "auditWorkContent", "controlMeasure", "supervisorRequire", "auditConclusionName"};
        Integer[] ints = {0,2,4,8};
        try (InputStream fis = resource.getInputStream();
             Workbook workbook = new XSSFWorkbook(fis);
             OutputStream out = new FileOutputStream(outFile)) {
            for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
                Sheet sheet = workbook.getSheetAt(sheetIndex);
                List<?> objects = data.get(sheet.getSheetName());
                if (objects == null && workbook.getNumberOfSheets() == 1 && data.size() == 1) {
                    objects = data.values().iterator().next();
                }
                if (objects == null) {
                    continue;
                }
                for (int i = 0; i < objects.size(); i++) {
                    // Row row = createRowIfNotExist(sheet, i + 1);
                    Row row = createRowIfNotExist(sheet, i + 3);
                    Object object = objects.get(i);
                    for (int j = 0; j < fields.length; j++) {
                        Object value = getExportFieldValue(object, fields[j]);
                        Cell cell = createCellIfNotExist(row, ints[j]);
                        cell.setCellValue(value == null ? "" : value.toString());
                    }
                }
            }
            workbook.write(out);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return outFilePath;
    }
    private static Object getExportFieldValue(Object object, String fieldName) {
        if (object == null || StringUtils.isBlank(fieldName)) {
            return null;
        }
        String methodName = "get" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);
        try {
            Method method = object.getClass().getMethod(methodName);
            return method.invoke(object);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            return null;
        }
    }

    public static void downLoad(String outFilePath, String fileName, HttpServletResponse response) {

        response.reset();
        // 设置response
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*");
        response.setHeader(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Content-Disposition");
        // 设置文件名(中文会乱码)
        try {
            String fullName = fileName + ".xlsx";
            String encode = URLEncoder.encode(fullName, "UTF-8");
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=" + encode);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        response.setHeader(HttpHeaders.PRAGMA, "no-cache");
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-cache"); // 建议加上，更兼容
        try (FileInputStream in = new FileInputStream(outFilePath);
             OutputStream out = response.getOutputStream()) {
            toWrite(out, in);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    // ====================== 内部辅助方法 ======================

    /**
     * 列元数据：描述一列对应的属性路径解析结果
     */
    private static class ColumnMeta {
        /**
         * 原始属性路径，如 list.auditWork.workContent
         */
        String rawPath;
        /**
         * 是否是 list 列
         */
        boolean isList;
        /**
         * list 类型名称（如 auditWork），仅 isList=true 时有效
         */
        String listTypeName;
        /**
         * 最终字段名（如 workContent / content / id）
         */
        String fieldName;
        /**
         * 1对1嵌套对象名（如 auditIndex），仅非list且有嵌套时有效，否则为null
         */
        String nestedObjName;

        ColumnMeta(String rawPath) {
            this.rawPath = rawPath;
            parse();
        }

        private void parse() {
            if (rawPath == null || rawPath.isEmpty()) {
                fieldName = rawPath;
                return;
            }
            String[] parts = rawPath.split("\\.");
            if (parts.length == 1) {
                // 简单属性
                isList = false;
                fieldName = parts[0];
                nestedObjName = null;
            } else if ("list".equals(parts[0])) {
                // list.typeName.fieldName
                isList = true;
                listTypeName = parts[1];
                fieldName = parts.length >= 3 ? parts[2] : "";
                nestedObjName = null;
            } else {
                // nestedObj.fieldName（1对1嵌套）
                isList = false;
                nestedObjName = parts[0];
                fieldName = parts[1];
            }
        }
    }

    /**
     * 解析属性路径列表为 ColumnMeta 列表
     */
    private static List<ColumnMeta> parseColumnMeta(List<String> propPaths) {
        List<ColumnMeta> list = new ArrayList<>(propPaths.size());
        for (String path : propPaths) {
            list.add(new ColumnMeta(path));
        }
        return list;
    }

    /**
     * 构建合并单元格缓存：key="行,列"，value=合并区域左上角单元格的值
     */
    private static Map<String, Object> buildMergedCellCache(Sheet sheet, Workbook workbook) {
        Map<String, Object> cache = new HashMap<>();
        int numMergedRegions = sheet.getNumMergedRegions();
        for (int i = 0; i < numMergedRegions; i++) {
            CellRangeAddress region = sheet.getMergedRegion(i);
            // 获取左上角单元格的值
            Row firstRow = sheet.getRow(region.getFirstRow());
            if (firstRow == null) continue;
            Cell firstCell = firstRow.getCell(region.getFirstColumn());
            Object val = getCellValue(firstCell);
            // 将整个合并区域内所有(行,列)都映射到该值
            for (int r = region.getFirstRow(); r <= region.getLastRow(); r++) {
                for (int c = region.getFirstColumn(); c <= region.getLastColumn(); c++) {
                    cache.put(r + "," + c, val);
                }
            }
        }
        return cache;
    }

    /**
     * 读取一行数据，合并单元格区域内的空格用缓存值补全
     */
    private static Map<Integer, Object> readRowWithMerge(Sheet sheet, Row row, int colCount,
                                                         Map<String, Object> mergedCellCache) {
        Map<Integer, Object> values = new HashMap<>(colCount);
        for (int c = 0; c < colCount; c++) {
            String key = row.getRowNum() + "," + c;
            if (mergedCellCache.containsKey(key)) {
                values.put(c, mergedCellCache.get(key));
            } else {
                Cell cell = row.getCell(c);
                Object val = getCellValue(cell);
                values.put(c, val);
            }
        }
        return values;
    }

    /**
     * 获取单元格原始值
     */
    private static Object getCellValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                }
                return cell.getNumericCellValue();
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case BLANK:
                return null;
            default:
                return null;
        }
    }

    /**
     * 判断是否是新主对象行：有任意一列「非list列」有非空值则认为是新主对象行
     */
    private static boolean isNewMainRow(Map<Integer, Object> rowValues, Set<Integer> listColIndexes,
                                        List<ColumnMeta> columns) {
//        for (int ci = 0; ci < columns.size(); ci++) {
//            if (!listColIndexes.contains(ci)) {
//                Object val = rowValues.get(ci);
//                if (val != null && !isBlankValue(val)) {
//                    return true;
//                }
//            }
//        }
        //第一行必须是不能为空，因为是主对象行
        return rowValues.get(0) != null && !isBlankValue(rowValues.get(0));
    }

    /**
     * 判断值是否为空
     */
    private static boolean isBlankValue(Object val) {
        if (val == null) return true;
        if (val instanceof String) return StringUtils.isBlank((String) val);
        return false;
    }

    /**
     * 设置嵌套值到主对象（支持简单属性和1对1嵌套对象属性）
     */
    private static void setNestedValue(Object obj, ColumnMeta meta, Object cellVal) {
        try {
            if (meta.nestedObjName == null) {
                // 简单属性，直接通过setter设置
                setFieldValue(obj, meta.fieldName, cellVal);
            } else {
                // 1对1嵌套对象，先获取或创建嵌套对象，再设置字段
                Object nestedObj = getOrCreateNestedObj(obj, meta.nestedObjName);
                if (nestedObj != null) {
                    setFieldValue(nestedObj, meta.fieldName, cellVal);
                }
            }
        } catch (Exception e) {
            log.warn("设置属性失败 path={} val={} err={}", meta.rawPath, cellVal, e.getMessage());
        }
    }

    /**
     * 获取或创建1对1嵌套对象（通过getter/setter反射）
     */
    private static Object getOrCreateNestedObj(Object obj, String fieldName) throws Exception {
        String getterName = "get" + capitalize(fieldName);
        String setterPrefix = "set" + capitalize(fieldName);
        Method getter = findMethod(obj.getClass(), getterName);
        if (getter == null) return null;
        Object nestedObj = getter.invoke(obj);
        if (nestedObj == null) {
            Class<?> nestedClass = getter.getReturnType();
            nestedObj = nestedClass.newInstance();
            Method setter = findMethodByPrefix(obj.getClass(), setterPrefix);
            if (setter != null) {
                setter.invoke(obj, nestedObj);
            }
        }
        return nestedObj;
    }

    /**
     * 将一行 list 数据追加到主对象对应的 List 字段中
     *
     * @param obj          主对象
     * @param listTypeName List 字段名（如 auditWork）
     * @param fieldValues  该行的字段名->值映射
     */
    @SuppressWarnings("unchecked")
    private static void appendToList(Object obj, String listTypeName, Map<String, Object> fieldValues) {
        try {
            // 找到主对象中名为 listTypeName 的 List 字段（字段名可能是 auditWork 对应 List<AuditWork>）
            // 先尝试字段名精确匹配，再尝试 list + 首字母大写
            Field listField = findListField(obj.getClass(), listTypeName);
            if (listField == null) {
                log.warn("找不到list字段：{} in {}", listTypeName, obj.getClass().getSimpleName());
                return;
            }
            listField.setAccessible(true);
            List<Object> list = (List<Object>) listField.get(obj);
            if (list == null) {
                list = new ArrayList<>();
                listField.set(obj, list);
            }

            // 获取 List 的泛型类型
            Class<?> itemClass = getListGenericType(listField);
            if (itemClass == null) {
                log.warn("无法获取List泛型类型：{}", listTypeName);
                return;
            }

            // 创建子对象并设置字段值
            Object item = newInstance(itemClass);
            for (Map.Entry<String, Object> e : fieldValues.entrySet()) {
                setFieldValue(item, e.getKey(), e.getValue());
            }
            list.add(item);
        } catch (Exception e) {
            log.warn("追加list元素失败 listTypeName={} err={}", listTypeName, e.getMessage());
        }
    }

    /**
     * 在类及父类中查找名称匹配的 List 类型字段（支持字段名=listTypeName 或首字母小写）
     */
    private static Field findListField(Class<?> clazz, String listTypeName) {
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            for (Field f : current.getDeclaredFields()) {
                if (!List.class.isAssignableFrom(f.getType())) continue;
                String fn = f.getName();
                // 字段名和listTypeName相等，或者字段名去掉复数s/es后等于listTypeName
                if (fn.equalsIgnoreCase(listTypeName)
                        || fn.equalsIgnoreCase(listTypeName + "s")
                        || fn.equalsIgnoreCase(listTypeName + "es")
                        || fn.equalsIgnoreCase(listTypeName + "List")
                        || matchesListFieldName(fn, listTypeName)) {
                    return f;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    /**
     * 判断字段名是否与 listTypeName 匹配（忽略大小写，支持 camelCase）
     */
    private static boolean matchesListFieldName(String fieldName, String listTypeName) {
        return fieldName.toLowerCase().contains(listTypeName.toLowerCase());
    }

    /**
     * 获取 List 字段的泛型类型
     */
    private static Class<?> getListGenericType(Field field) {
        Type genericType = field.getGenericType();
        if (genericType instanceof ParameterizedType) {
            Type[] typeArgs = ((ParameterizedType) genericType).getActualTypeArguments();
            if (typeArgs.length > 0 && typeArgs[0] instanceof Class) {
                return (Class<?>) typeArgs[0];
            }
        }
        return null;
    }

    /**
     * 通用反射设置字段值（支持类型转换）
     */
    private static void setFieldValue(Object obj, String fieldName, Object rawVal) throws Exception {
        String setterName = "set" + capitalize(fieldName);
        Method setter = findMethodByPrefix(obj.getClass(), setterName);
        if (setter == null) {
            log.warn("找不到setter：{} in {}", setterName, obj.getClass().getSimpleName());
            return;
        }
        Class<?> paramType = setter.getParameterTypes()[0];
        Object val = rawVal;

        // id类型字段特殊处理（去小数点）
        if (fieldName.toLowerCase().endsWith("id") && paramType == String.class) {
            if (rawVal instanceof Double || rawVal instanceof Float
                    || rawVal instanceof Integer || rawVal instanceof Long
                    || rawVal instanceof BigDecimal || rawVal instanceof BigInteger) {
                val = String.valueOf(rawVal).split("\\.")[0];
            }
        }

        if (val != null && !paramType.isAssignableFrom(val.getClass())) {
            // 尝试获取 @ExcelDateFormat 注解
            ExcelDateFormat dateFormat = null;
            try {
                dateFormat = getExcelDateFormat(setter, obj.getClass(), fieldName);
            } catch (Exception ignored) {
            }
            val = convertValueType(val, paramType, dateFormat);
        }
        if (val != null) {
            setter.invoke(obj, val);
        }
    }

    /**
     * 通用反射获取嵌套值（用于导出）
     */
    private static Object getNestedValue(Object obj, ColumnMeta meta) {
        try {
            if (meta.nestedObjName == null) {
                // 简单属性
                Method getter = findMethod(obj.getClass(), "get" + capitalize(meta.fieldName));
                if (getter == null) return null;
                return getter.invoke(obj);
            } else {
                // 1对1嵌套
                Method getter = findMethod(obj.getClass(), "get" + capitalize(meta.nestedObjName));
                if (getter == null) return null;
                Object nestedObj = getter.invoke(obj);
                if (nestedObj == null) return null;
                Method fieldGetter = findMethod(nestedObj.getClass(), "get" + capitalize(meta.fieldName));
                if (fieldGetter == null) return null;
                return fieldGetter.invoke(nestedObj);
            }
        } catch (Exception e) {
            log.warn("获取嵌套值失败 path={} err={}", meta.rawPath, e.getMessage());
            return null;
        }
    }

    /**
     * 提取主对象中所有 list 字段数据：listTypeName -> 每个子对象的字段名->值列表
     */
    private static Map<String, List<Map<String, Object>>> extractListData(Object obj, List<ColumnMeta> columns) {
        Map<String, List<Map<String, Object>>> result = new LinkedHashMap<>();
        // 找出所有 list 类型名
        Set<String> listTypeNames = new LinkedHashSet<>();
        for (ColumnMeta meta : columns) {
            if (meta.isList) {
                listTypeNames.add(meta.listTypeName);
            }
        }
        for (String listTypeName : listTypeNames) {
            Field listField = findListField(obj.getClass(), listTypeName);
            if (listField == null) continue;
            listField.setAccessible(true);
            try {
                List<?> listVal = (List<?>) listField.get(obj);
                if (listVal == null || listVal.isEmpty()) continue;
                // 对于该 listTypeName，找出需要导出的字段
                List<String> fieldNames = new ArrayList<>();
                for (ColumnMeta meta : columns) {
                    if (meta.isList && listTypeName.equals(meta.listTypeName)) {
                        fieldNames.add(meta.fieldName);
                    }
                }
                List<Map<String, Object>> rowDataList = new ArrayList<>();
                for (Object item : listVal) {
                    Map<String, Object> rowData = new LinkedHashMap<>();
                    for (String fn : fieldNames) {
                        Method getter = findMethod(item.getClass(), "get" + capitalize(fn));
                        if (getter != null) {
                            Object val = getter.invoke(item);
                            rowData.put(fn, formatExportValue(val, getter, item.getClass(), fn));
                        }
                    }
                    rowDataList.add(rowData);
                }
                result.put(listTypeName, rowDataList);
            } catch (Exception e) {
                log.warn("提取list字段数据失败 listTypeName={} err={}", listTypeName, e.getMessage());
            }
        }
        return result;
    }

    /**
     * 计算需要展开的最大行数（取所有list中最长的）
     */
    private static int calcExpandRows(Map<String, List<Map<String, Object>>> listDataMap) {
        int max = 0;
        for (List<Map<String, Object>> rows : listDataMap.values()) {
            if (rows.size() > max) max = rows.size();
        }
        return max;
    }

    /**
     * 设置单元格值（支持日期格式化）
     */
    private static void setCellValue(Cell cell, Object val, ColumnMeta meta, Class<?> objClass) {
        if (val == null) return;
        String strVal;
        if (val instanceof Date || val instanceof Timestamp
                || val instanceof LocalDateTime || val instanceof LocalDate || val instanceof LocalTime) {
            // 尝试通过 objClass + meta.fieldName 找 @ExcelDateFormat 注解
            ExcelDateFormat fmt = null;
            try {
                if (objClass != null) {
                    Method getter = findMethod(objClass, "get" + capitalize(meta.fieldName));
                    if (getter != null) {
                        fmt = getExcelDateFormat(getter, objClass, meta.fieldName);
                    }
                }
            } catch (Exception ignored) {
            }

            if (fmt != null && !StringUtils.isBlank(fmt.exportFormat())) {
                String format = fmt.exportFormat();
                if (val instanceof Date || val instanceof Timestamp) {
                    strVal = NewDateUtils.formatDate((Date) val, format);
                } else if (val instanceof LocalDateTime) {
                    strVal = ((LocalDateTime) val).format(DateTimeFormatter.ofPattern(format));
                } else if (val instanceof LocalDate) {
                    strVal = ((LocalDate) val).format(DateTimeFormatter.ofPattern(format));
                } else {
                    strVal = ((LocalTime) val).format(DateTimeFormatter.ofPattern(format));
                }
            } else {
                strVal = val.toString();
            }
        } else {
            strVal = val.toString();
        }
        cell.setCellValue(strVal);
    }

    /**
     * 导出时格式化值（主要处理日期）
     */
    private static Object formatExportValue(Object val, Method getter, Class<?> clazz, String fieldName) {
        if (val == null) return null;
        if (val instanceof Date || val instanceof Timestamp
                || val instanceof LocalDateTime || val instanceof LocalDate || val instanceof LocalTime) {
            ExcelDateFormat fmt = null;
            try {
                fmt = getExcelDateFormat(getter, clazz, fieldName);
            } catch (Exception ignored) {
            }
            if (fmt != null && !StringUtils.isBlank(fmt.exportFormat())) {
                String format = fmt.exportFormat();
                if (val instanceof Date || val instanceof Timestamp) {
                    return NewDateUtils.formatDate((Date) val, format);
                } else if (val instanceof LocalDateTime) {
                    return ((LocalDateTime) val).format(DateTimeFormatter.ofPattern(format));
                } else if (val instanceof LocalDate) {
                    return ((LocalDate) val).format(DateTimeFormatter.ofPattern(format));
                } else {
                    return ((LocalTime) val).format(DateTimeFormatter.ofPattern(format));
                }
            }
        }
        return val;
    }

    /**
     * 获取模板第3行的单元格样式（用于复制到新行）
     */
    private static CellStyle[] getTemplateStyles(Sheet sheet, int colCount) {
        CellStyle[] styles = new CellStyle[colCount];
        Row templateRow = sheet.getRow(2);
        if (templateRow != null) {
            for (int c = 0; c < colCount; c++) {
                Cell cell = templateRow.getCell(c);
                if (cell != null) {
                    styles[c] = cell.getCellStyle();
                }
            }
        }
        return styles;
    }

    /**
     * 将样式应用到新行
     */
    private static void applyTemplateStyles(Row row, CellStyle[] styles, int colCount) {
        for (int c = 0; c < colCount; c++) {
            Cell cell = createCellIfNotExist(row, c);
            if (styles[c] != null) {
                cell.setCellStyle(styles[c]);
            }
        }
    }

    /**
     * 合并指定列在 firstRow~lastRow 之间的单元格
     */
    private static void mergeRows(Sheet sheet, int firstRow, int lastRow, int col) {
        if (firstRow >= lastRow) return;
        sheet.addMergedRegion(new CellRangeAddress(firstRow, lastRow, col, col));
    }

    /**
     * 查找方法（按方法名精确匹配，支持继承链）
     */
    private static Method findMethod(Class<?> clazz, String methodName) {
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            for (Method m : current.getDeclaredMethods()) {
                if (m.getName().equals(methodName) && m.getParameterCount() == 0) {
                    m.setAccessible(true);
                    return m;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    /**
     * 查找 setter 方法（按前缀匹配，参数个数=1，支持继承链）
     */
    private static Method findMethodByPrefix(Class<?> clazz, String methodName) {
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            for (Method m : current.getDeclaredMethods()) {
                if (m.getName().equals(methodName) && m.getParameterCount() == 1) {
                    m.setAccessible(true);
                    return m;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    /**
     * 首字母大写
     */
    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /**
     * 安全创建对象实例
     */
    private static <T> T newInstance(Class<T> clazz) {
        try {
            return clazz.newInstance();
        } catch (Exception e) {
            log.error("创建实例失败：{}", clazz.getSimpleName(), e);
            return null;
        }
    }

    public static Map<String, List<?>> readExcel(String filePath, Map<String, Class<?>> classMap) {

        return readExcel(new File(filePath), classMap);
    }

    /**
     * 注意时间必须加上这个注解 @ExcelDateFormat 解析的时候需要
     *
     * @param file
     * @param classMap
     * @return
     */
    public static Map<String, List<?>> readExcel(File file, Map<String, Class<?>> classMap) {
        Map<String, List<?>> result = new HashMap<>(classMap.size());
        Map<String, List<Map<String, Object>>> stringListMap = readExcel(file);
        stringListMap.forEach((k, v) -> {
            List<Map<String, Object>> list = stringListMap.get(k);
            Class<?> aClass = classMap.get(k);
            if (aClass == null || CollectionUtils.isEmpty(list)) {
                return;
            }
            List<?> resultList = convertMapToObject(list, aClass);
            result.put(k, resultList);
        });
        return result;
    }

    public static Map<String, List<Map<String, Object>>> readExcel(String filePath) {

        return readExcel(new File(filePath));
    }

    public static Map<String, List<Map<String, Object>>> readExcel(File file) {
        Map<String, List<Map<String, Object>>> sheetData = new HashMap<>();
        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {

            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                List<Map<String, Object>> rowData = new ArrayList<>();
                Row headerRow = sheet.getRow(1);
                if (headerRow == null) {
                    continue;
                }
                List<String> headers = getHander(headerRow);
                for (int j = 2; j <= sheet.getLastRowNum(); j++) {
                    Row row = sheet.getRow(j);
                    if (row == null) {
                        continue;
                    }
                    Map<String, Object> rowMap = new HashMap<>();
                    for (int k = 0; k < headers.size(); k++) {
                        Cell cell = row.getCell(k);
                        if (cell != null) {
                            switch (cell.getCellType()) {
                                case STRING:
                                    rowMap.put(headers.get(k), cell.getStringCellValue());
                                    break;
                                case NUMERIC:
                                    if (DateUtil.isCellDateFormatted(cell)) {
                                        rowMap.put(headers.get(k), cell.getDateCellValue());
                                    } else {
                                        rowMap.put(headers.get(k), cell.getNumericCellValue());
                                    }
                                    break;
                                case BOOLEAN:
                                    rowMap.put(headers.get(k), cell.getBooleanCellValue());
                                    break;
                                default:
                                    rowMap.put(headers.get(k), "");
                            }
                        } else {
                            rowMap.put(headers.get(k), "");
                        }
                    }
                    // 判断一下rowMap是不是存在值如果有值就加入到rowData中，没有就跳过
                    if (rowMap.values().stream().anyMatch(e -> e != null && !"".equals(e.toString()))) {
                        rowData.add(rowMap);
                    }
                }
                sheetData.put(sheet.getSheetName(), rowData);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return sheetData;
    }

    public static <T> List<T> convertMapToObject(List<Map<String, Object>> list, Class<T> clazz) {
        return list.stream().map(e -> convertMapToObject(e, clazz)).collect(Collectors.toList());
    }

    public static <T> T convertMapToObject(Map<String, Object> map, Class<T> clazz) {
        T obj = null;
        try {
            obj = clazz.newInstance();
            Method[] allMethods = clazz.getMethods();
            Map<String, List<Method>> collect = Arrays.asList(allMethods).stream().collect(Collectors.groupingBy(Method::getName));
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                //判断value 是否有值 如果没有值，或者是空字符串，则跳过
                if (value == null || StringUtils.isEmpty(value.toString())) {
                    continue;
                }


                String methodName = "set" + key.substring(0, 1).toUpperCase() + key.substring(1);
                try {
                    List<Method> methods = collect.get(methodName);
                    if (CollectionUtils.isEmpty(methods)) {
                        log.warn("找不到对应的setter方法：" + methodName);
                        continue;
                    }
                    Method method = methods.stream().filter(method1 -> method1.getParameterTypes().length == 1).findFirst().orElse(null);


                    // 拿到所有的methods，看哪一个符合
                    // 通过第一个参数的类型，判断是否和value的类型是同一个，如果不是，需要先把value 转换成对应的类型然后再调用invoke方法 Date类型前面已经有了，这里不在转换
                    Class<?> parameterType = method.getParameterTypes()[0];
                    if (parameterType.isAssignableFrom(value.getClass())) {
                        method.invoke(obj, value);
                        continue;
                    }
                    // 如果不相同，就需要类型转换
                    // 1.特殊处理，如果含有这个注解，强制使用这个方式去解析数据 如果set 获取不到就去字段上去获取

                    ExcelDateFormat annotation = getExcelDateFormat(method, clazz, key);


                    if (key.toLowerCase().endsWith("id")) {
                        if (parameterType == String.class) {
                            //value如果是就 Double去小数点输出
                            if (value instanceof Double || value instanceof Float || value instanceof Integer || value instanceof Long || value instanceof BigDecimal || value instanceof BigInteger) {
                                value = String.valueOf(value).split("\\.")[0];
                            }
                        }
                    } else {
                        value = convertValueType(value, parameterType, annotation);
                    }

                    if (value == null) {
                        continue;
                    }
                    method.invoke(obj, value);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (InstantiationException | IllegalAccessException e) {
            e.printStackTrace();
        }
        return obj;
    }

    /***
     * 转换value 类型成 parameterType
     * @param value
     * @param parameterType
     * @return
     */
    private static Object convertValueType(Object value, Class<?> parameterType, ExcelDateFormat annotation) {
        String[] dateFormats = null;
        if (annotation != null) {
            dateFormats = mergeArray(annotation.analysisFormat(), annotation.defaultAnalysisFormat());
            String exportFormat = annotation.exportFormat();
            if (!StringUtils.isBlank(exportFormat)) {
                dateFormats = mergeArray(new String[]{exportFormat}, dateFormats);
            }
        }
        //转换value 类型成 parameterType
        if (value == null) {
            return null;
        }
        String s = value.toString();
        if (StringUtils.isBlank(s)) {
            return null;
        }
        if (parameterType == String.class) {
            return s;
        } else if (parameterType == Integer.class) {
            return Double.valueOf(s).intValue();
            //return Integer.parseInt(s);
        } else if (parameterType == Long.class) {
            if (value instanceof Double || value instanceof Float || value instanceof Integer || value instanceof Long || value instanceof BigDecimal || value instanceof BigInteger) {
                s = String.valueOf(value).split("\\.")[0];
            }
            return Long.parseLong(s);
        } else if (parameterType == Double.class) {
            return Double.parseDouble(s);
        } else if (parameterType == Float.class) {
            return Float.parseFloat(s);
        } else if (parameterType == Boolean.class) {
            if (value instanceof Double) {
                int i = ((Double) value).compareTo(0.0);
                if (i == 0) {
                    return false;
                } else {
                    return true;
                }
            } else if (value instanceof String) {
                if ("真".equals(value) || "ture".equals(((String) value).toLowerCase())) {
                    return true;
                } else if ("假".equals(value) || "false".equals(((String) value).toLowerCase())) {
                    return false;
                }
            }
        } else if (parameterType == Timestamp.class) {
            // if value的类型是Data 就转成成Timestamp if value的类型是String 也转换成Timestamp
            if (value instanceof Date) {
                return new Timestamp(((Date) value).getTime());
            } else if (value instanceof String) {
                Date date = DateUtils.parseDate((String) value, dateFormats);
                if (date == null) {
                    log.warn("无法解析的日期格式：" + value);
                    log.warn("注解格式：" + Arrays.toString(dateFormats));
                    return null;
                }
                return new Timestamp(date.getTime());
            }
        } else if (parameterType == Date.class) {
            //  if value的类型是String 也转换成Date
            if (value instanceof String) {
                return DateUtils.parseDate((String) value, dateFormats);
            }

        }
        return null;

    }


    /**
     * 解析excel中的数据，拿到data中的数据做数据导出
     *
     * @param data
     * @param templateName
     * @return
     * @throws IOException
     */
    public static String exportExcel(Map<String, List<?>> data, String templateName) {

        String filePath = "template/" + templateName;
        ClassPathResource resource = new ClassPathResource(filePath);
        long currentTimeMillis = System.currentTimeMillis();
        String outFilePath = FileUtils.getTempPath(currentTimeMillis, ".xlsx", null);
        File outFile = new File(outFilePath);
        FileUtils.handleFilePath(outFilePath);
        try (InputStream fis = resource.getInputStream();
             OutputStream out = new FileOutputStream(outFile)) {
            Workbook workbook = new XSSFWorkbook(fis);
            // 获取workbook 有哪些sheet
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                String sheetName = sheet.getSheetName();
                List<?> objects = data.get(sheetName);
                if (objects == null) {
                    continue;
                }
                Row headerRow = sheet.getRow(1);
                if (headerRow == null) {
                    continue;
                }
                List<String> headers = getHander(headerRow);
                // 第2行为属性路径配置，仅供程序读取，导出文件中对业务用户隐藏
                headerRow.setZeroHeight(true);
                int rowSize = objects.size();
                int cellSzie = headers.size();
                for (int j = 0; j < rowSize; j++) {
                    Row thisRow = createRowIfNotExist(sheet, j + 2);
                    Object object = objects.get(j);
                    for (int k = 0; k < cellSzie; k++) {
                        Cell thisCell = createCellIfNotExist(thisRow, k);
                        String key = headers.get(k);
                        String methodName = "get" + key.substring(0, 1).toUpperCase() + key.substring(1);
                        Class<?> aClass = object.getClass();
                        try {
                            Method method = aClass.getMethod(methodName);
                            Object returnValue = method.invoke(object);
                            if (returnValue != null) {
                                if (returnValue instanceof Date
                                        || returnValue instanceof Timestamp
                                        || returnValue instanceof LocalDateTime
                                        || returnValue instanceof LocalDate
                                        || returnValue instanceof LocalTime) {
                                    ExcelDateFormat annotation = getExcelDateFormat(method, aClass, key);
                                    if (annotation != null && !StringUtils.isEmpty(annotation.exportFormat())) {
                                        String format = annotation.exportFormat();
                                        if (returnValue instanceof Date || returnValue instanceof Timestamp) {
                                            returnValue = NewDateUtils.formatDate((Date) returnValue, format);
                                        } else if (returnValue instanceof LocalDateTime) {
                                            //LocalDateTime类型的数据转换成String 使用format
                                            returnValue = ((LocalDateTime) returnValue).format(DateTimeFormatter.ofPattern(format));
                                        } else if (returnValue instanceof LocalDate) {
                                            //LocalDateTime类型的数据转换成String 使用format
                                            returnValue = ((LocalDate) returnValue).format(DateTimeFormatter.ofPattern(format));
                                        } else if (returnValue instanceof LocalTime) {
                                            //LocalDateTime类型的数据转换成String 使用format
                                            returnValue = ((LocalTime) returnValue).format(DateTimeFormatter.ofPattern(format));
                                        }
                                    }
                                }
                                thisCell.setCellValue(returnValue.toString());
                            }
                        } catch (NoSuchMethodException e) {
                            e.printStackTrace();
                        } catch (InvocationTargetException e) {
                            e.printStackTrace();
                        } catch (IllegalAccessException e) {
                            e.printStackTrace();
                        } catch (NoSuchFieldException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
            // 最后workbook 输出到out中
            workbook.write(out);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return String.valueOf(currentTimeMillis);
    }


    public static List<String> getHander(Row headerRow) {
        List<String> headers = new ArrayList<>();
        for (Cell cell : headerRow) {
            if (cell == null || cell.getCellType() == CellType.BLANK || "".equals(cell.toString())) {
                break;
            }
            headers.add(cell.getStringCellValue());
        }
        return headers;
    }

    private static Cell createCellIfNotExist(Row row, int index) {
        return row.getCell(index) != null ? row.getCell(index) : row.createCell(index);
    }

    private static Row createRowIfNotExist(Sheet sheet, int index) {
        return sheet.getRow(index) != null ? sheet.getRow(index) : sheet.createRow(index);
    }

    //两个数组String[]合并的方法
    public static String[] mergeArray(String[] arr1, String[] arr2) {
        String[] result = new String[arr1.length + arr2.length];
        System.arraycopy(arr1, 0, result, 0, arr1.length);
        System.arraycopy(arr2, 0, result, arr1.length, arr2.length);
        return result;
    }

    public static ExcelDateFormat getExcelDateFormat(Method method, Class clazz, String fieldName) throws NoSuchFieldException {
        ExcelDateFormat annotation = method.getAnnotation(ExcelDateFormat.class);
        if (annotation == null) {
            Field field = clazz.getDeclaredField(fieldName);
            if (field != null) {
                annotation = field.getAnnotation(ExcelDateFormat.class);
            }
        }
        return annotation;
    }


    public void Test() {
        // 使用  POI 打开一個docx文档，然后 插入一个空格然后再保存
        try {
            String filePath = "C:\\Users\\Administrator\\Desktop\\test.docx";
            XWPFDocument doc = new XWPFDocument(new FileInputStream(filePath));
            XWPFParagraph p = doc.createParagraph();
            XWPFRun r = p.createRun();
            r.addBreak();
            // 保存
            FileOutputStream fos = new FileOutputStream(filePath);
            doc.write(fos);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 批量导入审计问题
     * @param tempFile
     * @return
     */
    public static Map<String, List<Map<String, Object>>> rectExcelParse(File tempFile) {
        Map<String, List<Map<String, Object>>> resMap = new HashMap<>();

        try (FileInputStream fis = new FileInputStream(tempFile);
             Workbook workbook = new XSSFWorkbook(fis)) {
            for (int i = 0; i < workbook.getNumberOfSheets(); ++i) {
                List<Map<String, Object>> sheetData = new ArrayList<>();
                Sheet sheet = workbook.getSheetAt(i);
                ExcelMergeCell excelMergeCell = new ExcelMergeCell(sheet);
                Row headerRow = sheet.getRow(1);
                if (headerRow == null) {
                    continue;
                }
                List<String> headers = ExcelUtils.getHander(headerRow);
                for (int j = 2; j < sheet.getLastRowNum(); ++j) {
                    Row row = sheet.getRow(j);
                    if (row == null) {
                        continue;
                    }
                    Map<String, Object> rowData = new HashMap<>();
                    for (int k = 0; k < headers.size(); ++k) {
                        Cell cell = row.getCell(k);
                        Object cellValue = excelMergeCell.getCellValue(cell);
                        if (StringUtils.isBlank(cellValue.toString())) {
                            cellValue = excelMergeCell.getMergeValue(j, k);
                        }
                        rowData.put(headers.get(k), cellValue);

                    }
                    boolean flag = rowData.values().stream().anyMatch(e -> e != null && !"".equals(e.toString()));
                    if (flag) {
                        sheetData.add(rowData);
                    }
                }
                resMap.put(sheet.getSheetName(), sheetData);
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return resMap;
    }

}
