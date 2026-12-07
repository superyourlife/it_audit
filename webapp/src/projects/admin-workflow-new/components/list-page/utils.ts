import dayjs from "dayjs";
export function formatValue(column, row) {
  let value = row[column.prop];
  const format = column.format;
  switch (format) {
    case "date-time":
      value = value ? dayjs(value).format("YYYY-MM-DD HH:mm:ss") : "";
      break;
  }
  return value;
}
