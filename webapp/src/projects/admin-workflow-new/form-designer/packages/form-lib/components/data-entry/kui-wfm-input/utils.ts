/*
 * @Author: luoguo
 * @Date: 2024-09-13 14:23:44
 * @LastEditTime: 2025-07-01 17:00:03
 * @LastEditors: luoguo
 * @Description:
 */

import { parseValid } from "./valid";

export function transToFieldProps(props) {
  return {
    ...props,
    "right-icon": props.suffixIcon?.name || "", // TODO: 图标怎么对应，对有的图标名做映射，没有的就不管？
    "left-icon": props.prefixIcon?.name || "",
    "input-align": props.textAlign || "left",
    name: props.prop,
    // "v-model": "props.model." + props.prop,
  };
}

// 表单校验规则映射
export function transRules(props, attrs) {
  const rules = props.rules || attrs.rules || [];
  const required = props.required || attrs.required;
  const trigger = props.trigger || attrs.trigger;

  if (!rules && !required) return "";

  const res = rules.map((rule) => {
    if (rule.validator) {
      return {
        ...rule,
        message: rule.message || "不满足条件",
        trigger: transTrigger(rule.trigger || trigger),
        validator: swapArgs(rule.validator),
      };
    } else {
      return parseValid(rule.valid, rule.message, transTrigger(rule.trigger || trigger));
    }
  });

  if (required) {
    res.unshift({
      required: true,
      message: "请输入" + (props.label || attrs.label),
      trigger: transTrigger(trigger),
    });
  }

  if (!res.length) return "";

  return res;
}

/**
 * 字符串转数字
 * @param {any} val 字符串
 * @returns
 */
export function transStrToNumber(val) {
  if (val === null || val === undefined || isNaN(val)) {
    return "";
  }
  if (val.toString().trim() === "") {
    return "";
  }
  return Number(val);
}

export const convertCurrency = (money) => {
  if (money === "") {
    return "";
  }
  // 负数
  let fuCn = "";
  const moneyNum = transStrToNumber(money);
  if (moneyNum && moneyNum < 0) {
    fuCn = "负";
    money = Math.abs(money);
  }

  if (moneyNum && moneyNum >= Number.MAX_SAFE_INTEGER) {
    // 超出最大处理数字
    return "超出范围";
  }
  // 汉字的数字
  let cnNums = ["零", "壹", "贰", "叁", "肆", "伍", "陆", "柒", "捌", "玖"];
  // 基本单位
  let cnIntRadice = ["", "拾", "佰", "仟"];
  // 对应整数部分扩展单位
  let cnIntUnits = ["", "万", "亿", "兆"];
  // 对应小数部分单位
  let cnDecUnits = ["角", "分", "厘", "毫"];
  // 整数金额时后面跟的字符
  let cnInteger = "整";
  // 整型完以后的单位
  let cnIntLast = "元";
  // 最大处理的数字
  // 金额整数部分
  let integerNum;
  // 金额小数部分
  let decimalNum;
  // 输出的中文金额字符串
  let chineseStr = "";
  // 分离金额后用的数组，预定义
  let parts;

  if (money === 0) {
    chineseStr = cnNums[0] + cnIntLast + cnInteger;
    return chineseStr;
  }
  // if(money < 0) {
  //   fuCn = "负"
  // }
  // 转换为字符串
  money = money.toString();
  if (money.indexOf(".") === -1) {
    integerNum = money;
    decimalNum = "";
  } else {
    parts = money.split(".");
    integerNum = parts[0];
    decimalNum = parts[1].substr(0, 4);
  }
  // 获取整型部分转换
  if (parseInt(integerNum, 10) > 0) {
    let zeroCount = 0;
    let IntLen = integerNum.length;
    for (let i = 0; i < IntLen; i++) {
      let n = integerNum.substr(i, 1);
      let p = IntLen - i - 1;
      let q = p / 4;
      let m = p % 4;
      if (n === "0") {
        zeroCount++;
      } else {
        if (zeroCount > 0) {
          chineseStr += cnNums[0];
        }
        // 归零
        zeroCount = 0;
        chineseStr += cnNums[parseInt(n, 10)] + cnIntRadice[m];
      }
      if (m === 0 && zeroCount < 4) {
        chineseStr += cnIntUnits[q];
      }
    }
    chineseStr += cnIntLast;
  }
  // 小数部分
  if (decimalNum !== "") {
    let decLen = decimalNum.length;
    for (let i = 0; i < decLen; i++) {
      let n = decimalNum.substr(i, 1);
      if (n !== "0") {
        chineseStr += cnNums[transStrToNumber(n)] + cnDecUnits[i];
      }
    }
  }
  if (chineseStr === "") {
    chineseStr += cnNums[0] + cnIntLast + cnInteger;
  } else if (decimalNum === "") {
    chineseStr += cnInteger;
  }
  return fuCn + chineseStr;
};

function swapArgs(fn: Function) {
  return function (...args) {
    const [a, b] = args;
    return fn(b, a);
  };
}

function transTrigger(name: string) {
  if (!name) return "onBlur";
  if (name === "change") return "onChange";
  if (name === "blur") return "onBlur";
  if (name === "submit") return "onSubmit";
  return name;
}
