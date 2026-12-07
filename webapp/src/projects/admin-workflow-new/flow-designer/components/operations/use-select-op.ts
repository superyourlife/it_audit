import { OperationSettingArr, OperationSettingMap } from "./config";
export const useSelectOp = (model) => {
  const opsOpts = computed(() => {
    const filterArr = ["complete"] as Array<string>;
    const onceAddProp = ["countersign", "revoke"];
    onceAddProp.forEach((prop) => {
      if (model.value.find((item) => item.type === prop)) {
        filterArr.push(prop);
      }
    });
    return OperationSettingArr.filter((item) => !filterArr.includes(item.prop)).map((item) => ({
      label: item.label,
      value: item.prop,
    }));
  });

  const updateOpSetings = (prop, index) => {
    const op = OperationSettingMap[prop];
    if (op) {
      const hasUserScope =
        op.operation_setting && op.operation_setting.some((item) => item.mold === "user_scope");
      if (hasUserScope) {
        model.value[index].userScope = [];
      }
      if (op.operation_setting) {
        model.value[index].operation_setting = op.operation_setting.filter(
          (item) => item.mold !== "user_scope",
        );
      }
      if (prop === "reject") {
        initRejectSetting(index);
      } else if (prop === "countersign") {
        initCountersignSetting("");
      }
    }
  };

  // 初始化驳回行的OperationSetting
  function initRejectSetting(index) {
    const rejectDataRaw = OperationSettingMap["reject"];
    const rejectTo = model.value[index].rejectTo;
    const enableReturn = model.value[index].enableReturn;
    let propArr =
      rejectTo === "rejectToScope"
        ? ["rejectToActivityIds", "enableReturn", "rejectTo", "specificActivityIds"]
        : ["enableReturn", "rejectTo", "specificActivityIds"];
    if (enableReturn) {
      propArr.push("reject");
    } else {
      propArr = propArr.filter((item) => item !== "reject" && item !== "specificActivityIds");
    }
    model.value[index].operation_setting = rejectDataRaw.operation_setting?.filter((item) =>
      propArr.includes(item.prop),
    );
  }

  // 初始化会签行的OperationSetting
  function initCountersignSetting(countersign) {
    const countersignDataRaw = OperationSettingMap["countersign"];
    const countersignIndex = model.value.findIndex((item) => item.type === "countersign");
    // 会签：无数据，默认展示项
    let propArr = ["countersign"];
    if (countersign === "minCompleteNumber") {
      // 会签:最少完成人数
      propArr = ["countersign_min_complete_number", "countersign_group", "countersign"];
    } else if (countersign === "customExpression") {
      // 会签:自定义表达式
      propArr = ["countersign_custom_expression", "countersign_group", "countersign"];
    } else if (countersign === "oneVoteNo" || countersign === "0Point5") {
      // 会签:一票否决、少数服从多数
      propArr = ["countersign_group", "countersign"];
    }
    // 会签：无数据，默认展示项
    model.value[countersignIndex].operation_setting = countersignDataRaw.operation_setting.filter(
      (item) => propArr.includes(item.prop),
    );
  }

  return {
    opsOpts,
    updateOpSetings,
    initRejectSetting,
    initCountersignSetting,
  };
};

// 将后台返回的数据转化为前端适配的数据
export const transDataToModel = () => {};
