// 属性只能以字母开头，并且只允许输入字母、数字和下划线
import { useI18n } from "@szkingdom.koca/template/hooks";
export function numEn_Validator(propName) {
  return (rule, value, callback) => {
    const regExp = /^[a-zA-Z]+\w*$/;
    if (value === "") {
      callback();
    } else if (regExp.test(value)) {
      callback();
    } else {
      const { t } = useI18n();
      callback(new Error(`${propName}${t("util.valid.enStart")}`));
    }
  };
}

export function duplicate_validator(propName, arr) {
  const getCount = (arr, val) => {
    return arr.filter((item) => item == val).length;
  };
  return (rule, value, callback) => {
    if (value == "") {
      callback();
    } else if (getCount(arr, value) == 1) {
      callback();
    } else {
      const { t } = useI18n();
      callback(new Error(`${propName}${t("util.valid.duplicated")}`));
    }
  };
}
