package com.szkingdom.module.safeManage.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelReader;
import com.alibaba.excel.cache.MapCache;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.converters.string.StringNumberConverter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.CellData;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.property.DateTimeFormatProperty;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.util.DateUtils;
import com.szkingdom.koca.core.exception.BizException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * EasyExcel通用读取：文件防护、按名称定位表头、行错误汇总。
 * 不涉及业务字段、枚举或入库；每次读取使用独立监听器，适用于并发导入。
 */
public final class ExcelImportReader {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExcelImportReader.class);
    private static final int HEADER_SCAN_ROWS = 10;
    private static final int MAX_HEADER_COLUMNS = 100;
    private static final int MAX_ERROR_DETAILS = 20;

    private ExcelImportReader() { }

    /** headers仅包含业务表头，第一项用于在前10行定位表头。 */
    public record Schema(List<String> headers, long maxBytes, int maxRows) {
        public Schema {
            headers = List.copyOf(headers);
            if (headers.isEmpty() || maxBytes <= 0 || maxRows <= 0) {
                throw new IllegalArgumentException("导入模板及限制不能为空");
            }
        }
    }

    /** 全部解析、校验成功才返回结果；mapper负责具体业务映射和校验。 */
    public static <T> List<T> read(MultipartFile file, Schema schema, Function<ExcelRow, T> mapper) {
        if (file == null || file.isEmpty()) throw error("请选择非空Excel文件");
        if (file.getSize() > schema.maxBytes()) throw sizeError(schema);
        String filename = Objects.toString(file.getOriginalFilename(), "").toLowerCase(Locale.ROOT);
        ExcelTypeEnum expectedType;
        if (filename.endsWith(".xlsx")) expectedType = ExcelTypeEnum.XLSX;
        else if (filename.endsWith(".xls")) expectedType = ExcelTypeEnum.XLS;
        else throw error("仅支持.xlsx或.xls文件");

        ExcelReader reader = null;
        try {
            byte[] bytes = file.getBytes();
            if (bytes.length > schema.maxBytes()) throw sizeError(schema);
            checkZipSize(bytes);
            RowListener<T> listener = new RowListener<>(schema, mapper);
            // 直接读取CellData，不使用注解DTO/BeanMap，避免旧版CGLIB在JDK17下的反射限制。
            reader = EasyExcel.read(new ByteArrayInputStream(bytes))
                    .headRowNumber(0).ignoreEmptyRow(false).useDefaultListener(false)
                    .mandatoryUseInputStream(true).readCache(new MapCache()).locale(Locale.ROOT)
                    .registerReadListener(listener).build();
            if (reader.analysisContext().readWorkbookHolder().getExcelType() != expectedType) {
                throw error("Excel文件内容与扩展名不一致");
            }
            if (reader.excelExecutor().sheetList().size() != 1) {
                throw error("导入文件须仅包含一个数据工作表");
            }
            listener.errorCells = EasyExcelCompatibility.prepare(reader);
            reader.read(EasyExcel.readSheet(0).build());
            return listener.result();
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            // SAX解析器可能包装监听器异常，保留业务校验的字段及行号提示。
            for (Throwable cause = ex.getCause(); cause != null; cause = cause.getCause()) {
                if (cause instanceof BizException businessError) throw businessError;
            }
            LOGGER.warn("Excel文件解析失败", ex);
            throw error("Excel解析失败，请确认文件未损坏、未加密且格式正确");
        } finally {
            if (reader != null) reader.finish();
        }
    }

    /** 按表头取值；业务实现无需知道列顺序或接触Excel底层单元格。 */
    public static final class ExcelRow {
        private final Map<String, Integer> columns;
        private final Map<Integer, CellData> cells;
        private final GlobalConfiguration configuration;

        private ExcelRow(Map<String, Integer> columns, Map<Integer, CellData> cells,
                         GlobalConfiguration configuration) {
            this.columns = columns;
            this.cells = cells;
            this.configuration = configuration;
        }

        public String text(String header) {
            return ExcelImportReader.text(checkedCell(header), configuration);
        }

        /** 日期单元格转ISO日期，文本日期保持原文，由业务校验其格式。 */
        public String dateText(String header) {
            CellData cell = checkedCell(header);
            if (cell != null && cell.getType() == CellDataTypeEnum.NUMBER && cell.getDataFormat() != null
                    && DateUtils.isADateFormatUncached(cell.getDataFormat(), cell.getDataFormatString())) {
                ExcelContentProperty property = new ExcelContentProperty();
                property.setDateTimeFormatProperty(new DateTimeFormatProperty("yyyy-MM-dd",
                        Boolean.TRUE.equals(configuration.getUse1904windowing())));
                return new StringNumberConverter().convertToJavaData(cell, property, configuration);
            }
            return ExcelImportReader.text(cell, configuration);
        }

        private CellData checkedCell(String header) {
            Integer index = columns.get(normalizeHeader(header));
            if (index == null) throw new IllegalArgumentException("未配置导入字段：" + header);
            CellData cell = cells.get(index);
            if (cell != null && (Boolean.TRUE.equals(cell.getFormula()) || cell.getType() == CellDataTypeEnum.ERROR)) {
                throw error("【" + header + "】不能包含公式或错误值");
            }
            return cell;
        }

        private boolean isBlank(List<String> headers) {
            return headers.stream().allMatch(header -> {
                CellData cell = cells.get(columns.get(normalizeHeader(header)));
                return cell == null || (!Boolean.TRUE.equals(cell.getFormula())
                        && (cell.getType() == CellDataTypeEnum.EMPTY
                        || ((cell.getType() == CellDataTypeEnum.STRING || cell.getType() == CellDataTypeEnum.DIRECT_STRING)
                        && Objects.toString(cell.getStringValue(), "").trim().isEmpty())));
            });
        }
    }

    private static final class RowListener<T> extends AnalysisEventListener<Map<Integer, CellData>> {
        private final Schema schema;
        private final Function<ExcelRow, T> mapper;
        private final List<T> rows = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();
        private Map<String, Integer> columns;
        private int headerRow = -1;
        private int failed;
        private Set<Long> errorCells = Set.of();

        private RowListener(Schema schema, Function<ExcelRow, T> mapper) {
            this.schema = schema;
            this.mapper = mapper;
        }

        @Override
        public void invoke(Map<Integer, CellData> cells, AnalysisContext context) {
            int rowIndex = context.readRowHolder().getRowIndex();
            EasyExcelCompatibility.restoreErrorTypes(cells, rowIndex, errorCells);
            GlobalConfiguration configuration = context.currentReadHolder().globalConfiguration();
            if (headerRow < 0) {
                if (rowIndex >= HEADER_SCAN_ROWS) throw missingHeader(schema);
                String key = normalizeHeader(schema.headers().get(0));
                boolean matches = cells.entrySet().stream().anyMatch(entry -> entry.getKey() < MAX_HEADER_COLUMNS
                        && key.equals(normalizeHeader(text(entry.getValue(), configuration))));
                if (matches) {
                    columns = columns(cells, configuration);
                    List<String> missing = schema.headers().stream()
                            .filter(header -> !columns.containsKey(normalizeHeader(header))).toList();
                    if (!missing.isEmpty()) {
                        throw error("模板缺少表头：" + String.join("、", missing) + "；请下载本模块导入模板");
                    }
                    headerRow = rowIndex;
                }
                return;
            }
            if (rowIndex - headerRow > schema.maxRows()) {
                throw error("导入数据区域不能超过" + schema.maxRows() + "行");
            }
            ExcelRow row = new ExcelRow(columns, cells, configuration);
            try {
                if (!row.isBlank(schema.headers())) rows.add(mapper.apply(row));
            } catch (BizException ex) {
                failed++;
                if (errors.size() < MAX_ERROR_DETAILS) errors.add("第" + (rowIndex + 1) + "行：" + ex.getMessage());
            }
        }

        @Override
        public void doAfterAllAnalysed(AnalysisContext context) { }

        private List<T> result() {
            if (headerRow < 0) throw missingHeader(schema);
            if (failed > 0) {
                throw error("导入校验失败，共" + failed + "行错误：" + String.join("；", errors));
            }
            if (rows.isEmpty()) throw error("没有可导入的数据，未覆盖原名单");
            return rows;
        }
    }

    private static Map<String, Integer> columns(Map<Integer, CellData> cells, GlobalConfiguration configuration) {
        Map<String, Integer> result = new HashMap<>();
        for (Map.Entry<Integer, CellData> entry : cells.entrySet()) {
            if (entry.getKey() >= MAX_HEADER_COLUMNS) continue;
            CellData cell = entry.getValue();
            if (Boolean.TRUE.equals(cell.getFormula()) || cell.getType() == CellDataTypeEnum.ERROR) {
                throw error("表头不能使用公式或错误值");
            }
            String key = normalizeHeader(text(cell, configuration));
            if (!key.isEmpty() && result.put(key, entry.getKey()) != null) throw error("表头重复：" + key);
        }
        return result;
    }

    private static String text(CellData cell, GlobalConfiguration configuration) {
        if (cell == null || cell.getType() == null) return "";
        return switch (cell.getType()) {
            case NUMBER -> new StringNumberConverter().convertToJavaData(cell, null, configuration).trim();
            case STRING, DIRECT_STRING, ERROR -> Objects.toString(cell.getStringValue(), "").trim();
            case BOOLEAN -> Objects.toString(cell.getBooleanValue(), "").toUpperCase(Locale.ROOT);
            default -> "";
        };
    }

    private static String normalizeHeader(String value) {
        return value.replaceAll("[\\s\\p{Z}]+", "").replace('（', '(').replace('）', ')');
    }

    private static BizException missingHeader(Schema schema) {
        return error("未找到包含“" + schema.headers().get(0) + "”的表头，请使用本模块导入模板");
    }

    private static BizException sizeError(Schema schema) {
        return error("导入文件不能超过" + (schema.maxBytes() / 1024 / 1024) + "MB");
    }

    private static BizException error(String message) {
        return new BizException("200001", message);
    }

    /** 在EasyExcel读取前限制ZIP展开量，不解压到磁盘。 */
    private static void checkZipSize(byte[] bytes) throws IOException {
        if (bytes.length < 2 || bytes[0] != 'P' || bytes[1] != 'K') return;
        long total = 0;
        int entries = 0;
        byte[] buffer = new byte[8192];
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (++entries > 1000) throw error("Excel压缩内容过多");
                long size = 0;
                int read;
                while ((read = zip.read(buffer)) != -1) {
                    size += read;
                    total += read;
                    if (size > 20L * 1024 * 1024 || total > 50L * 1024 * 1024) {
                        throw error("Excel展开内容过大");
                    }
                }
            }
        }
    }
}
