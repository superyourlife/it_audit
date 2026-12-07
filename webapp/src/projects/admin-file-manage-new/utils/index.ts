/**
 * @description: 转化文件单位显示
 * @param {*} byte 文件大小 单位字节
 * @return {*}
 */
export function formatSizeUnits(value, minUnit = "M", isFixed = true) {
  if (!value) return "-";
  let byte: string | number = Number(value);
  const units = ["B", "K", "M", "G", "T", "P"];
  let unitIndex = units.indexOf(minUnit);
  let index = unitIndex;
  while (index > 0) {
    byte = byte / 1024;
    index--;
  }
  while (byte >= 1024 && unitIndex < units.length - 1) {
    byte /= 1024;
    unitIndex++;
  }
  byte = isFixed ? byte.toFixed(2) : byte;
  if(byte){
    return `${byte} ${units[unitIndex]}`;
  }
  else {
    return "-";
  }
}

export const getImage = (icon) => {
  return new URL(`../../../assets/icons/${icon}.svg`, import.meta.url).href;
};
export const getImagePng = (icon) => {
  return new URL(`../../../assets/images/${icon}.png`, import.meta.url).href;
};
export const getImageUrl =(fileType) =>{
    switch (fileType) {
      case "doc":
        return getImagePng("doc");
      case "pdf":
        return getImagePng("pdf");
      case "xls":
        return getImagePng("excel");
      default:
        return getImagePng("others");
    }
  
}