import { Workbook } from "@univerjs/core";
import { SetRenameMutation } from "../plugins/toolsReLayout/commands/rename";
import { SetRangeValuesMutation } from "@univerjs/sheets";
import { ParamSettingMutation } from "../plugins/toolsReLayout/commands/paramsetting";
import {
  extractParamFromContent,
  extractParamFromExpr,
  isDataSubject,
  isReportParam,
  normalizeDataSubject,
  normalizeReportParam,
} from "../../utils/param";
import { LexerTreeBuilder } from "@univerjs/engine-formula";
import { rowColZeroBasedToExcelAddress } from "../utils";
import { DataSubjectParamMutation } from "../plugins/toolsReLayout/commands/dataSubjectParam.ts";
import { QueryFormMutation } from "../plugins/toolsReLayout/commands/queryForm.ts";
import { ExportSettingMutation } from "../plugins/toolsReLayout/commands/exportsetting.ts";
import { ConditionPopupMutation } from "../plugins/toolsReLayout/commands/conditionPopup.ts";

export const changeReportParams = [
  SetRenameMutation.id,
  SetRangeValuesMutation.id,
  DataSubjectParamMutation.id,
  QueryFormMutation.id,
  ExportSettingMutation.id,
  ConditionPopupMutation.id,
];

export const changeDataSubject = [
  SetRenameMutation.id,
  SetRangeValuesMutation.id,
  ParamSettingMutation.id,
];

export function watchItemRef(univerAPI, workbook: Workbook) {
  univerAPI.onCommandExecuted((command) => {
    const lexerTreeBuilder = univerAPI._injector.get(LexerTreeBuilder);
    if (changeReportParams.includes(command.id)) {
      // TODO: 生成报表参数依赖
      buildReportParamRefs(workbook, lexerTreeBuilder);
    }

    if (changeDataSubject.includes(command.id)) {
      //TODO: 生成数据主题依赖
      buildDataSubjectRefs(workbook, lexerTreeBuilder);
    }
  });
}

function buildReportParamRefs(workbook: Workbook, lexerTreeBuilder: LexerTreeBuilder) {
  const reportParamRefs: any = {};
  const schema = workbook.getSnapshot();
  // 数据主题入参
  const workbookCustom: any = schema.custom;
  const { dataSubject = [] } = workbookCustom!;
  for (const data of dataSubject) {
    const params = data.params;
    for (const param of params) {
      if (isReportParam(param.v)) {
        setItemRef(reportParamRefs, normalizeReportParam(param.v), {
          path: ["数据主题", data.subjectName, "入参", param.name || param.code],
        });
      }
    }
  }
  // 查询表单
  const params = workbookCustom?.params || [];
  for (const param of params) {
    if (param.showInForm) {
      setItemRef(reportParamRefs, param.code, {
        path: ["表单设计"],
      });
    }
  }
  // 导出设置
  const exportConfig = workbookCustom?.export;
  const exportNameExtract = extractParamFromExpr(exportConfig?.common?.name, lexerTreeBuilder);
  if (exportNameExtract?.reportParam) {
    for (const key in exportNameExtract.reportParam) {
      setItemRef(reportParamRefs, key, {
        path: ["导出设置", "通用", "文件名称"],
      });
    }
  }

  //条件弹窗
  const { conditionPopup = [] } = workbookCustom!;
  for (const popup of conditionPopup) {
    const ruleExtract = extractParamFromExpr(popup.rule.expr, lexerTreeBuilder);
    if (ruleExtract?.reportParam) {
      for (const key in ruleExtract.reportParam) {
        setItemRef(reportParamRefs, key, {
          path: ["条件弹窗", popup.label, "条件"],
        });
      }
    }
    const contentExtract = extractParamFromContent(popup.popupContent);
    for (const prop of contentExtract) {
      setItemRef(reportParamRefs, prop, {
        path: ["条件弹窗", popup.label, "弹窗内容"],
      });
    }
  }

  const sheets = schema.sheets;
  for (const sheetId in sheets) {
    const sheet = sheets[sheetId];
    // sheet名称
    const custom = sheet.custom;
    const name = custom?.name;
    if (name?.type == "EXPR") {
      const res = extractParamFromExpr(name.value, lexerTreeBuilder);
      if (res?.reportParam) {
        for (const key in res.reportParam) {
          setItemRef(reportParamRefs, key, {
            path: ["sheet名称", "值"],
          });
        }
      }
    }
    // 公式
    // 链接
    // 条件
    const { cellData } = sheet;
    for (const row in cellData) {
      for (const col in cellData[row]) {
        const cell = cellData[row][col];
        const { custom, f } = cell;
        // 公式
        if (f) {
          const fExtract = extractParamFromExpr(f, lexerTreeBuilder);
          if (fExtract.reportParam) {
            for (const param in fExtract.reportParam) {
              setItemRef(reportParamRefs, param, {
                path: [
                  `单元格【${rowColZeroBasedToExcelAddress(parseInt(row), parseInt(col))}】`,
                  "公式",
                ],
              });
            }
          }
        }

        // 链接
        if (!custom) continue;
        const { hyperlink = [], condition = [] } = custom!;
        for (const link of hyperlink) {
          const { args } = link;
          for (const arg of args) {
            if (arg.type == "EXPR") {
              const argExtract = extractParamFromExpr(arg.v, lexerTreeBuilder);
              if (argExtract.reportParam) {
                for (const key in argExtract.reportParam) {
                  setItemRef(reportParamRefs, key, {
                    path: [
                      `单元格【${rowColZeroBasedToExcelAddress(parseInt(row), parseInt(col))}】`,
                      "链接",
                      link.label,
                      "参数",
                      arg.code,
                    ],
                  });
                }
              }
            }
          }
        }
        // 条件
        for (const con of condition) {
          const ruleExtract = extractParamFromExpr(con.rule.expr, lexerTreeBuilder);
          if (ruleExtract?.reportParam) {
            for (const key in ruleExtract.reportParam) {
              setItemRef(reportParamRefs, key, {
                path: [
                  `单元格【${rowColZeroBasedToExcelAddress(parseInt(row), parseInt(col))}】`,
                  "条件",
                  con.label,
                  "条件",
                ],
              });
            }
          }
          const contentExtract = extractParamFromContent(con.popupContent);
          for (const prop of contentExtract) {
            setItemRef(reportParamRefs, prop, {
              path: [
                `单元格【${rowColZeroBasedToExcelAddress(parseInt(row), parseInt(col))}】`,
                "条件",
                con.label,
                "弹窗内容",
              ],
            });
          }
        }
      }
    }
  }

  // 更新
  const customMetadata = workbook.getCustomMetadata();
  workbook.setCustomMetadata({
    ...customMetadata,
    reportParamRefs,
  });
}

