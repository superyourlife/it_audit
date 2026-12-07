package com.szkingdom.module.safeManage.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.row.SimpleRowHeightStyleStrategy;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.safeManage.constant.AppSecurityConstants;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddressList;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

/** 仅用于APP安全导入模板，不改变公共导出工具和普通数据导出。 */
final class AppSecurityTemplateWriter {
    private AppSecurityTemplateWriter() { }

    static DocUtil.DownloadFile write(String title, String sheetName, List<String> headers,
                                      Map<String, List<String>> dropdowns) {
        WriteCellStyle headStyle = new WriteCellStyle();
        headStyle.setBorderTop(BorderStyle.THIN);
        headStyle.setBorderBottom(BorderStyle.THIN);
        headStyle.setBorderLeft(BorderStyle.THIN);
        headStyle.setBorderRight(BorderStyle.THIN);
        headStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        headStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headStyle.setWrapped(true);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        // 两级表头保留原模板的合并标题行和字段行；不预生成一万行空白数据。
        EasyExcel.write(output).inMemory(true)
                .head(headers.stream().map(header -> List.of(title, header)).toList())
                .registerWriteHandler(new HorizontalCellStyleStrategy(headStyle, new WriteCellStyle()))
                .registerWriteHandler(new SimpleRowHeightStyleStrategy((short) 36, (short) 24))
                .registerWriteHandler(new TemplateSheetHandler(headers, dropdowns))
                .sheet(sheetName).doWrite(List.of());
        return new DocUtil.DownloadFile(sheetName + "_导入模板.xlsx", output.toByteArray());
    }

    /** EasyExcel下拉校验通过工作表扩展点配置，底层API集中在此处。 */
    private record TemplateSheetHandler(List<String> headers, Map<String, List<String>> dropdowns)
            implements SheetWriteHandler {
        @Override
        public void beforeSheetCreate(WriteWorkbookHolder workbook, WriteSheetHolder holder) { }

        @Override
        public void afterSheetCreate(WriteWorkbookHolder workbook, WriteSheetHolder holder) {
            Sheet sheet = holder.getSheet();
            sheet.createFreezePane(0, 2);
            sheet.setDefaultRowHeightInPoints(24);
            DataValidationHelper helper = sheet.getDataValidationHelper();
            for (int column = 0; column < headers.size(); column++) {
                String header = headers.get(column);
                int textWidth = header.codePoints().map(value -> value > 127 ? 2 : 1).sum();
                int width = column == 0 ? 10 : Math.min(48, Math.max(22, textWidth + 6));
                if ("标题".equals(header) || "正文".equals(header) || "备注".equals(header)) width = 48;
                sheet.setColumnWidth(column, width * 256);
                if ("APP编码".equals(header) || "统一社会信用代码".equals(header) || "检测支持IPV6访问的应用流量占比".equals(header)) {
                    // 保留编码前导零及数值精度，占比由业务解析为0至100的数值。
                    CellStyle textStyle = workbook.getWorkbook().createCellStyle();
                    textStyle.setDataFormat(workbook.getWorkbook().createDataFormat().getFormat("@"));
                    sheet.setDefaultColumnStyle(column, textStyle);
                }
                if ("检测时间".equals(header)) {
                    CellStyle dateStyle = workbook.getWorkbook().createCellStyle();
                    dateStyle.setDataFormat(workbook.getWorkbook().createDataFormat().getFormat("yyyy\"年\"mm\"月\"dd\"日\""));
                    sheet.setDefaultColumnStyle(column, dateStyle);
                }
                List<String> options = dropdowns.get(header);
                if (options == null) continue;
                // 从第3行起，覆盖与后端导入上限一致的10000行；不约束标题/表头。
                DataValidation validation = helper.createValidation(
                        helper.createExplicitListConstraint(options.toArray(String[]::new)),
                        new CellRangeAddressList(2, AppSecurityConstants.MAX_IMPORT_ROWS + 1, column, column));
                validation.setSuppressDropDownArrow(true);
                validation.setEmptyCellAllowed(true);
                validation.setErrorStyle(DataValidation.ErrorStyle.STOP);
                validation.setShowErrorBox(true);
                validation.createErrorBox("选项不正确", "请从下拉列表中选择：" + String.join("、", options));
                sheet.addValidationData(validation);
            }
        }
    }
}
