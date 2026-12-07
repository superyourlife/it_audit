package com.szkingdom.module.safeManage.util;

import com.alibaba.excel.ExcelReader;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.CellData;
import com.alibaba.excel.read.metadata.holder.xls.XlsReadWorkbookHolder;
import com.alibaba.excel.read.metadata.holder.xlsx.XlsxReadWorkbookHolder;
import com.alibaba.excel.util.PositionUtils;
import org.apache.poi.hssf.eventusermodel.HSSFEventFactory;
import org.apache.poi.hssf.eventusermodel.HSSFRequest;
import org.apache.poi.hssf.record.BoolErrRecord;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.model.StylesTable;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 隔离EasyExcel 2.2.11的兼容缺陷：无styles.xml的合法xlsx、丢失原始错误单元格类型。
 * 只补读取元信息，不做业务字段解析；不修改库的全局处理器或共享状态。
 */
final class EasyExcelCompatibility {
    private EasyExcelCompatibility() { }

    /** 调用前须已确认仅有一个数据工作表；在同一读取器上检查，不另建完整Workbook。 */
    static Set<Long> prepare(ExcelReader reader) throws Exception {
        Set<Long> errors = new HashSet<>();
        if (reader.analysisContext().readWorkbookHolder() instanceof XlsxReadWorkbookHolder holder) {
            if (holder.getStylesTable() == null) holder.setStylesTable(new StylesTable());
            XMLInputFactory factory = XMLInputFactory.newFactory();
            factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
            factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
            // EasyExcel把xlsx的t=e误转为STRING，先记录错误位置，监听时还原。
            try (InputStream input = new XSSFReader(holder.getOpcPackage()).getSheetsData().next()) {
                XMLStreamReader xml = factory.createXMLStreamReader(input);
                try {
                    int row = -1;
                    int column = -1;
                    while (xml.hasNext()) {
                        if (xml.next() != XMLStreamConstants.START_ELEMENT) continue;
                        if ("row".equals(xml.getLocalName())) {
                            String index = xml.getAttributeValue(null, "r");
                            row = index == null ? row + 1 : Integer.parseInt(index) - 1;
                            column = -1;
                        } else if ("c".equals(xml.getLocalName())) {
                            column = PositionUtils.getCol(xml.getAttributeValue(null, "r"), column);
                            if ("e".equals(xml.getAttributeValue(null, "t"))) errors.add(position(row, column));
                        }
                    }
                } finally {
                    xml.close();
                }
            }
        } else if (reader.analysisContext().readWorkbookHolder() instanceof XlsReadWorkbookHolder holder) {
            // 旧版xls的BoolErrRecord处理器不区分布尔/错误，只有此元信息检查使用事件API。
            HSSFRequest request = new HSSFRequest();
            request.addListener(record -> {
                BoolErrRecord cell = (BoolErrRecord) record;
                if (cell.isError()) errors.add(position(cell.getRow(), cell.getColumn()));
            }, BoolErrRecord.sid);
            new HSSFEventFactory().processWorkbookEvents(request, holder.getPoifsFileSystem());
        }
        return errors;
    }

    static void restoreErrorTypes(Map<Integer, CellData> cells, int row, Set<Long> errors) {
        for (Map.Entry<Integer, CellData> entry : cells.entrySet()) {
            if (errors.contains(position(row, entry.getKey()))) entry.getValue().setType(CellDataTypeEnum.ERROR);
        }
    }

    private static long position(int row, int column) {
        return ((long) row << 32) | (column & 0xffffffffL);
    }
}