function buildDataSubjectRefs(workbook: Workbook, lexerTreeBuilder: LexerTreeBuilder) {
  const dataSubjectRefs: any = {};
  const schema = workbook.getSnapshot();
  // 报表参数
  const workbookCustom = schema.custom;
  const reportParams = workbookCustom?.params || [];
  for (const param of reportParams) {
    if (isDataSubject(param.defaultValue)) {
      setItemRef(dataSubjectRefs, normalizeDataSubject(param.defaultValue), {
        path: ["报表参数", param.name, "默认值"],
      });
    }
  }

  const sheets = schema.sheets;
  for (const sheetId in sheets) {
    const sheet = sheets[sheetId];
    // sheet名称
    const custom = sheet.custom;
    const name = custom?.name;
    if (name?.type == "EXPR") {
      const res = extractParamFromExpr(name.value, lexerTreeBuilder);
      if (res?.dataSubject) {
        for (const key in res.dataSubject) {
          setItemRef(dataSubjectRefs, key, {
            path: ["sheet名称", "值"],
          });
        }
      }
    }
    if (name?.expandField) {
      setItemRef(dataSubjectRefs, normalizeDataSubject(name.expandField), {
        path: ["sheet名称", "扩展字段"],
      });
    }

    // 数据列
    // 数据转换
    const { cellData } = sheet;
    for (const row in cellData) {
      for (const col in cellData[row]) {
        const cell = cellData[row][col];
        const { custom } = cell;
        if (custom?.t == "dataColumn") {
          setItemRef(dataSubjectRefs, normalizeDataSubject(custom.v), {
            path: [
              `单元格【${rowColZeroBasedToExcelAddress(parseInt(row), parseInt(col))}】`,
              "数据列",
            ],
          });
        }
        if (custom?.dataTransfer?.dictType == "dataSubject") {
          setItemRef(dataSubjectRefs, custom.dataTransfer.sid, {
            path: [
              `单元格【${rowColZeroBasedToExcelAddress(parseInt(row), parseInt(col))}】`,
              "数据转换",
            ],
          });
        }
      }
    }
  }

  // 更新
  const customMetadata = workbook.getCustomMetadata();
  workbook.setCustomMetadata({
    ...customMetadata,
    dataSubjectRefs,
  });
}

function setItemRef(itemRefs, key, value) {
  if (!itemRefs[key]) {
    itemRefs[key] = [];
  }
  itemRefs[key].push(value);
}
