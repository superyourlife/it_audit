/* eslint-disable camelcase,no-undef,no-eval,one-var */
import CryptoJS from "crypto-js";
import { useI18n } from "@szkingdom.koca/template/hooks";
const _encKey = "01234567890abcde";
function _ui_pwd_aes_stringToHex(str, enckey) {
  const srcs = CryptoJS.enc.Utf8.parse(str);
  const key = CryptoJS.enc.Utf8.parse(enckey);
  const iv = CryptoJS.enc.Utf8.parse(_encKey);
  const encrypted = CryptoJS.AES.encrypt(srcs, key, {
    iv: iv,
    mode: CryptoJS.mode.CBC,
  });
  return encrypted.toString();
}

function _ui_pwd_aes_stringToDec(str, enckey) {
  const key = CryptoJS.enc.Utf8.parse(enckey);
  const iv = CryptoJS.enc.Utf8.parse(_encKey);
  const encrypted = CryptoJS.AES.decrypt(str, key, {
    iv: iv,
    mode: CryptoJS.mode.CBC,
  });
  return encrypted.toString(CryptoJS.enc.Utf8).toString();
}

/**
 * aes加密算法
 * @param  {String}  str
 * @param  {String}  enckey
 */
export function enc(str, enckey = _encKey) {
  return _ui_pwd_aes_stringToHex(str, enckey);
}

/**
 * aes解密算法
 * @param str
 * @param enckey
 * @returns {*}
 */
export function dec(str, enckey = _encKey) {
  return _ui_pwd_aes_stringToDec(str, enckey);
}

/**********************************
 *        公共函数文件            *
 **********************************/
/**
 * 判断是否为某种数据类型
 * @param  {String}  type
 * @param  {*}  val
 * @return {Boolean}
 */
export function is(type, val) {
  return Object.prototype.toString.call(val) === `[object ${type}]`;
}

/**
 * 清除字符窜两边的空格
 * @param  {String}  str
 */
export function trim(str) {
  return str.replace(/^\s*/, "").replace(/\s*$/, "");
}

/**
 * 判断参数是否是其中之一
 * @param value
 * @param validList
 * */
export function oneOf(value, validList) {
  for (let i = 0; i < validList.length; i++) {
    if (value === validList[i]) {
      return true;
    }
  }
  return false;
}

/*
 * 获取随机数据
 * @param lbound 起始长度
 * @param ubound
 * */
export function getRandomNum(lbound, ubound) {
  return Math.floor(Math.random() * (ubound - lbound)) + lbound; // 0-char.length长度的
}

/**
 * 前端打包方法与jros一致
 * @param packetParam 需要打包的参数对象
 * @param prefix 打包后参数前缀,如果一个请求中需要打包多个参数，每个参数打包都需要传此前缀，前缀与packetParam.paramName值相同
 */
export function packet(packetParam, prefix = "") {
  const param = {};
  param[(prefix ? prefix + "_" : "") + "packet1"] = packetParam.rsName; // 打包结果名称
  param[(prefix ? prefix + "_" : "") + "packet2"] = packetParam.colNum; // 打包列数
  param[(prefix ? prefix + "_" : "") + "packet3"] = packetParam.colName; // 打包列名
  param[(prefix ? prefix + "_" : "") + "packet4"] = packetParam.spliter || ",|"; // 分隔符
  param[packetParam.paramName] = packetParam.paramValue; // 需要打包的参数名及对应的值
  return param;
}
/*
 * 获取执行权限、授权权限参数
 * */
export function getParam(vm, oldCheckData, data, name) {
  let menurights = "";
  for (let m = 0; m < data.length; m++) {
    let n = 0;
    for (; n < oldCheckData.length; n++) {
      if (oldCheckData[n] && data[m].menuid === oldCheckData[n].menuid) {
        break;
      }
    }
    if (n === oldCheckData.length) {
      menurights =
        menurights.length === 0 ? data[m].menuid + ",A" : menurights + "|" + data[m].menuid + ",A";
    }
  }
  for (let i = 0; i < oldCheckData.length; i++) {
    let j = 0;
    for (; j < data.length; j++) {
      if (oldCheckData[j] && oldCheckData[i].menuid === data[j].menuid) {
        break;
      }
    }
    if (j === data.length) {
      menurights =
        menurights.length === 0
          ? oldCheckData[i].menuid + ",D"
          : menurights + "|" + oldCheckData[i].menuid + ",D";
    }
  }
  if (menurights === "") {
    // 获取i18n实例
    const i18n = useI18n();
    vm.$uiNotice.info({
      title: i18n.t('datasourceMeta.utils.tip'),
      desc: i18n.t('datasourceMeta.utils.permissionNoChange'),
    });
    return "";
  } else {
    const pack = packet({
      rsName: "data",
      colNum: "2",
      colName: "menuid,action",
      spliter: ",|",
      paramName: "menurights1",
      paramValue: menurights,
    });
    if (vm.userRowData) {
      pack.userid = vm.userRowData.userid;
    } else {
      pack.roleid = vm.roleRowData.roleid;
    }
    if (name === "executeRight") {
      pack.righttype = "0";
    } else {
      pack.righttype = "1";
    }
    return pack;
  }
}
/*
 * 复制一个对象
 * @param  obj 原对象
 *
 * author wangqi@szkingdom.com 2017/11/10
 * */
