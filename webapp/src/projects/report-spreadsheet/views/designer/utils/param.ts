import { LexerTreeBuilder, sequenceNodeType } from "@univerjs/engine-formula";
/**
 * 检测是否为绑定数据
 * @param val
 * @returns
 */
export function isBind(val) {
  return /^\${1,3}\w+$/.test(val?.trim?.());
}

// 数据类型
export enum ParamsType {
  TEXT = "TEXT",
  BOOLEAN = "BOOLEAN",
  INTEGER = "INTEGER",
  NUMBER = "NUMBER",
  DATE = "DATE",
  OBJECT = "OBJECT",
  ARRAY = "ARRAY",
  EXPR = "EXPR",
}

export function isReportParam(val) {
  return /^\$\w+$/.test(val?.trim?.());
}

export function isDataSubject(val) {
  return /^\${3}[\w\.]+$/.test(val?.trim?.());
}

export function normalizeReportParam(val) {
  return val?.trim?.()?.slice(1);
}

export function normalizeDataSubject(val) {
  return val?.trim?.()?.slice(val.lastIndexOf("$") + 1, val.indexOf("."));
}

/**
 * 从表达式提取报表参数和数据主题
 * @param expr 表达式
 */
export function extractParamFromExpr(expr = "", lexerTreeBuilder: LexerTreeBuilder) {
  const sequenceNodes = lexerTreeBuilder.sequenceNodesBuilder(expr);
  const res: any = {
    dataSubject: {},
    reportParam: {},
  };

  if (sequenceNodes == null) {
    return {
      dataSubject: null,
      reportParam: null,
    };
  }
  for (let i = 0, len = sequenceNodes.length; i < len; i++) {
    const node = sequenceNodes[i];

    if (typeof node === "string") {
      continue;
    }

    const { token, nodeType } = node;
    if (nodeType !== sequenceNodeType.FUNCTION) {
      continue;
    }

    if (isReportParam(token)) {
      res.reportParam[normalizeReportParam(token)] = 1;
    } else if (isDataSubject(token)) {
      res.dataSubject[normalizeDataSubject(token)] = 1;
    }
  }

  return res;
}

/**
 * 从弹窗富文本内容中提取报表参数
 * @param content
 */
export function extractParamFromContent(content = "") {
  const paramList: any = [];
  content.matchAll(/{{\$(\w+)}}/g).forEach((value) => {
    paramList.push(value["1"]);
  });
  return paramList;
}
