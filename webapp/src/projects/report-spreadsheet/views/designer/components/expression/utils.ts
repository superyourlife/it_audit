export function isObject(str: string) {
  return str.trim().startsWith("{");
}

export function generateParam(param) {
  if (!param.require && !param.repeat) {
    return `[${param.name}]`;
  } else if (param.require && !param.repeat) {
    return param.name;
  } else if (!param.require && param.repeat) {
    return `[${param.name},...]`;
  } else if (param.require && param.repeat) {
    return `${param.name},...`;
  }
}