export function copyObject(obj) {
  let newObj = {};
  if (obj instanceof Array) {
    newObj = [];
  }
  for (const key in obj) {
    const val = obj[key];
    const dataType = Object.prototype.toString.call(val).slice(8);
    newObj[key] =
      dataType.indexOf("Object") !== -1 || dataType.indexOf("Array") !== -1 ? copyObject(val) : val;
  }
  return newObj;
}

function typeOf(obj) {
  const toString = Object.prototype.toString;
  const map = {
    "[object Boolean]": "boolean",
    "[object Number]": "number",
    "[object String]": "string",
    "[object Function]": "function",
    "[object Array]": "array",
    "[object Date]": "date",
    "[object RegExp]": "regExp",
    "[object Undefined]": "undefined",
    "[object Null]": "null",
    "[object Object]": "object",
  };
  return map[toString.call(obj)];
}

// deepCopy 深拷贝
export function deepCopy(data) {
  const t = typeOf(data);
  let o;
  if (t === "array") {
    o = [];
    for (let i = 0; i < data.length; i++) {
      o.push(deepCopy(data[i]));
    }
  } else if (t === "object") {
    o = {};
    for (const i in data) {
      o[i] = deepCopy(data[i]);
    }
  } else {
    return data;
  }
  return o;
}
/**
 * 格式化时间
 * @param date 标准中国时间 必传参数
 * @param format 格式化规则 date:yyyyMMdd time:hhMMss fullData:yyyyMMdd hhMMss 必传参数
 * @param dateSplit 日期分隔符
 * @param timeSplit 时间分隔符
 */
export function formatDate(date, format, dateSplit, timeSplit) {
  let dateValue;
  if (format === "date" || format === "fullData") {
    if (dateSplit === undefined) {
      dateSplit = "-";
    }
    dateValue =
      date.getFullYear() +
      dateSplit +
      ("0" + (date.getMonth() + 1)).slice(-2) +
      dateSplit +
      ("0" + date.getDate()).slice(-2);
  }
  if (format === "fullData") {
    dateValue += " ";
  }
  if (format === "time" || format === "fullData") {
    if (timeSplit === undefined) {
      timeSplit = ":";
    }
    dateValue +=
      ("0" + date.getHours()).slice(-2) +
      timeSplit +
      ("0" + date.getMinutes()).slice(-2) +
      timeSplit +
      ("0" + date.getSeconds()).slice(-2);
  }
  return dateValue;
}
/**
 * 格式化时间
 * @param date 日期时间字符串 必传参数
 * @param format 格式化规则 date:yyyyMMdd time:hhMMss fullData:yyyyMMdd hhMMss 必传参数
 * @param dateSplit 日期分隔符
 * @param timeSplit 时间分隔符
 */
export function formatDateStr(date, format, dateSplit = "-", timeSplit = ":") {
  let dateValue;
  if (format === "date") {
    dateValue = `${date.slice(0, 4)}${dateSplit}${date.slice(4, 6)}${dateSplit}${date.slice(6, 8)}`;
  } else {
    dateValue = `${date.slice(0, 4)}${dateSplit}${date.slice(4, 6)}${dateSplit}${date.slice(
      6,
      8,
    )} ${date.slice(8, 10)}${timeSplit}${date.slice(10, 12)}${timeSplit}${date.slice(12, 14)}`;
  }
  return dateValue;
}
/**
 * 功能:select值转换
 */
export const dictionaryConversion = (key, arr) => {
  let k = null;
  arr.forEach((item) => {
    if (item.value === key) {
      k = item.label;
    }
  });
  return k;
};
/**
 * 数字格式化千分位
 * @param num 格式化数字 必填
 * @param precision 保留小数位数 默认2
 */
export const fixDecimal = (num, precision = 2) => {
  if ((num !== 0 && !num) || num.toString().trim() === "") {
    return "";
  }
  if (isNaN(num)) {
    return "";
  }
  num = num + "";
  if (/^.*\..*$/.test(num)) {
    const pointIndex = num.lastIndexOf(".");
    let intPart = num.substring(0, pointIndex);
    let pointPart = num.substring(pointIndex + 1, num.length);
    intPart = intPart + "";
    const re = /(-?\d+)(\d{3})/;
    while (re.test(intPart)) {
      intPart = intPart.replace(re, "$1,$2");
    }
    if (pointPart.length > precision) {
      pointPart = pointPart.substring(0, precision);
    } else {
      pointPart = pointPart.padEnd(precision, "0");
    }
    num = intPart + "." + pointPart;
  } else {
    num = num + "";
    const re = /(-?\d+)(\d{3})/;
    while (re.test(num)) {
      num = num.replace(re, "$1,$2");
    }
    const pointPart = "".padEnd(precision, "0");
    num = pointPart ? num + "." + pointPart : num;
  }
  return num;
};
