import { pick, orderBy, omit } from "lodash-es";
import type { OpItem } from "./components/operations/config";

export const getDefaultOpts = (type?: string) => {
  if (type === "NODE-MANUAL") {
    // 默认添加完成节点
    const defOpts = [
      {
        type: "complete",
        msgOp: "required",
        defMsg: "",
        order: 1,
        alias: "",
      },
    ];
    return {
      extCfg: {
        additionalOps: defOpts,
      },
    };
  } else {
    return {};
  }
};
export const useOperations = () => {
  const operationsModel = ref([] as Array<OpItem>);

  // 后台数据
  const defaultTemplates = {
    veto: "",
    cc: "",
    cc_user_scope: [],
    assist: "",
    assist_user_scope: [],
    handover: "",
    handover_user_scope: [],
    countersign: "",
    countersign_group: "",
    countersign_min_complete_number: "",
    countersign_custom_expression: "",
    rollback: "",
    revoke: "",
    reject: "", // 返回设置
    rejectTo: "",
    rejectToActivityIds: [], // 驳回范围
    before_addsign: "",
    before_addsign_user_scope: [],
    freeFlow: "",
  };

  const initOperationsModel = (properties) => {
    operationsModel.value = [];
    if (properties?.extCfg?.additionalOps?.length) {
      operationsModel.value = properties.extCfg.additionalOps.map((item) => ({
        ...omit(item, ["operation_setting"]),
      }));
    }
    // 默认添加完成节点
    if (
      !properties?.extCfg?.additionalOps?.length ||
      !properties?.extCfg?.additionalOps?.find((item) => item.type === "complete")
    ) {
      operationsModel.value.push({
        type: "complete",
        ...(properties.extCfg?.complete || {
          msgOp: "required",
          defMsg: "",
          order: 1,
          alias: "",
        }),
      });
    }

    // 处理驳回数据
    if (properties.reject || properties.rejectTo) {
      operationsModel.value.push({
        type: "reject",
        ...properties.extCfg.reject,
        ...pick(properties, ["reject", "rejectTo", "rejectToActivityIds", "specificActivityIds"]),
      });
    }

    // 处理抄送数据
    if (properties.cc) {
      operationsModel.value.push({
        type: "cc",
        userScope: properties.cc_user_scope,
        ...properties.extCfg.cc,
      });
    }

    // 处理协助数据
    if (properties.assist) {
      operationsModel.value.push({
        type: "assist",
        userScope: properties.assist_user_scope,
        ...properties.extCfg.assist,
      });
    }

    // 处理移交数据
    if (properties.handover) {
      operationsModel.value.push({
        type: "handover",
        userScope: properties.handover_user_scope,
        ...properties.extCfg.handover,
      });
    }

    // 处理退回数据
    if (properties.rollback) {
      operationsModel.value.push({
        type: "rollback",
        ...properties.extCfg.rollback,
      });
    }

    // 处理向前加签数据
    if (properties.before_addsign) {
      operationsModel.value.push({
        type: "beforeAddSign",
        userScope: properties.before_addsign_user_scope,
        ...properties.extCfg.beforeAddSign,
      });
    }

    // 处理自由节点
    if (properties.freeFlow) {
      operationsModel.value.push({
        type: "freeFlow",
        ...properties.extCfg.freeFlow,
      });
    }

    // 处理撤回数据
    if (properties.revoke) {
      operationsModel.value.push({
        type: "revoke",
        ...properties.extCfg.revoke,
      });
    }

    // 处理会签数据
    if (properties.countersign) {
      operationsModel.value.push({
        type: "countersign",
        ...properties.extCfg.countersign,
        ...pick(properties, [
          "countersign",
          "countersign_group",
          "countersign_min_complete_number",
          "countersign_custom_expression",
        ]),
      });
    }

    // 增加reject 的额外显示处理字段 enableReturn , 该字段用于前端的判断显示
    operationsModel.value.forEach((item) => {
      if (item.type === "reject" && item.reject) {
        item.enableReturn = true;
      }
    });
    operationsModel.value = orderBy(operationsModel.value, ["order"], ["asc"]);
  };

  const confirmOperations = (model) => {
    Object.assign(model, defaultTemplates);

    // 会签单独处理
    const countersign = operationsModel.value.find((item) => item.type === "countersign");
    if (countersign) {
      model.countersign = countersign?.countersign;
      model.countersign_group = countersign?.countersign_group;
      model.countersign_min_complete_number = countersign?.countersign_min_complete_number;
      model.countersign_custom_expression = countersign?.countersign_custom_expression;
    }

    // 撤回单独处理
    const revoke = operationsModel.value.find((item) => item.type === "revoke");
    if (revoke) {
      model.revoke = true;
      model.extCfg.revoke = pick(revoke, ["alias", "msgOp", "defMsg", "order", "revokeToCurrent"]);
    }

    model.extCfg.additionalOps = operationsModel.value.filter(
      (item) => !["countersign", "revoke"].includes(item.type),
    );
    delete model.operations;
  };

  return {
    operationsModel,
    initOperationsModel,
    confirmOperations,
  };
};
