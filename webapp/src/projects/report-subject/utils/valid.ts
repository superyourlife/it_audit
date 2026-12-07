export function urlWithNoEscape() {
  return (_, value, callback) => {
    if (/^[a-zA-Z0-9_\.~\-:]+$/.test(value)) {
      callback();
    } else {
      callback(new Error(`只允许输入字母、数字、下划线、中横线和波浪线`));
    }
  };
}

/**
 * 只能以字母开头，并且只允许输入字母、数字和下划线
 * @param propName
 * @returns
 */
export function numberAlphaDotValidator(propName) {
  return (_, value, callback) => {
    const regExp = /^[a-zA-Z]+[a-zA-Z0-9_\.]*$/;
    if (regExp.test(value)) {
      callback();
    } else {
      callback(
        new Error(`${propName}只能以字母开头，并且只允许输入字母、数字和下划线`)
      );
    }
  };
}
