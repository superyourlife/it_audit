import { computed } from "vue";
import { operateBtnMap } from "../enum";
export const useOperate = (taskInfo) => {
  const showRejectPopover = ref(false);
  const showRollbackPopover = ref(false);
  const operateBtnList = computed(() => {
    const btns = Object.keys(operateBtnMap)
      .filter((key) => taskInfo.value[key])
      .map((key) => {
        const btn = operateBtnMap[key];
        let label = taskInfo.value.alias?.[btn.aliasKey] || btn.label;
        if (key === "rollbackStrategy" && taskInfo.value.rollbackStrategy === "rollback2last") {
          label = "回退到上个节点";
        }
        return {
          key,
          label,
          showPopover: false,
        };
      });
    return btns;
  });

  const showVeto = computed(() => taskInfo.value.veto);

  const showCc = computed(() => taskInfo.value.cc);

  const defaultOperateBtnList = computed(() => {
    const btns = [
      {
        key: "agree",
        label: "同意",
        icon: "kui-icon-check",
      },
    ];
    if (showVeto.value) {
      btns.push({
        key: "veto",
        label: "否决",
        icon: "kui-icon-close",
      });
    }
    return btns;
  });
  // const show
  // const defaultOperateOptions = [
  //   {
  //     key: "agree",
  //     label: "同意",
  //     icon: "kui-icon-check",
  //   },
  //   {
  //     key: "veto",
  //     label: "否决",
  //     icon: "kui-icon-close",
  //   },
  // ];

  return {
    defaultOperateBtnList,
    operateBtnList,
    showVeto,
    showCc,
    showRejectPopover,
    showRollbackPopover,
  };
};
