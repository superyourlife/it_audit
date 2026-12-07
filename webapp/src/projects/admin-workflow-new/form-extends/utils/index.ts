export function kebabToCamel(str) {
  return str.replace(/-([a-z])/g, function (_, i) {
    return i.toUpperCase();
  });
}

export function kebabToBigCamel(str) {
  const camelStr = kebabToCamel(str);
  return `${camelStr.slice(0, 1).toUpperCase()}${camelStr.slice(1)}`;
}
