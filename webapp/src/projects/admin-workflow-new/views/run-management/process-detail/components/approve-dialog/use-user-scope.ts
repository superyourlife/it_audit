import { getCurrentInstance } from "vue";
import ApiList from "/@/projects/admin-workflow-new/url.config";
export const useUserScope = (props, operationOpts) => {
  const taskId = computed(() => props.formInfo.id);
  const { $http } = getCurrentInstance()?.proxy!;
  // 将移交、抄送、向前加签、协助的用户范围使用MAP存起来，如果有operationOrder, 则使用
  // operationOrder 作为key 存储，如果没有operationOrder，则使用operationType作为key
  //
  const userScopeMap = ref<Record<number | string, string[]>>({});

  // 获取移交人
  async function getHandoverUsers() {
    const { data } = await $http?.get(ApiList.handoverScope, {
      taskId: taskId.value,
    });
    Object.keys(data).forEach((key) => {
      if (key === "0" || key === 0) {
        userScopeMap.value["handover"] = data[key];
      } else {
        userScopeMap.value[key] = data[key];
      }
    });
  }

  // 获取向前加签完成人
  async function getBeforeAddSignUsers() {
    const { data } = await $http?.get(ApiList.beforeAddSignScope, {
      taskId: taskId.value,
    });
    Object.keys(data).forEach((key) => {
      if (key === "0" || key === 0) {
        userScopeMap.value["beforeAddSign"] = data[key];
      } else {
        userScopeMap.value[key] = data[key];
      }
    });
  }

  // 获取向后加签完成人
  async function getAfterAddSignUsers() {
    const { data } = await $http?.get(ApiList.afterAddSignScope, {
      taskId: taskId.value,
    });
    Object.keys(data).forEach((key) => {
      if (key === "0" || key === 0) {
        userScopeMap.value["afterAddSign"] = data[key];
      } else {
        userScopeMap.value[key] = data[key];
      }
    });
  }

  function hasAfterAddSign() {
    return props.formInfo?.activityConfig?.unionOps?.find((op) => op.type === "afterAddSign");
  }

  async function getCcUsers() {
    const { data } = await $http?.get(ApiList.ccUserScope, {
      taskId: taskId.value,
    });

    Object.keys(data).forEach((key) => {
      if (key === "0" || key === 0) {
        userScopeMap.value["cc"] = data[key];
      } else {
        userScopeMap.value[key] = data[key];
      }
    });
  }

  // 获取协助人
  async function getAssistUsers() {
    const { data } = await $http?.get(ApiList.assistScope, {
      taskId: taskId.value,
    });
    Object.keys(data).forEach((key) => {
      if (key === "0" || key === 0) {
        userScopeMap.value["assist"] = data[key];
      } else {
        userScopeMap.value[key] = data[key];
      }
    });
  }

  onMounted(async () => {
    const promiseList: Promise<void>[] = [];
    // 如果包含协助，查询协助完成人
    if (!!props.formInfo.assist || operationOpts.value.some((item) => item.type === "assist")) {
      promiseList.push(getAssistUsers());
    }
    // 如果包含移交，查询移交完成人
    if (!!props.formInfo.handover || operationOpts.value.some((item) => item.type === "handover")) {
      promiseList.push(getHandoverUsers());
    }
    // 如果包含向前加签，查询向前加签完成人
    if (
      !!props.formInfo.beforeAddSign ||
      operationOpts.value.some((item) => item.type === "beforeAddSign")
    ) {
      promiseList.push(getBeforeAddSignUsers());
    }
    // 如果包含向后加签，查询向后加签完成人
    if (hasAfterAddSign()) {
      promiseList.push(getAfterAddSignUsers());
    }
    // 如果包含会签，查询会签人
    if (!!props.formInfo.cc || operationOpts.value.some((item) => item.type === "cc")) {
      promiseList.push(getCcUsers());
    }
    await Promise.all(promiseList);
  });

  return {
    getHandoverUsers,
    getBeforeAddSignUsers,
    getCcUsers,
    getAssistUsers,
    userScopeMap,
  };
};
