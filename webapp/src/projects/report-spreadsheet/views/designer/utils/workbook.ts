export const renderRefs = (refs, header) => {
  let html = `<h2 style='font-size:16px;font-weight:bold;margin-bottom:10px;'>${header}</h2>`;
  refs.forEach((ref) => {
    html += `<p>${ref.path.join(" -> ")}</p>`;
  });
  return html;
};

/**
 * 归一化列数据, 有些电脑拖拽列宽，会将列宽数据转为带小数的字符串，导致渲染出错。 这里强制将列宽数据转为整数。
 * TODO： 具体导致列宽数据转为带小数的字符串的原因，需要 further investigate。
 * @param meta 
 */
export const normalizeColumnData = (meta) => {
  for (const key in meta?.sheets) {
    const sheet = meta.sheets[key];
    for (const rowKey in sheet.rowData) {
      const row = sheet.rowData[rowKey];
      row.ah = parseInt(row.ah);
    }
    for (const colKey in sheet.columnData) {
      const col = sheet.columnData[colKey];
      col.w = parseInt(col.w);
    }
  }
};