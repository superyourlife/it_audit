import { ICellData, ObjectMatrix } from "@univerjs/core";

export function getThemeCellData(workbook) {
  const worksheet = workbook.getActiveSheet();
  const cellMatrix = worksheet.getCellMatrix();
  const themeCellData = new ObjectMatrix<Nullable<ICellData>>({});
  cellMatrix.forValue((r, c, cell) => {
    const custom = cell?.custom || {};
    const { theme } = custom;
    if (theme) {
      themeCellData.setValue(r, c, cell);
    }
  });
  return themeCellData.getMatrix();
}

export function updateCellStyle(oldThemeCellData, themeDef) {
  const oldCellMetrix = new ObjectMatrix(oldThemeCellData || {});
  const themeCellData = new ObjectMatrix<Nullable<ICellData>>({});
  const oldCellStyle = new ObjectMatrix<Nullable<ICellData>>({});
  oldCellMetrix.forValue((r, c, cell) => {
    const { custom } = cell;
    const { theme } = custom;
    const block = themeDef.block.find((b) => b.label == theme);
    if (block) {
      themeCellData.setValue(r, c, {
        s: block.style,
      });
      oldCellStyle.setValue(r, c, {
        s: cell.s,
      });
    }
  });

  return {
    oldCellValue: oldCellStyle.getMatrix(),
    newCellValue: themeCellData.getMatrix(),
  };
}
