import { getCurrentInstance } from "vue";
import apiList from "/@/projects/admin-workflow-new/url.config";
import type { ProcessInfo } from "/@/projects/admin-workflow-new/views/run-management/types";
export const useIntervention = (props) => {
  const { $http, $confirm, $message } = getCurrentInstance()?.proxy!;
  const formRef = ref(null);

  const processInfo = ref<ProcessInfo | null>(null);
  const formDetailRef = ref(null);
  const starterUserName = computed(() => {
    return props.process?.startUser;
  });

  const operationTypes = [
    {
      label: "挂起",
      value: "pendProcess",
      filter: ["pending"],
    },
    {
      label: "激活",
      value: "activeProcess",
      filter: ["running"],
    },
    {
      label: "执行人管理",
      value: "changeTask",
    },
    {
      label: "自由跳转",
      value: "jump",
    },
    {
      label: "变更流程拟稿人",
      value: "changeStarter",
    },
    {
      label: "结束",
      value: "veto",
    },
    {
      label: "指派特权人",
      value: "assignPrivilegedUser",
    },
    // {
    //   label: "更改流程数据",
    //   value: "modifyProcessData",
    // },
  ];

  const operateOps = computed(() => {
    return operationTypes.filter((op) => {
      if (!props.isAdmin && op.value === "assignPrivilegedUser") return false;
      return !op.filter?.includes(processInfo.value?.status);
    });
  });

  watch(
    () => operateOps.value,
    (ops) => {
      if (ops.length > 0) {
        model.value.operate = ops[0].value;
      }
    },
  );

  const model = ref({
    operate: "pendProcess",
    comment: "",
    desActivityId: "",
    jumpTo: "",
    notificationTypes: [],
    notificationCode: "",
    newStartUser: "",
    privilegedUsers: [],
    updateTasks: [],
  });

  function handleResetModel() {
    model.value = {
      // operate: "pendProcess",
      operate: operateOps.value[0].value,
      comment: "",
      desActivityId: "",
      jumpTo: "",
      notificationTypes: [],
      notificationCode: "",
      newStartUser: "",
      privilegedUsers: [],
      updateTasks: [],
    };
  }

  async function handleSubmitRequest(params) {
    await $http.post(apiList.intervene, params);
  }


  /**
   * 挂起流程
   */
  async function handlePendProcess() {
    const params = {
      processInstanceId: processInfo.value.processInstanceId,
      operationType: "pendProcess",
      comment: model.value.comment,
      notificationTypes: model.value.notificationTypes,
      notificationCode: model.value.notificationCode,
    };
    await handleSubmitRequest(params);
  }

  /**
   * 激活流程
   */
  async function handleActiveProcess() {
    const params = {
      processInstanceId: processInfo.value.processInstanceId,
      operationType: "activeProcess",
      comment: model.value.comment,
      notificationTypes: model.value.notificationTypes,
      notificationCode: model.value.notificationCode,
    };
    await handleSubmitRequest(params);
  }

  /**
   * 执行人管理
   */
  async function handleModifyAssignee() {
    const params = {
      processInstanceId: processInfo.value.processInstanceId,
      operationType: "changeTask",
      comment: model.value.comment,
      updateTasks: model.value.updateTasks,
      notificationTypes: model.value.notificationTypes,
      notificationCode: model.value.notificationCode,
    };
    await handleSubmitRequest(params);
  }

  /**
   * 自由跳转
   */
  async function handleJumpProcess() {
    const params = {
      processInstanceId: processInfo.value.processInstanceId,
      operationType: "jump",
      comment: model.value.comment,
      desActivityId: model.value.desActivityId,
      notificationTypes: model.value.notificationTypes,
      notificationCode: model.value.notificationCode,
    };
    await handleSubmitRequest(params);
  }

  /**
   * 处理修改流程拟稿人（发起人）
   */
  async function handleModifyStartUser() {
    const params = {
      processInstanceId: processInfo.value.processInstanceId,
      operationType: "changeStarter",
      notificationTypes: model.value.notificationTypes,
      notificationCode: model.value.notificationCode,
      newStartUserId: model.value.newStartUser[0]?.id,
    };
    await handleSubmitRequest(params);
  }

  /**
   * 结束流程
   */
  async function handleVetoProcess() {
    const params = {
      processInstanceId: processInfo.value.processInstanceId,
      operationType: "veto",
      comment: model.value.comment,
      notificationTypes: model.value.notificationTypes,
      notificationCode: model.value.notificationCode,
    };
    await handleSubmitRequest(params);
  }

  /**
   * 指派特权人
   */

  async function handleAssignPrivilegedUser() {
    const params = {
      processInstanceId: processInfo.value.processInstanceId,
      operationType: "assignPrivilegedUser",
      privilegedUsers: model.value.privilegedUsers,
      notificationTypes: model.value.notificationTypes,
      notificationCode: model.value.notificationCode,
    };
    await handleSubmitRequest(params);
  }

  /**
   * 更改流程数据
   */
  async function handleModifyProcessData() {
    return new Promise(async (resolve, reject) => {
      const newFormDatas = await formDetailRef.value?.getData();
      const oldFormDatas = processInfo.value.formDatas;
      const diff = Object.keys(newFormDatas).filter(
        (key) => newFormDatas[key] !== oldFormDatas[key],
      );
      if (diff.length === 0) {
        $message.warning("数据未发生变化");
        reject();
        return;
      }
      $confirm("确定更改流程数据吗？", "提示", {
        type: "warning",
      }).then(async (_) => {
        const params = {
          processInstanceId: processInfo.value.processInstanceId,
          operationType: "modifyProcessData",
          notificationTypes: model.value.notificationTypes,
          notificationCode: model.value.notificationCode,
          variables: newFormDatas,
        };
        await handleSubmitRequest(params);
      });
    });
  }

  return {
    formRef,
    model,
    formDetailRef,
    processInfo,
    starterUserName,
    handleModifyStartUser,
    handlePendProcess,
    handleActiveProcess,
    handleVetoProcess,
    handleJumpProcess,
    operateOps,
    handleResetModel,
    handleModifyAssignee,
    handleAssignPrivilegedUser,
    handleModifyProcessData,
  };
};
