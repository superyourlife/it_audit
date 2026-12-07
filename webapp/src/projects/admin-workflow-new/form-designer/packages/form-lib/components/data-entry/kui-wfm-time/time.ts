/*
 * @Author: luoguo
 * @Date: 2024-09-24 14:58:18
 * @LastEditTime: 2024-10-18 13:34:02
 * @LastEditors: luoguo
 * @Description:
 */
export function formatDateTime(date) {
  const year = date.getFullYear();
  const month = (date.getMonth() + 1).toString().padStart(2, "0");
  const day = date.getDate().toString().padStart(2, "0");
  const hours = date.getHours().toString().padStart(2, "0");
  const minutes = date.getMinutes().toString().padStart(2, "0");
  const seconds = date.getSeconds().toString().padStart(2, "0");
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}

export function formatDate(date) {
  const year = date.getFullYear();
  const month = (date.getMonth() + 1).toString().padStart(2, "0");
  const day = date.getDate().toString().padStart(2, "0");
  return `${year}-${month}-${day}`;
}

export function formatTime(date) {
  const hours = date.getHours().toString().padStart(2, "0");
  const minutes = date.getMinutes().toString().padStart(2, "0");
  const seconds = date.getSeconds().toString().padStart(2, "0");
  return `${hours}:${minutes}:${seconds}`;
}

export function afterHours(count) {
  const now = new Date();
  const oneHourInMilliseconds = count * 3600000;
  const newTime = new Date(now.getTime() + oneHourInMilliseconds);
  return newTime;
}

export function parseDateTime(dateTimeString, placeholder = " ") {
  if (!dateTimeString) return new Date();
  const parts = dateTimeString.split(placeholder);
  const dateParts = parts[0].split("-");
  const timeParts = parts[1].split(":");

  const date = new Date(
    Number(dateParts[0]),
    Number(dateParts[1]) - 1,
    Number(dateParts[2]),
    Number(timeParts[0]),
    Number(timeParts[1]),
    Number(timeParts[2]),
  );
  return date;
}

export function parseTime(timeString) {
  const parts = timeString.split(":");
  const now = new Date();

  const date = new Date(
    now.getFullYear(),
    now.getMonth(),
    now.getDate(),
    Number(parts[0]),
    Number(parts[1]),
    Number(parts[2]),
  );
  return date;
}

export function parseDate(dateString, format) {
  if (!dateString) return;
  const yearIdx = format.toLowerCase().indexOf("yyyy");
  const monthIdx = format.indexOf("MM");
  const dayIdx = format.toLowerCase().indexOf("dd");
  const date = new Date(
    Number(dateString.substring(yearIdx, yearIdx + 4)),
    Number(dateString.substring(monthIdx, monthIdx + 2)) - 1,
    Number(dateString.substring(dayIdx, dayIdx + 2)),
  );
  return date;
}

export function formatDateWithFormat(date, format) {
  const map = {
    yyyy: date.getFullYear(),
    YYYY: date.getFullYear(),
    MM: (date.getMonth() + 1).toString().padStart(2, "0"), // 月份是从0开始的
    dd: date.getDate().toString().padStart(2, "0"),
    DD: date.getDate().toString().padStart(2, "0"),
    HH: date.getHours().toString().padStart(2, "0"),
    mm: date.getMinutes().toString().padStart(2, "0"),
    ss: date.getSeconds().toString().padStart(2, "0"),
  };
  return format.replace(/yyyy|YYYY|MM|dd|DD|HH|mm|ss/g, (match) => map[match]);
}
  // 格式调整为当前时区 YYYY-MM-DD HH:mm:ss
export function formatToLocalTime(utcDateStr) {
  const utcDate = new Date(utcDateStr);
  const localDate = utcDate.toLocaleString("en-CA", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
    hour12: false,
    timeZoneName: "short",
  }).replace(",", ""); // 替换掉默认的逗号

  return localDate.slice(0, 10) + ' ' + localDate.slice(11, 19);
}

// 格式调整为当前时区 HH:mm:ss
export function formatTimeToLocalTime(utcDateStr) {
  if (!utcDateStr) return '';
  const utcDate = new Date(utcDateStr);
  const localDate = utcDate.toLocaleString("en-CA", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
    hour12: false,
    timeZoneName: "short",
  }).replace(",", ""); // 替换掉默认的逗号

  return localDate.slice(11, 19);
}
