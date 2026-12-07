package com.szkingdom.audit.util.rectificationParse;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;


import java.util.*;

/**
 * @author cuan
 * @create 2026/3/11 16:51
 * @Description TODO
 */
public class ExcelMergeCell {

    // key: 行号 + "_" + 列号，value: 合并单元格的值
    private final Map<String, Object> mergeValueMap = new HashMap<>();
    // 存储所有合并区域的行范围（key: 列索引，value: 合并区域的行范围列表）
    private final Map<Integer, List<int[]>> mergeRowRangeMap = new HashMap<>();


    // 打表：解析所有合并区域
    public ExcelMergeCell(Sheet sheet) {
        List<CellRangeAddress> mergeRegions = sheet.getMergedRegions();
        for (CellRangeAddress region : mergeRegions) {
            int firstRow = region.getFirstRow();
            int lastRow = region.getLastRow();
            int firstColumn = region.getFirstColumn();
            int lastColumn = region.getLastColumn();

            // 1. 获取合并区域起始行的单元格值，存入缓存
            Row Row = sheet.getRow(firstRow);
            Object mergeValue = getCellValue(Row.getCell(firstColumn));
            // 2. 二维前缀和初态
            for (int row = firstRow + 1; row <= lastRow; row++) {
                mergeValueMap.put(row + "_" + firstColumn, mergeValue);
            }
            // 3. 记录合并区域的行范围,用于校验
//            mergeRowRangeMap.computeIfAbsent(firstColumn, k -> new ArrayList<>())
//                    .add(new int[]{firstRow, lastRow});
        }
    }

    // 获取指定列+行的合并单元格值（无则返回空）
    public Object getMergeValue(int row, int column) {
        return mergeValueMap.get(row + "_" + column);
    }

    public static Object getCellValue(Cell cell) {
        if (cell == null) return "";
        Object res = null;
        switch (cell.getCellType()) {
            case STRING:
                res = cell.getStringCellValue().trim();
                break;
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    res = cell.getDateCellValue();
                } else {
                    res = cell.getNumericCellValue();
                }
                break;
            case BOOLEAN:
                res = cell.getBooleanCellValue();
                break;
            default:
                res = "";
        }
        return res;
    }


    /**
     * 合并每一列相同的行
     * @param sheet
     * @param firstRow
     * @param lastRow
     * @param firstCol
     * @param lastCol
     */
    public static void mergeSameRow(Sheet sheet, int firstRow, int lastRow, int firstCol, int lastCol) {
        int endRow = sheet.getLastRowNum();
        if (lastRow <= firstRow) {
            return;
        }
        for (int col = firstCol; col <= lastCol; ++col) {
            CellRangeAddress region = new CellRangeAddress(firstRow, lastRow, col, col);
            sheet.addMergedRegion(region);
        }

    }


}
