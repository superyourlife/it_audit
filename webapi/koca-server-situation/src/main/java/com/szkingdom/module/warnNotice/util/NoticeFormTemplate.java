package com.szkingdom.module.warnNotice.util;

import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.NoticeForm.Field;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.math.BigDecimal;
import java.util.*;
import static com.szkingdom.module.warnNotice.model.NoticeForm.error;

public final class NoticeFormTemplate {
    private NoticeFormTemplate() {}
    public static final String NAME = "预警通报在线填报模板.xlsx";
    public static byte[] bytes() {
        try (InputStream in = new ClassPathResource("template/warn-online-default.xlsx").getInputStream()) { return in.readAllBytes(); }
        catch (IOException e) { throw new IllegalStateException("默认填报模板不可用", e); }
    }
    public static NoticeForm defaults() {
        NoticeForm form = parse(new ByteArrayInputStream(bytes()), NAME);
        form.getFields().get(0).setMax("100");
        String[] instructions = {"填写当前有效的立项文件中的项目全称。","按照项目主要服务的业务范围选择类别。",
            "选择填报当日的项目实施阶段。","填写已完成工作量占计划总工作量的比例，填 0 到 100 的数字。",
            "填写项目预计总投入，单位为万元。","填写当前计划的项目完成日期。日期尚未确定时可先留空。"};
        for (int i=0; i<instructions.length; i++) form.getFields().get(i).setInstruction(instructions[i]);
        return form;
    }
    public static NoticeForm upload(MultipartFile file) throws IOException {
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase(Locale.ROOT).endsWith(".xlsx") || file.isEmpty() || file.getSize() > 5 * 1024 * 1024)
            throw error("请上传不超过 5 MB 的 .xlsx 工作簿");
        try (InputStream in = file.getInputStream()) { return parse(in,name); }
    }
    static NoticeForm parse(InputStream in, String name) {
        try (XSSFWorkbook book = new XSSFWorkbook(in)) {
            if (book.getNumberOfSheets() != 1) throw error("模板仅支持一个工作表");
            Sheet sheet = book.getSheetAt(0);
            Row header = sheet.getRow(0), help = sheet.getRow(1), sample = sheet.getRow(2);
            if (header == null) throw error("请在第一行填写至少一个业务字段名称");
            NoticeForm form = new NoticeForm();
            form.setFilename(name);
            List<? extends DataValidation> rules = sheet.getDataValidations();
            for (Cell cell : header) {
                int i = cell.getColumnIndex();
                String label = literal(cell);
                Field f = new Field();
                f.setId("f"+(i+1)); f.setRequired(label.endsWith("*") || label.endsWith("＊"));
                f.setLabel(f.isRequired() ? label.substring(0,label.length()-1).trim() : label);
                if (f.getLabel().isBlank()) continue;
                f.setInstruction(help == null ? "" : literal(help.getCell(i)));
                Cell c = sample == null ? null : sample.getCell(i);
                String fmt = c == null ? "" : c.getCellStyle().getDataFormatString();
                f.setType(fmt != null && fmt.contains("%") ? "percent" :
                    c != null && DateUtil.isADateFormat(c.getCellStyle().getDataFormat(),fmt) ? "date" : "text");
                for (DataValidation v : rules) {
                    for (CellRangeAddress range : v.getRegions().getCellRangeAddresses()) {
                        if (range.isInRange(2,i)) { apply(f,v.getValidationConstraint()); break; }
                    }
                }
                form.getFields().add(f);
            }
            // Import produces an editable draft; send validates the final field configuration.
            if (form.getFields().isEmpty()) throw error("请在第一行填写至少一个业务字段名称");
            return form;
        } catch (IOException | org.apache.poi.openxml4j.exceptions.NotOfficeXmlFileException e) {
            throw error("无法读取工作簿，请确认文件为有效的 .xlsx");
        }
    }
    private static String literal(Cell c) {
        if (c == null) return "";
        if (c.getCellTypeEnum() == CellType.FORMULA) return "";
        return new DataFormatter().formatCellValue(c).trim();
    }
    private static void apply(Field f, DataValidationConstraint v) {
        int t = v.getValidationType();
        if (t == DataValidationConstraint.ValidationType.LIST) {
            String[] options = v.getExplicitListValues();
            if (options == null || options.length == 0) return;
            f.setType("single"); f.setDict(Arrays.asList(options)); return;
        }
        String type;
        if (t == DataValidationConstraint.ValidationType.INTEGER) type = "integer";
        else if (t == DataValidationConstraint.ValidationType.DECIMAL) type = "percent".equals(f.getType()) ? "percent" : "decimal";
        else if (t == DataValidationConstraint.ValidationType.TEXT_LENGTH) type = "text";
        else return;
        String lo = v.getFormula1(), hi = v.getFormula2();
        try {
            if (lo == null || (v.getOperator() == DataValidationConstraint.OperatorType.BETWEEN && hi == null)) return;
            BigDecimal first = new BigDecimal(lo), factor = "percent".equals(type) ? BigDecimal.valueOf(100) : BigDecimal.ONE;
            String a = first.multiply(factor).stripTrailingZeros().toPlainString();
            String min = null, max = null;
            switch (v.getOperator()) {
                case DataValidationConstraint.OperatorType.BETWEEN: min = a; max = new BigDecimal(hi).multiply(factor).stripTrailingZeros().toPlainString(); break;
                case DataValidationConstraint.OperatorType.GREATER_OR_EQUAL: min = a; break;
                case DataValidationConstraint.OperatorType.LESS_OR_EQUAL: max = a; break;
                case DataValidationConstraint.OperatorType.EQUAL: min = a; max = a; break;
                default: return;
            }
            f.setType(type); f.setMin(min); f.setMax(max);
        } catch (NumberFormatException ignored) {
            // Formula-based limits cannot be translated to single-field bounds.
        }
    }
}
