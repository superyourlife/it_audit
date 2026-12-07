const COLOR_LIST = ["#FFAF4F", "#9481FF", "#7A8FC5", "#00C9C9"];

/**
 * 首字母图标背景颜色
 * @param str 字符串 （中/英文都行）
 * @returns color
 */
export const getColorByFirstChar = (str: string, colorList = COLOR_LIST) => {
  const firstCharCode = str.charCodeAt(0) & 0xff; // & 0xFF 是为了确保只取低8位
  const colorIndex = firstCharCode % colorList.length; // 取余
  return colorList[colorIndex];
};

/**
 * 获取字符串的第一个字符
 * @param str
 * @returns
 */
export const getFirstCharacter = (str: string) => {
  return str.charAt(0) ?? "";
};
